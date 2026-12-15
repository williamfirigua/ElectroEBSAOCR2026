package com.gselectroCaqueta.impresion;

import android.content.Context;

import com.gselectroCaqueta.modulobluetooth.btPrintFile;
import com.gselectroCaqueta.sync.ApiMovil;
import com.gselectroCaqueta.sync.DescargaRuta;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Botón "Enviar valores a la impresora" (Config. Preimpreso). El técnico no elige nada: lo decide la web
 * (Caída de datos > Recursos) y el celular solo lo aplica.
 * <ol>
 *   <li>Pide a la web el lenguaje y la lista de archivos (GET impresora/config).</li>
 *   <li>Baja los archivos que no tenga o que cambiaron (SHA-256) a {@code <dir>/RECURSOS_IMPRESORA}.</li>
 *   <li>Arma un solo trabajo: el lenguaje por SGD ({@code ! U1 setvar "device.languages" "line_print"}) y cada
 *       archivo con {@code ! CISDFCRC16} (así se guarda un archivo en la memoria de una Zebra portátil),
 *       con el mismo nombre con que lo nombra la plantilla (DINCOND.TTF, EBSA.PCX...).</li>
 *   <li>Lo manda por la cola de impresión (nada se intercala con una factura) y espera a que salga.</li>
 * </ol>
 * Corre en un hilo de fondo: hace red y espera la cola.
 */
public final class PreparacionImpresora {

    public static final String CARPETA = "RECURSOS_IMPRESORA";
    public static final String REGISTRO = "ImpresoraPreparada.log";
    private static final Charset LATIN1 = Charset.forName("ISO-8859-1");
    private static final Pattern NOMBRE = Pattern.compile("^[A-Za-z0-9_.\\-]{1,64}$");
    private static final Pattern SGD = Pattern.compile("^[A-Za-z0-9_.\\-]{1,64}$");
    private static final long ESPERA_COLA_MS = 180_000;

    public interface Avance {
        void paso(String texto);
    }

    public static final class Resultado {
        public final boolean ok;
        public final String mensaje;
        /** No hay sesión con el servidor: pedir código y clave y volver a intentar. */
        public final boolean necesitaSesion;

        Resultado(boolean ok, String mensaje) {
            this(ok, mensaje, false);
        }

        Resultado(boolean ok, String mensaje, boolean necesitaSesion) {
            this.ok = ok;
            this.mensaje = mensaje;
            this.necesitaSesion = necesitaSesion;
        }
    }

    private PreparacionImpresora() {
    }

