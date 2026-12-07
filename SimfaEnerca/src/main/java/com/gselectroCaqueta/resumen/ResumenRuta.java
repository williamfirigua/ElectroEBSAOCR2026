package com.gselectroCaqueta.resumen;

import com.gselectroCaqueta.moduloanomalias.AnomaliaDeNoLectura;
import com.gselectroCaqueta.tablas.UtilPlanos;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Estado de la ruta cargada, calculado en UNA pasada secuencial por REGISTRO.SDA y CLIENTE.SDA.
 *
 * Reemplaza los recorridos que hacían MenuPrincipal.valcantidad() y ResumenEstadistico.resumenGlobal(): lectura
 * registro por registro con seek en el hilo de la pantalla, un Log.e por registro y conteos distintos en cada
 * pantalla. Sin dependencias de Android: se prueba en la JVM.
 *
 * Definiciones (una sola para toda la app):
 * - Registro procesado: tiene LEIDO, causa o lectura ("0" cuenta como vacío, como en la liquidación).
 *   Pendiente: los tres vacíos.
 * - Registro con anomalía: tiene causa de no lectura (CAUSADENOLECTURA), con o sin lectura.
 * - Cliente procesado: INDFACTURACION de CLIENTE.SDA F (impresa) o K (liquidada sin imprimir), o L (solo
 *   lectura) / otro sin registradores pendientes. Es lo que la liquidación compara contra el total de CLIENTE.TXT.
 * - Un cliente puede tener 2 o 3 registradores (activa, reactiva...): los conteos de clientes y de registradores
 *   NO se mezclan. Anomalías y "hoy" se dan de las dos formas (clientes distintos / registradores).
 * - Crítica: el LEIDO que escribe la liquidación (3 normal, 1 baja, 2 igual a la anterior, 7 alta,
 *   8 negativa / giro, 5 y 4 causa sin lectura).
 */
public final class ResumenRuta {

    public static final int LONGITUD_REGISTRO = 185;
    public static final int LONGITUD_CLIENTE_SDA = com.gselectroCaqueta.tablas.TablaClienteSalida.LONGITUD_REGISTRO;
    public static final int LONGITUD_CLIENTE_TXT = com.gselectroCaqueta.tablas.TablaEntradaClientes.LONGITUD_REGISTRO;

    // REGISTRO.SDA (mismos desplazamientos que TablaRegistroSalida.decodificar)
    static final int R_CLIENTE = 0, R_CLIENTE_L = 5;
    static final int R_CUENTA = 20, R_CUENTA_L = 10;
    static final int R_MEDIDOR = 42, R_MEDIDOR_L = 16;
    static final int R_LECTURA = 63, R_LECTURA_L = 10;
    static final int R_CAUSA = 96, R_CAUSA_L = 3;
    static final int R_COMENTARIO = 100, R_COMENTARIO_L = 3;
    static final int R_INFORME = 108, R_INFORME_L = 30;
    static final int R_FECHA = 165, R_FECHA_L = 8;
    static final int R_HORA = 174, R_HORA_L = 6;
    static final int R_LEIDO = 181;
    // CLIENTE.SDA
    static final int C_INDFACTURACION = 24;

    static final Charset LATIN1 = Charset.forName("ISO-8859-1");

    public enum Filtro { TODAS, PROCESADAS, PENDIENTES, ANOMALIAS }

    public enum Critica {
        PENDIENTE("Pendiente"),
        NORMAL("Normal"),
        BAJA("Consumo bajo"),
        IGUAL("Igual a la anterior"),
        ALTA("Consumo alto"),
        NEGATIVA("Negativa / giro"),
        SIN_LECTURA("Causa sin lectura"),
        PROCESADA("Procesada");

        public final String etiqueta;

        Critica(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        static Critica de(byte leido) {
            switch (leido) {
                case '3': return NORMAL;
                case '1': return BAJA;
                case '2': return IGUAL;
                case '7': return ALTA;
                case '8': return NEGATIVA;
                case '4':
                case '5': return SIN_LECTURA;
                default: return PROCESADA;
            }
        }
    }

    /** Una causa de no lectura: cuántos registradores la tienen y de cuántos clientes distintos. */
    public static final class ConteoCausa {
        public final String codigo;
        public final String descripcion;
        /** Registradores con la causa. */
        public final int cantidad;
        /** Clientes distintos con la causa en alguno de sus registradores. */
        public final int clientes;

        ConteoCausa(String codigo, String descripcion, int cantidad, int clientes) {
            this.codigo = codigo;
            this.descripcion = descripcion;
            this.cantidad = cantidad;
            this.clientes = clientes;
        }

        /** "12 clientes" o "12 clientes · 15 reg." si hay clientes con la causa en más de un registrador. */
        public String conteo() {
            return clientes + (clientes == 1 ? " cliente" : " clientes") + (cantidad != clientes ? " · " + cantidad + " reg." : "");
        }

        @Override
        public String toString() {
            return codigo + (descripcion.isEmpty() ? "" : " - " + descripcion) + " (" + conteo() + ")";
        }
    }

    // ------------------------------------------------------------------ por registro (índice 0 = posición 1)
    private int registros;
    private int[] cliente;
    private byte[] leido;
    private boolean[] pendiente;
    private String[] causa;      // normalizada (sin ceros a la izquierda); null si no tiene
    private String[] cuenta;     // sin ceros a la izquierda
    private String[] medidor;    // sin ceros a la izquierda

    // ------------------------------------------------------------------ totales
    private int registrosProcesados;
    private int registrosConCausa;
    private int registrosConComentario;
    private int registrosConInforme;
    private final int[] porCritica = new int[Critica.values().length];
    private List<ConteoCausa> causas = Collections.emptyList();

    private int totalClientes;
    private int clientesImpresos;
    private int clientesSinImprimir;
    private int clientesSoloLectura;
    private int clientesOtroEstado;
    private int clientesProcesados;
    private int clientesIncompletos;
    private boolean[] conRegistroPendiente = new boolean[0];

    private int clientesConCausa;
    private int clientesHoy;

    // ------------------------------------------------------------------ por cuenta (índice = cliente, 1..)
    // Lo que se le muestra al técnico va por CUENTA, como la web (una fila de regis_lecturas por cuenta):
    // una cuenta con activa y reactiva es una sola. Está leída si tiene algún registrador procesado (la web
    // la marca leída con la primera lectura que llega) y su crítica es la del primer registrador procesado.
    // Los contadores por registrador siguen igual: la liquidación los usa (CargaResumen.publicarGlobales).
    private int[] primerRegistroCliente = new int[0];   // posición 1..registros; 0 = sin registradores
    private int[] registrosCliente = new int[0];
    private int[] registroCriticaCliente = new int[0];  // primer registrador procesado; 0 = cuenta pendiente
    private int[] registroCausaCliente = new int[0];    // primer registrador con causa; 0 = sin causa
    private int cuentas;
    private int cuentasProcesadas;
    private int cuentasConComentario;
    private int cuentasConInforme;
    private final int[] porCriticaCuenta = new int[Critica.values().length];
    private int primerRegistroCuentaPendiente;

    private int primerRegistroPendiente;
    private int primerClientePendiente;

    private String primeraLectura = "";
    private String ultimaLectura = "";
    private int procesadosHoy;

    private String anioPeriodo = "";
    private String mesPeriodo = "";
    private String municipio = "";

    private ResumenRuta() {
    }