    public static Resultado preparar(Context ctx, File dirTrabajo, btPrintFile servicio, Avance avance) {
        if (servicio == null || !servicio.tieneImpresoraAsociada()) {
            return new Resultado(false, "No hay impresora asociada. Asóciela primero (menú Impresión > Asociar impresora).");
        }
        avance.paso("Consultando el servidor...");
        DescargaRuta api = new DescargaRuta(ctx);
        DescargaRuta.Operacion op = api.configImpresora();
        if (!op.ok || op.cuerpo == null) {
            return new Resultado(false, "No se pudo leer la configuración del servidor. " + (op.mensaje != null ? op.mensaje : ""),
                    api.faltaSesion());
        }

        // Valores SGD (lenguaje). Solo claves y valores simples: van entre comillas en el comando.
        List<String[]> sgd = new ArrayList<>();
        Object listaSgd = op.cuerpo.get("sgd");
        if (listaSgd instanceof List) {
            for (Object o : (List<?>) listaSgd) {
                if (!(o instanceof Map)) continue;
                Object c = ((Map<?, ?>) o).get("clave"), v = ((Map<?, ?>) o).get("valor");
                if (c != null && v != null && SGD.matcher(c.toString()).matches() && SGD.matcher(v.toString()).matches()) {
                    sgd.add(new String[]{c.toString(), v.toString()});
                }
            }
        }

        // Archivos: se bajan solo si faltan o cambiaron.
        File carpeta = new File(dirTrabajo, CARPETA);
        if (!carpeta.isDirectory() && !carpeta.mkdirs()) {
            return new Resultado(false, "No se pudo crear la carpeta " + carpeta.getPath());
        }
        List<File> archivos = new ArrayList<>();
        Object listaArch = op.cuerpo.get("archivos");
        if (listaArch instanceof List) {
            for (Object o : (List<?>) listaArch) {
                if (!(o instanceof Map)) continue;
                Object n = ((Map<?, ?>) o).get("nombre"), h = ((Map<?, ?>) o).get("sha256");
                if (n == null || !NOMBRE.matcher(n.toString()).matches()) continue;
                String nombre = n.toString().toUpperCase(Locale.ROOT);
                String sha = h == null ? "" : h.toString().trim();
                File f = new File(carpeta, nombre);
                if (!(f.isFile() && !sha.isEmpty() && sha.equalsIgnoreCase(sha256(f)))) {
                    avance.paso("Bajando " + nombre + "...");
                    DescargaRuta.Operacion b = api.bajar("impresora/archivo?nombre=" + nombre, f, null);
                    if (!b.ok) return new Resultado(false, "No se pudo bajar " + nombre + ". " + (b.mensaje != null ? b.mensaje : ""));
                }
                archivos.add(f);
            }
        }
        if (sgd.isEmpty() && archivos.isEmpty()) {
            return new Resultado(false, "El servidor no tiene nada para la impresora.");
        }

        // 1. Cómo está la impresora antes de tocarla (también sirve para comparar dos equipos iguales).
        avance.paso("Leyendo la configuración de la impresora...");
        Map<String, String> antes = ColaImpresion.consultar(servicio, CLAVES_ESTADO, MS_POR_CLAVE);
        boolean contesta = false;
        for (String v : antes.values()) if (v != null) contesta = true;

        // 2. Valores SGD, cada uno en su propio envío y solo si cambia. El lenguaje se confirma ANTES de mandar
        //    los archivos: si la impresora estaba en otro lenguaje, el cambio la reinicia por dentro y lo que llega
        //    pegado detrás (la fuente) lo imprimía como texto (la "chorrera" de caracteres del 11-dic).
        StringBuilder resumen = new StringBuilder();
        String lenguaje = null;
        for (String[] s : sgd) {
            if ("device.languages".equals(s[0])) lenguaje = s[1];
            if (s[1].equalsIgnoreCase(n(antes.get(s[0])))) {
                resumen.append(s[0]).append(" = ").append(s[1]).append(" (ya estaba)\n");
                continue;
            }
            avance.paso("Fijando " + s[0] + " = " + s[1] + "...");
            String fallo = enviar(servicio, setvar(s[0], s[1]), "valor " + s[0], 30_000);
            if (fallo != null) return reportar(ctx, antes, null, resumen, false, "Falló el envío de " + s[0] + ": " + fallo);
            resumen.append(s[0]).append(" = ").append(s[1]).append(" (antes ").append(antes.get(s[0]) == null ? "sin dato" : antes.get(s[0])).append(")\n");
            if ("device.languages".equals(s[0])) {
                avance.paso("Esperando que la impresora confirme el lenguaje...");
                if (!confirmar(servicio, s[0], s[1], contesta)) {
                    return reportar(ctx, antes, null, resumen, false, "La impresora no confirmó el lenguaje " + s[1]
                            + ". No se mandaron las fuentes (así no imprime caracteres sueltos). Apáguela, préndala y vuelva a enviar.");
                }
            }
        }

        // 3. Los archivos, en un envío aparte y ya con el lenguaje confirmado.
        if (!archivos.isEmpty()) {
            ByteArrayOutputStream trabajo = new ByteArrayOutputStream();
            try {
                for (File f : archivos) {
                    byte[] datos = leer(f);
                    trabajo.write(cisdf(f.getName(), datos));
                    resumen.append(f.getName()).append(" (").append(datos.length).append(" bytes)\n");
                }
            } catch (IOException e) {
                return new Resultado(false, "No se pudo leer un archivo: " + e.getMessage());
            }
            avance.paso("Enviando a la impresora (" + (trabajo.size() / 1024) + " KB)...");
            String fallo = enviar(servicio, trabajo.toByteArray(), "valores de impresora", ESPERA_COLA_MS);
            if (fallo != null) return reportar(ctx, antes, null, resumen, false, fallo);
        }

        // 4. Cómo quedó, para la pantalla y para la oficina.
        Map<String, String> despues = contesta ? ColaImpresion.consultar(servicio, CLAVES_ESTADO, MS_POR_CLAVE) : antes;
        resumen.append(describir(despues));
        String cuando = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        registrar(dirTrabajo, cuando + "\n" + resumen);
        reportar(ctx, antes, despues, resumen, true, "");
        return new Resultado(true, "Listo (" + cuando + "):\n" + resumen.toString().trim());
    }