    /**
     * @param dirTrabajo   carpeta de trabajo (la que contiene DATOSDEENTRADA y DATOSDESALIDA)
     * @param hoyAAAAMMDD  fecha de hoy para contar lo procesado en el día
     * @param descripciones código normalizado -> descripción de la causa (ver {@link #cargarCausas(File)}); puede ser vacío
     * @throws IOException si falta REGISTRO.SDA o CLIENTE.SDA o no se pueden leer
     */
    public static ResumenRuta calcular(File dirTrabajo, String hoyAAAAMMDD, Map<String, String> descripciones) throws IOException {
        File registro = new File(dirTrabajo, "DATOSDESALIDA/REGISTRO.SDA");
        File clienteSda = new File(dirTrabajo, "DATOSDESALIDA/CLIENTE.SDA");
        File clienteTxt = new File(dirTrabajo, "DATOSDEENTRADA/CLIENTE.TXT");
        if (!registro.isFile()) throw new IOException("No existe " + registro.getName() + ": no hay ruta cargada");
        if (!clienteSda.isFile()) throw new IOException("No existe DATOSDESALIDA/" + clienteSda.getName());
        // Plano con otra longitud de registro (p. ej. CLIENTE.SDA de 252): los conteos saldrian cruzados.
        // El CLIENTE.SDA de 294 (sin DIASFACTURADOS) se convierte primero, como al abrirlo para liquidar.
        com.gselectroCaqueta.tablas.TablaClienteSalida.migrarFormatoAnterior(clienteSda);
        String formato = UtilPlanos.errorFormato(registro, LONGITUD_REGISTRO);
        if (formato == null) formato = UtilPlanos.errorFormato(clienteSda, LONGITUD_CLIENTE_SDA);
        if (formato != null) throw new IOException(formato);

        ResumenRuta r = new ResumenRuta();
        r.leerClientes(clienteSda);
        r.leerPeriodo(clienteTxt);
        r.leerRegistros(registro, hoyAAAAMMDD == null ? "" : hoyAAAAMMDD, descripciones == null ? Collections.<String, String>emptyMap() : descripciones);
        return r;
    }

    /** Catálogo de CAUSA_NL.TXT (código normalizado -> descripción). Vacío si no existe. */
    public static Map<String, String> cargarCausas(File causaNl) {
        Map<String, String> m = new HashMap<>();
        if (causaNl == null || !causaNl.isFile()) return m;
        AnomaliaDeNoLectura t = new AnomaliaDeNoLectura();
        if (!t.abrir_AnomaliaDeNoLectura(causaNl.getAbsolutePath())) return m;
        try {
            for (int i = 1; i <= t.getTotal_AnomaliaDeNoLectura(); i++) {
                t.lectura_AnomaliaDeNoLectura(i);
                String codigo = AnomaliaDeNoLectura.normalizarCodigo(t.getanomaliaDeNoLectura_CODIGO());
                if (!codigo.isEmpty() && !m.containsKey(codigo)) {
                    m.put(codigo, limpiar(t.getanomaliaDeNoLectura_DESCRIPCION()));
                }
            }
        } finally {
            t.Cerrar_AnomaliaDeNoLectura();
        }
        return m;
    }

    // ------------------------------------------------------------------ lectura de archivos

    /** INDFACTURACION por cliente; cliente[i] de REGISTRO.SDA apunta aquí (1 = primer registro). */
    private byte[] indicador = new byte[0];

    private void leerClientes(File clienteSda) throws IOException {
        int n = (int) (clienteSda.length() / LONGITUD_CLIENTE_SDA);
        indicador = new byte[n];
        byte[] rec = new byte[LONGITUD_CLIENTE_SDA];
        try (DataInputStream in = abrir(clienteSda)) {
            for (int i = 0; i < n; i++) {
                in.readFully(rec);
                byte ind = rec[C_INDFACTURACION];
                indicador[i] = ind;
                switch (ind) {
                    case 'F': clientesImpresos++; break;
                    case 'K': clientesSinImprimir++; break;
                    case 'L': clientesSoloLectura++; break;
                    case ' ':
                    case 0: break;
                    default: clientesOtroEstado++; break;
                }
            }
        } catch (EOFException e) {
            throw new IOException("CLIENTE.SDA cortado", e);
        }
        clientesProcesados = clientesImpresos + clientesSinImprimir + clientesSoloLectura + clientesOtroEstado;
        totalClientes = n;
    }

    private void leerPeriodo(File clienteTxt) {
        if (!clienteTxt.isFile() || clienteTxt.length() < 25) return;
        // La liquidación compara contra el total de CLIENTE.TXT: si difiere de CLIENTE.SDA manda el de entrada.
        int n = (int) (clienteTxt.length() / LONGITUD_CLIENTE_TXT);
        if (n > 0) totalClientes = n;
        byte[] cab = new byte[25];
        try (DataInputStream in = abrir(clienteTxt)) {
            in.readFully(cab);
            anioPeriodo = new String(cab, 0, 4, LATIN1).trim();
            mesPeriodo = new String(cab, 5, 2, LATIN1).trim();
            municipio = new String(cab, 21, 3, LATIN1).trim();
        } catch (IOException ignored) {
            // solo encabezado informativo
        }
    }

    private void leerRegistros(File registro, String hoy, Map<String, String> descripciones) throws IOException {
        int n = (int) (registro.length() / LONGITUD_REGISTRO);
        registros = n;
        cliente = new int[n];
        leido = new byte[n];
        pendiente = new boolean[n];
        causa = new String[n];
        cuenta = new String[n];
        medidor = new String[n];
        conRegistroPendiente = new boolean[indicador.length];
        Map<String, int[]> conteo = new HashMap<>();
        Map<String, java.util.BitSet> clientesPorCausa = new HashMap<>();
        java.util.BitSet clientesCausa = new java.util.BitSet();
        java.util.BitSet deHoy = new java.util.BitSet();
        java.util.BitSet clientesComentario = new java.util.BitSet();
        java.util.BitSet clientesInforme = new java.util.BitSet();
        byte[] rec = new byte[LONGITUD_REGISTRO];
        String minimo = null, maximo = null;

        try (DataInputStream in = abrir(registro)) {
            for (int i = 0; i < n; i++) {
                in.readFully(rec);
                cliente[i] = entero(rec, R_CLIENTE, R_CLIENTE_L);
                cuenta[i] = sinCeros(texto(rec, R_CUENTA, R_CUENTA_L));
                medidor[i] = sinCeros(texto(rec, R_MEDIDOR, R_MEDIDOR_L));
                byte l = rec[R_LEIDO];
                leido[i] = l;
                // Mismo criterio que MenuDeLiquidacion (validar registro leído): "0" vale como vacío.
                String lecturaTxt = texto(rec, R_LECTURA, R_LECTURA_L);
                String causaTxt = texto(rec, R_CAUSA, R_CAUSA_L);
                boolean conLectura = !lecturaTxt.isEmpty() && !lecturaTxt.equals("0");
                boolean conCausa = !causaTxt.isEmpty() && !causaTxt.equals("0");
                boolean conLeido = l != ' ' && l != 0;
                String c = conCausa ? AnomaliaDeNoLectura.normalizarCodigo(causaTxt) : "";

                if (!conLeido && !conCausa && !conLectura) {
                    pendiente[i] = true;
                    porCritica[Critica.PENDIENTE.ordinal()]++;
                    if (primerRegistroPendiente == 0) primerRegistroPendiente = i + 1;
                    if (primerClientePendiente == 0 && cliente[i] > 0) primerClientePendiente = cliente[i];
                    int ci = cliente[i] - 1;
                    if (ci >= 0 && ci < conRegistroPendiente.length) conRegistroPendiente[ci] = true;
                    continue;
                }

                registrosProcesados++;
                porCritica[(conLeido ? Critica.de(l) : (conCausa ? Critica.SIN_LECTURA : Critica.PROCESADA)).ordinal()]++;
                if (conCausa) {
                    causa[i] = c.intern(); // pocas decenas de códigos distintos
                    registrosConCausa++;
                    int[] k = conteo.get(causa[i]);
                    if (k == null) conteo.put(causa[i], k = new int[1]);
                    k[0]++;
                    if (cliente[i] > 0) {
                        clientesCausa.set(cliente[i]);
                        java.util.BitSet b = clientesPorCausa.get(causa[i]);
                        if (b == null) clientesPorCausa.put(causa[i], b = new java.util.BitSet());
                        b.set(cliente[i]);
                    }
                }
                if (!vacio(rec, R_COMENTARIO, R_COMENTARIO_L)) {
                    registrosConComentario++;
                    // Por cuenta, como la web: "000" no es una observación.
                    if (cliente[i] > 0 && !soloCeros(rec, R_COMENTARIO, R_COMENTARIO_L)) clientesComentario.set(cliente[i]);
                }
                if (!vacio(rec, R_INFORME, R_INFORME_L)) {
                    registrosConInforme++;
                    if (cliente[i] > 0) clientesInforme.set(cliente[i]);
                }

                String fecha = texto(rec, R_FECHA, R_FECHA_L);
                String hora = texto(rec, R_HORA, R_HORA_L);
                if (fecha.length() == 8 && soloDigitos(fecha)) {
                    if (fecha.equals(hoy)) {
                        procesadosHoy++;
                        if (cliente[i] > 0) deHoy.set(cliente[i]);
                    }
                    String momento = fecha + (hora.length() == 6 && soloDigitos(hora) ? hora : "000000");
                    if (minimo == null || momento.compareTo(minimo) < 0) minimo = momento;
                    if (maximo == null || momento.compareTo(maximo) > 0) maximo = momento;
                }
            }
        } catch (EOFException e) {
            throw new IOException("REGISTRO.SDA cortado", e);
        }

        clientesConCausa = clientesCausa.cardinality();
        clientesHoy = deHoy.cardinality();
        cuentasConComentario = clientesComentario.cardinality();
        cuentasConInforme = clientesInforme.cardinality();
        contarPorCuenta();
        primeraLectura = minimo == null ? "" : minimo;
        ultimaLectura = maximo == null ? "" : maximo;

        // Un cliente con L (u otro estado distinto de F/K) y algún registrador sin leer sigue pendiente: la
        // liquidación escribe L tras cada registrador (cuentas con activa + reactiva leídas a medias).
        int incompletos = 0;
        for (int i = 0; i < indicador.length; i++) {
            byte ind = indicador[i];
            if (conRegistroPendiente[i] && ind != ' ' && ind != 0 && ind != 'F' && ind != 'K') incompletos++;
        }
        clientesProcesados -= incompletos;
        clientesIncompletos = incompletos;
        if (primerClientePendiente == 0) {
            // Sin registros pendientes puede quedar un cliente en blanco (p. ej. sin registradores): la
            // liquidación debe abrir en ese.
            for (int i = 0; i < indicador.length; i++) {
                if (indicador[i] == ' ' || indicador[i] == 0) {
                    primerClientePendiente = i + 1;
                    break;
                }
            }
        }

        List<ConteoCausa> lista = new ArrayList<>(conteo.size());
        for (Map.Entry<String, int[]> e : conteo.entrySet()) {
            String d = descripciones.get(e.getKey());
            java.util.BitSet b = clientesPorCausa.get(e.getKey());
            lista.add(new ConteoCausa(e.getKey(), d == null ? "" : d, e.getValue()[0], b == null ? 0 : b.cardinality()));
        }
        Collections.sort(lista, (a, b) -> a.clientes != b.clientes ? b.clientes - a.clientes
                : a.cantidad != b.cantidad ? b.cantidad - a.cantidad : compararCodigo(a.codigo, b.codigo));
        causas = Collections.unmodifiableList(lista);
    }