    /** Lo que se le pregunta a la impresora: modelo, firmware, serie, lenguaje, velocidad, oscuridad y batería. */
    static final List<String> CLAVES_ESTADO = java.util.Arrays.asList("device.product_name", "appl.name",
            "device.unique_id", "device.languages", "media.speed", "print.tone", "power.percent_full");
    private static final long MS_POR_CLAVE = 2500;
    private static final long ESPERA_LENGUAJE_MS = 12_000;

    /** Manda un trabajo por la cola y espera a que salga. null = salió bien; si no, el motivo. */
    private static String enviar(btPrintFile servicio, byte[] datos, String etiqueta, long esperaMs) {
        final boolean[] ok = {false};
        final String[] detalle = {""};
        final CountDownLatch fin = new CountDownLatch(1);
        if (!ColaImpresion.encolar(servicio, datos, etiqueta, (exito, d) -> {
            ok[0] = exito;
            detalle[0] = d;
            fin.countDown();
        })) return "No se pudo enviar a la impresora.";
        try {
            if (!fin.await(esperaMs, TimeUnit.MILLISECONDS)) {
                return "La impresora no terminó de recibir. Revise que esté encendida y cerca, y vuelva a intentar.";
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Se interrumpió el envío.";
        }
        return ok[0] ? null : detalle[0];
    }

    /**
     * Espera a que la impresora reporte el valor. Si nunca contestó una consulta (no se puede confirmar),
     * se deja un margen fijo para que termine de cambiar antes de mandarle archivos.
     */
    private static boolean confirmar(btPrintFile servicio, String clave, String valor, boolean contesta) {
        long hasta = System.currentTimeMillis() + ESPERA_LENGUAJE_MS;
        try {
            Thread.sleep(1500);
            if (!contesta) {
                Thread.sleep(4500);
                return true;
            }
            while (System.currentTimeMillis() < hasta) {
                String v = ColaImpresion.consultar(servicio, java.util.Collections.singletonList(clave), MS_POR_CLAVE).get(clave);
                if (valor.equalsIgnoreCase(n(v))) return true;
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return false;
    }

    static String describir(Map<String, String> estado) {
        StringBuilder b = new StringBuilder("Impresora:");
        b.append(' ').append(v(estado, "device.product_name")).append(", serie ").append(v(estado, "device.unique_id"))
                .append(", firmware ").append(v(estado, "appl.name")).append('\n');
        b.append("Velocidad ").append(v(estado, "media.speed")).append(", oscuridad ").append(v(estado, "print.tone"))
                .append(", batería ").append(v(estado, "power.percent_full")).append("%, lenguaje ")
                .append(v(estado, "device.languages")).append('\n');
        return b.toString();
    }

    private static String v(Map<String, String> m, String k) {
        String x = m == null ? null : m.get(k);
        return x == null || x.isEmpty() ? "?" : x;
    }

    private static String n(String s) {
        return s == null ? "" : s.trim();
    }

    /**
     * Deja el resultado en la oficina (evento estado_impresora): antes y después de cada clave, la MAC y si
     * salió bien. Devuelve el Resultado de error para poder usarlo en un return.
     */
    private static Resultado reportar(Context ctx, Map<String, String> antes, Map<String, String> despues,
                                      CharSequence resumen, boolean ok, String error) {
        try {
            if (com.gselectroCaqueta.sync.ConfigSync.modoRest(ctx)) {
                Map<String, Object> d = new java.util.LinkedHashMap<>();
                d.put("mac", com.gselectroCaqueta.accesoyseguridad.VariablesGlobales.printerMacAddress);
                d.put("ok", ok);
                if (!ok) d.put("error", error);
                d.put("antes", new java.util.LinkedHashMap<String, Object>(antes));
                if (despues != null) d.put("despues", new java.util.LinkedHashMap<String, Object>(despues));
                d.put("resumen", resumen.toString().trim());
                String uid = com.gselectroCaqueta.sync.EventoMovil.nuevoUid();
                com.gselectroCaqueta.sync.ColaEnvioSqlite.de(ctx).encolar(com.gselectroCaqueta.sync.ColaEnvio.EVENTO, uid,
                        com.gselectroCaqueta.sync.EventoMovil.armar(uid, com.gselectroCaqueta.sync.EventoMovil.ESTADO_IMPRESORA,
                                "", "", "", System.currentTimeMillis(), null, null, d), null);
                com.gselectroCaqueta.sync.SincronizacionService.solicitar(ctx);
            }
        } catch (Exception ignorado) {
            // el reporte a la oficina no detiene la preparacion
        }
        return new Resultado(false, error);
    }

    /**
     * Imprime la comprobación: cada fuente escribe una muestra con ella misma y cada PCX se dibuja en su propia
     * etiqueta (solo la franja de arriba). Los nombres van con la fuente interna de la impresora, así que si un
     * archivo NO está guardado, al lado de su nombre queda el espacio en blanco. No usa la red: toma los archivos
     * de la última vez que se enviaron desde este celular.
     */
    public static Resultado imprimirComprobacion(File dirTrabajo, btPrintFile servicio) {
        if (servicio == null || !servicio.tieneImpresoraAsociada()) {
            return new Resultado(false, "No hay impresora asociada. Asóciela primero.");
        }
        File[] archivos = new File(dirTrabajo, CARPETA).listFiles((d, n) -> {
            String u = n.toUpperCase(Locale.ROOT);
            return u.endsWith(".TTF") || u.endsWith(".PCX");
        });
        if (archivos == null || archivos.length == 0) {
            return new Resultado(false, "Este celular no ha enviado valores a la impresora. Pulse primero \"Enviar valores a la impresora\".");
        }
        java.util.Arrays.sort(archivos);
        byte[] trabajo = comprobacion(archivos, ultimoEnvio(dirTrabajo));
        final boolean[] ok = {false};
        final String[] detalle = {""};
        final CountDownLatch fin = new CountDownLatch(1);
        if (!ColaImpresion.encolar(servicio, trabajo, "comprobacion de impresora", (exito, d) -> {
            ok[0] = exito;
            detalle[0] = d;
            fin.countDown();
        })) return new Resultado(false, "No se pudo enviar a la impresora.");
        try {
            if (!fin.await(60_000, TimeUnit.MILLISECONDS)) return new Resultado(false, "La impresora no respondió.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Resultado(false, "Se interrumpió el envío.");
        }
        if (!ok[0]) return new Resultado(false, "Falló la impresión: " + detalle[0]);
        return new Resultado(true, "Revise la hoja: al lado de cada nombre debe salir el texto o la imagen.\n"
                + "Si un renglón sale vacío, ese archivo no quedó en la impresora: vuelva a enviar los valores.");
    }

    private static final String FIN = "\r\n";

    /**
     * Prueba de impresión (pantalla de la impresora Bluetooth): una hoja corta con la fuente interna, la MAC y la
     * hora. Confirma la conexión y que imprime; para las fuentes y los PCX está {@link #imprimirComprobacion}.
     *
     * @return false si no se pudo encolar (sin impresora asociada)
     */
    public static boolean imprimirPrueba(btPrintFile servicio, String mac, ColaImpresion.Callback alTerminar) {
        if (servicio == null || !servicio.tieneImpresoraAsociada()) return false;
        String cuando = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
        String s = "! 0 200 200 260 1" + FIN + "JOURNAL" + FIN + "PAGE-WIDTH 816" + FIN
                + "T 4 0 20 10 PRUEBA DE IMPRESION" + FIN
                + "T 7 0 20 80 Impresora: " + ascii(mac == null ? "" : mac.trim()) + FIN
                + "T 7 0 20 115 Fecha: " + ascii(cuando) + FIN
                + "T 7 0 20 150 Conexion y cabezal OK si esta hoja salio completa y legible." + FIN
                + "LINE 20 200 796 200 3" + FIN
                + "FORM" + FIN + "PRINT" + FIN;
        return ColaImpresion.encolar(servicio, s.getBytes(LATIN1), "prueba de impresion", alTerminar);
    }

    /** CPCL de la comprobación: una etiqueta con las fuentes y una por cada PCX. */
    static byte[] comprobacion(File[] archivos, String ultimo) {
        List<String> fuentes = new ArrayList<>();
        List<String> imagenes = new ArrayList<>();
        for (File f : archivos) {
            String n = f.getName().toUpperCase(Locale.ROOT);
            if (n.endsWith(".TTF")) fuentes.add(n);
            else imagenes.add(n);
        }
        String cuando = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        int alto = 200 + fuentes.size() * 70 + 120;
        StringBuilder s = new StringBuilder();
        s.append("! 0 200 200 ").append(alto).append(" 1").append(FIN).append("JOURNAL").append(FIN).append("PAGE-WIDTH 816").append(FIN);
        s.append("T 4 0 20 10 COMPROBACION DE IMPRESORA").append(FIN);
        s.append("T 7 0 20 70 ").append(ascii(cuando)).append("  -  ").append(fuentes.size()).append(" fuentes, ")
                .append(imagenes.size()).append(" imagenes").append(FIN);
        s.append("T 7 0 20 100 Al lado de cada nombre debe salir texto. Vacio = falta el archivo.").append(FIN);
        s.append("LINE 20 135 796 135 2").append(FIN);
        int y = 155;
        for (String n : fuentes) {
            s.append("T 7 0 20 ").append(y + 10).append(' ').append(n).append(FIN);
            s.append("SCALE-TEXT ").append(n).append(" 12 12 260 ").append(y).append(" Factura EBSA 0123456789 $").append(FIN);
            y += 70;
        }
        s.append("T 7 0 20 ").append(y + 10).append(" Lenguaje enviado: ").append(ascii(lenguajeDe(ultimo))).append(FIN);
        s.append("FORM").append(FIN).append("PRINT").append(FIN);
        for (String n : imagenes) {
            // Solo la franja de arriba de la imagen (la etiqueta la recorta): basta para ver que está.
            s.append("! 0 200 200 300 1").append(FIN).append("JOURNAL").append(FIN).append("PAGE-WIDTH 816").append(FIN);
            s.append("T 7 0 20 10 ").append(n).append(" (parte de arriba):").append(FIN);
            s.append("PCX 0 40 !<").append(n).append(FIN);
            s.append("FORM").append(FIN).append("PRINT").append(FIN);
        }
        return s.toString().getBytes(LATIN1);
    }

    private static String lenguajeDe(String ultimo) {
        if (ultimo != null) {
            for (String l : ultimo.split("\n")) {
                if (l.startsWith("device.languages")) return l.substring(l.indexOf('=') + 1).trim();
            }
        }
        return "(sin dato)";
    }

    private static String ascii(String t) {
        return java.text.Normalizer.normalize(t == null ? "" : t, java.text.Normalizer.Form.NFD).replaceAll("[^\\x20-\\x7E]", "");
    }

    /** Lo último que se mandó (para mostrarlo en la pantalla), o null. */
    public static String ultimoEnvio(File dirTrabajo) {
        File f = new File(dirTrabajo, REGISTRO);
        if (!f.isFile()) return null;
        try {
            return new String(leer(f), Charset.forName("UTF-8")).trim();
        } catch (IOException e) {
            return null;
        }
    }

    /** {@code ! U1 setvar "clave" "valor"} */
    static byte[] setvar(String clave, String valor) {
        return ("! U1 setvar \"" + clave + "\" \"" + valor + "\"\r\n").getBytes(LATIN1);
    }

    /**
     * Guarda un archivo en la impresora (Zebra portátil, CPCL):
     * {@code ! CISDFCRC16 / CRC / NOMBRE / tamaño en 8 hex / checksum / datos}. CRC y checksum en 0000 = sin
     * verificación (el Bluetooth ya la hace).
     */
    static byte[] cisdf(String nombre, byte[] datos) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream(datos.length + 64);
        o.write(("! CISDFCRC16\r\n0000\r\n" + nombre.toUpperCase(Locale.ROOT) + "\r\n"
                + String.format(Locale.ROOT, "%08X", datos.length) + "\r\n0000\r\n").getBytes(LATIN1));
        o.write(datos);
        return o.toByteArray();
    }

    private static void registrar(File dir, String texto) {
        try (FileOutputStream o = new FileOutputStream(new File(dir, REGISTRO))) {
            o.write(texto.getBytes(Charset.forName("UTF-8")));
        } catch (IOException ignorado) {
            // solo es para mostrar el último envío
        }
    }

    private static String sha256(File f) {
        try {
            return ApiMovil.sha256(f);
        } catch (IOException e) {
            return "";
        }
    }

    private static byte[] leer(File f) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream((int) Math.max(0, f.length()));
        try (InputStream in = new FileInputStream(f)) {
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
        }
        return o.toByteArray();
    }
}