    private void contarPorCuenta() {
        int nc = Math.max(totalClientes, indicador.length);
        for (int i = 0; i < registros; i++) nc = Math.max(nc, cliente[i]);
        primerRegistroCliente = new int[nc + 1];
        registrosCliente = new int[nc + 1];
        registroCriticaCliente = new int[nc + 1];
        registroCausaCliente = new int[nc + 1];
        for (int i = 0; i < registros; i++) {
            int c = cliente[i];
            if (c <= 0) continue;
            int pos = i + 1;
            if (primerRegistroCliente[c] == 0) primerRegistroCliente[c] = pos;
            registrosCliente[c]++;
            if (!pendiente[i] && registroCriticaCliente[c] == 0) registroCriticaCliente[c] = pos;
            if (causa[i] != null && registroCausaCliente[c] == 0) registroCausaCliente[c] = pos;
        }
        for (int c = 1; c <= nc; c++) {
            if (primerRegistroCliente[c] == 0) continue; // sin registradores: no es una cuenta de la ruta
            cuentas++;
            if (registroCriticaCliente[c] > 0) {
                cuentasProcesadas++;
                porCriticaCuenta[criticaDe(registroCriticaCliente[c]).ordinal()]++;
            } else {
                porCriticaCuenta[Critica.PENDIENTE.ordinal()]++;
                if (primerRegistroCuentaPendiente == 0) primerRegistroCuentaPendiente = primerRegistroCliente[c];
            }
        }
    }

    // ------------------------------------------------------------------ consultas por cuenta

    /**
     * Una posición por cuenta que cumple el filtro, en orden de ruta: la de su primer registrador (en
     * ANOMALIAS, la del primer registrador con la causa). La búsqueda mira todos sus registradores.
     */
    public int[] filtrarCuentas(Filtro filtro, String soloCausa, String texto) {
        String q = texto == null ? "" : texto.trim().toUpperCase(Locale.ROOT);
        if (!q.isEmpty() && soloDigitos(q)) q = sinCeros(q);
        int[] r = new int[cuentas];
        int k = 0;
        for (int c = 1; c < primerRegistroCliente.length; c++) {
            int p = primerRegistroCliente[c];
            if (p == 0) continue;
            int mostrar = p;
            switch (filtro) {
                case PROCESADAS:
                    if (registroCriticaCliente[c] == 0) continue;
                    break;
                case PENDIENTES:
                    if (registroCriticaCliente[c] != 0) continue;
                    break;
                case ANOMALIAS:
                    mostrar = registroConCausa(c, soloCausa);
                    if (mostrar == 0) continue;
                    break;
                default:
                    break;
            }
            if (!q.isEmpty() && !coincide(c, q)) continue;
            r[k++] = mostrar;
        }
        int[] exacto = new int[k];
        System.arraycopy(r, 0, exacto, 0, k);
        return exacto;
    }

    public int contarCuentas(Filtro filtro) {
        switch (filtro) {
            case PROCESADAS: return cuentasProcesadas;
            case PENDIENTES: return cuentas - cuentasProcesadas;
            case ANOMALIAS: return clientesConCausa;
            default: return cuentas;
        }
    }

    /** Estado de la cuenta del registrador: la crítica de su primer registrador procesado, o Pendiente. */
    public Critica criticaCuentaDe(int posicion) {
        int c = cliente[posicion - 1];
        if (c <= 0 || c >= registroCriticaCliente.length) return criticaDe(posicion);
        return registroCriticaCliente[c] == 0 ? Critica.PENDIENTE : criticaDe(registroCriticaCliente[c]);
    }

    /** Causa de la cuenta del registrador (la del primer registrador que tenga una) o null. */
    public String causaCuentaDe(int posicion) {
        int c = cliente[posicion - 1];
        if (c <= 0 || c >= registroCausaCliente.length) return causaDe(posicion);
        return registroCausaCliente[c] == 0 ? null : causa[registroCausaCliente[c] - 1];
    }

    /** Cuántos registradores tiene la cuenta del registrador (activa, reactiva...). */
    public int registradoresDe(int posicion) {
        int c = cliente[posicion - 1];
        return c <= 0 || c >= registrosCliente.length ? 1 : registrosCliente[c];
    }

    /** Registradores de la cuenta c: desde el primero, mientras sigan siendo de c (van seguidos). */
    private int registroConCausa(int c, String soloCausa) {
        for (int i = primerRegistroCliente[c] - 1; i < registros && cliente[i] == c; i++) {
            if (causa[i] != null && (soloCausa == null || soloCausa.equals(causa[i]))) return i + 1;
        }
        return 0;
    }

    private boolean coincide(int c, String q) {
        for (int i = primerRegistroCliente[c] - 1; i < registros && cliente[i] == c; i++) {
            if (cuenta[i].contains(q) || medidor[i].toUpperCase(Locale.ROOT).contains(q)) return true;
        }
        return false;
    }

    public int getCuentas() { return cuentas; }
    public int getCuentasProcesadas() { return cuentasProcesadas; }
    public int getCuentasPendientes() { return cuentas - cuentasProcesadas; }
    /** Cuentas con causa de no lectura en alguno de sus registradores. */
    public int getCuentasConCausa() { return clientesConCausa; }
    public int getCuentasConComentario() { return cuentasConComentario; }
    public int getCuentasConInforme() { return cuentasConInforme; }
    public int getPorCriticaCuenta(Critica c) { return porCriticaCuenta[c.ordinal()]; }
    /** Primer registrador de la primera cuenta sin nada procesado (0 = ninguna). */
    public int getPrimerRegistroCuentaPendiente() { return primerRegistroCuentaPendiente; }

    /** Porcentaje de cuentas con algún registrador procesado (0..100). */
    public int getAvanceCuentas() {
        return cuentas <= 0 ? 0 : (int) Math.min(100, (cuentasProcesadas * 100L) / cuentas);
    }

    // ------------------------------------------------------------------ consultas

    /**
     * Posiciones (1..registros) que cumplen el filtro, en orden de ruta.
     *
     * @param soloCausa con ANOMALIAS, limita a esa causa (código normalizado); null = todas
     * @param texto     busca en cuenta y medidor (ignora ceros a la izquierda); null o vacío = sin búsqueda
     */
    public int[] filtrar(Filtro filtro, String soloCausa, String texto) {
        String q = texto == null ? "" : texto.trim().toUpperCase(Locale.ROOT);
        if (!q.isEmpty() && soloDigitos(q)) q = sinCeros(q);
        int[] r = new int[registros];
        int k = 0;
        for (int i = 0; i < registros; i++) {
            switch (filtro) {
                case PROCESADAS:
                    if (pendiente[i]) continue;
                    break;
                case PENDIENTES:
                    if (!pendiente[i]) continue;
                    break;
                case ANOMALIAS:
                    if (causa[i] == null || (soloCausa != null && !soloCausa.equals(causa[i]))) continue;
                    break;
                default:
                    break;
            }
            if (!q.isEmpty() && !cuenta[i].contains(q) && !medidor[i].toUpperCase(Locale.ROOT).contains(q)) continue;
            r[k++] = i + 1;
        }
        int[] exacto = new int[k];
        System.arraycopy(r, 0, exacto, 0, k);
        return exacto;
    }

    public int contar(Filtro filtro) {
        switch (filtro) {
            case PROCESADAS: return registrosProcesados;
            case PENDIENTES: return registros - registrosProcesados;
            case ANOMALIAS: return registrosConCausa;
            default: return registros;
        }
    }

    public int clienteDe(int posicion) {
        return cliente[posicion - 1];
    }

    public boolean esPendiente(int posicion) {
        return pendiente[posicion - 1];
    }

    public Critica criticaDe(int posicion) {
        int i = posicion - 1;
        if (pendiente[i]) return Critica.PENDIENTE;
        byte l = leido[i];
        if (l != ' ' && l != 0) return Critica.de(l);
        return causa[i] != null ? Critica.SIN_LECTURA : Critica.PROCESADA;
    }

    /** Código normalizado de la causa o null. */
    public String causaDe(int posicion) {
        return causa[posicion - 1];
    }

    public String descripcionCausa(String codigo) {
        if (codigo == null) return "";
        for (ConteoCausa c : causas) if (c.codigo.equals(codigo)) return c.descripcion;
        return "";
    }

    public int getRegistros() { return registros; }
    public int getRegistrosProcesados() { return registrosProcesados; }
    public int getRegistrosPendientes() { return registros - registrosProcesados; }
    public int getRegistrosConCausa() { return registrosConCausa; }
    public int getRegistrosConComentario() { return registrosConComentario; }
    public int getRegistrosConInforme() { return registrosConInforme; }
    public int getPorCritica(Critica c) { return porCritica[c.ordinal()]; }
    public List<ConteoCausa> getCausas() { return causas; }

    public int getTotalClientes() { return totalClientes; }
    public int getClientesProcesados() { return clientesProcesados; }
    public int getClientesPendientes() { return Math.max(0, totalClientes - clientesProcesados); }
    public int getClientesImpresos() { return clientesImpresos; }
    public int getClientesSinImprimir() { return clientesSinImprimir; }
    public int getClientesSoloLectura() { return clientesSoloLectura; }
    public int getClientesOtroEstado() { return clientesOtroEstado; }
    /** Clientes con L (u otro) y algún registrador sin leer: cuentan como pendientes. */
    public int getClientesIncompletos() { return clientesIncompletos; }

    /** Posición del primer registro pendiente (0 = ninguno). */
    public int getPrimerRegistroPendiente() { return primerRegistroPendiente; }

    /** Cliente (índice en CLIENTE.TXT) donde debe abrir la liquidación (0 = ruta terminada). */
    public int getPrimerClientePendiente() { return primerClientePendiente; }

    /** AAAAMMDDhhmmss o vacío. */
    public String getPrimeraLectura() { return primeraLectura; }
    public String getUltimaLectura() { return ultimaLectura; }
    /** Registradores procesados hoy. */
    public int getProcesadosHoy() { return procesadosHoy; }
    /** Clientes distintos con algún registrador procesado hoy. */
    public int getClientesHoy() { return clientesHoy; }
    /** Clientes distintos con causa de no lectura en alguno de sus registradores. */
    public int getClientesConCausa() { return clientesConCausa; }

    public String getAnioPeriodo() { return anioPeriodo; }
    public String getMesPeriodo() { return mesPeriodo; }
    public String getMunicipio() { return municipio; }

    /** Porcentaje de clientes procesados (0..100). */
    public int getAvance() {
        return totalClientes <= 0 ? 0 : (int) Math.min(100, (clientesProcesados * 100L) / totalClientes);
    }

    /** Porcentaje de registros (registradores) procesados (0..100): registrosProcesados / registros. */
    public int getAvanceRegistros() {
        return registros <= 0 ? 0 : (int) Math.min(100, (registrosProcesados * 100L) / registros);
    }

    // ------------------------------------------------------------------ utilidades

    private static DataInputStream abrir(File f) throws IOException {
        InputStream in = new BufferedInputStream(new FileInputStream(f), 64 * 1024);
        return new DataInputStream(in);
    }

    static String texto(byte[] b, int desde, int largo) {
        return new String(b, desde, largo, LATIN1).trim();
    }

    private static boolean vacio(byte[] b, int desde, int largo) {
        for (int i = desde; i < desde + largo; i++) {
            if (b[i] != ' ' && b[i] != 0) return false;
        }
        return true;
    }

    /** Solo ceros, espacios o nulos. */
    private static boolean soloCeros(byte[] b, int desde, int largo) {
        for (int i = desde; i < desde + largo; i++) {
            if (b[i] != '0' && b[i] != ' ' && b[i] != 0) return false;
        }
        return true;
    }

    private static int entero(byte[] b, int desde, int largo) {
        int v = 0;
        boolean alguno = false;
        for (int i = desde; i < desde + largo; i++) {
            byte c = b[i];
            if (c >= '0' && c <= '9') {
                v = v * 10 + (c - '0');
                alguno = true;
            } else if (c != ' ') {
                return 0;
            }
        }
        return alguno ? v : 0;
    }

    static String sinCeros(String s) {
        int i = 0;
        while (i < s.length() - 1 && s.charAt(i) == '0') i++;
        return s.substring(i);
    }

    static boolean soloDigitos(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (!Character.isDigit(s.charAt(i))) return false;
        return true;
    }

    private static int compararCodigo(String a, String b) {
        if (soloDigitos(a) && soloDigitos(b) && a.length() < 10 && b.length() < 10) {
            return Integer.compare(Integer.parseInt(a), Integer.parseInt(b));
        }
        return a.compareTo(b);
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim().replaceAll("\\s+", " ");
    }
}
