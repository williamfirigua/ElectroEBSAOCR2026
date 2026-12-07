package com.gselectroCaqueta.accesoyseguridad;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Directorio único de la app: todo lo que antes quedaba suelto en la raíz del almacenamiento (DATOSDEENTRADA,
 * DATOSDESALIDA, LBLS, fotos, respaldos, DIRECCIONEIP.TXT...) va dentro de {@link #NOMBRE}.
 *
 * VariablesGlobales.directorioactual apunta a esta carpeta, así que las rutas de siempre
 * (directorioactual + "/DATOSDEENTRADA") quedan adentro sin tocar cada uso.
 *
 * La primera vez que se resuelve en el proceso, muda a la carpeta lo que haya quedado en la raíz de versiones
 * anteriores (también una ruta a medio leer). Si un archivo ya existe en los dos lados, se deja el de la carpeta
 * y el de la raíz no se toca.
 */
public final class CarpetaApp {

    public static final String NOMBRE = "OKINNOMFES";
    private static final String TAG = "CarpetaApp";
    private static final String ANDROID_DATA = "/Android/data/";

    /** Lo que la app dejaba en la raíz (nombres en mayúscula; en el celular se comparan sin distinguir). */
    private static final Set<String> SUELTOS_EN_RAIZ = new HashSet<>(Arrays.asList(
            "DATOSDEENTRADA", "DATOSDESALIDA", "LBLS", "AFORADORES", "BACKUPLECTURAS", "LECTURAMEDIDORES",
            "FOTOGRAFIASL", "DIRECCIONEIP.TXT", "ARCHIVOSCARGA.CFI", "ARCHIVOSDESCARGA.CFI", "ACUERDOS.TXT",
            "ADMINISTADORDEPDA.TXT", "IMPRESION.LOG", "VALORESFORMATO.LOG", "FECHADOR.TXT"));
    /** Carpetas de la app que vivían dentro de DCIM. */
    private static final String[] EN_DCIM = {"FOTOGRAFIASL", "SIMFABACKUP", "SYSBACKUP"};

    private static volatile boolean mudado;

    private CarpetaApp() {
    }

    /** Raíz del almacenamiento compartido (/storage/emulated/0), sacada de la carpeta de la app. */
    public static String raiz(Context ctx) {
        File f = ctx != null ? ctx.getExternalFilesDir(null) : null;
        if (f == null || f.getParent() == null) {
            return Environment.getExternalStorageDirectory().getAbsolutePath();
        }
        String p = f.getParent().replace('\\', '/');
        int i = p.indexOf(ANDROID_DATA);
        return i >= 0 ? p.substring(0, i) : p;
    }

    /** La carpeta única de la app. */
    public static String base(Context ctx) {
        return base(raiz(ctx));
    }

    /**
     * La carpeta única a partir de la raíz. Si ya es la carpeta (una ruta guardada o pasada entre pantallas),
     * la devuelve igual: se puede llamar sobre cualquier valor de directorioactual.
     */
    public static String base(String raiz) {
        if (raiz == null || raiz.trim().isEmpty()) {
            raiz = Environment.getExternalStorageDirectory().getAbsolutePath();
        }
        String r = raiz.trim();
        while (r.length() > 1 && r.endsWith("/")) {
            r = r.substring(0, r.length() - 1);
        }
        if (new File(r).getName().equalsIgnoreCase(NOMBRE)) {
            return r;
        }
        String base = r + "/" + NOMBRE;
        mudarDeLaRaiz(new File(r), new File(base));
        return base;
    }

    /** La carpeta única cuando no hay Context a mano (servicios, utilidades). */
    public static String base() {
        String actual = VariablesGlobales.directorioactual;
        return base(actual != null && !actual.trim().isEmpty() ? actual
                : Environment.getExternalStorageDirectory().getAbsolutePath());
    }

    private static synchronized void mudarDeLaRaiz(File raiz, File base) {
        if (mudado) {
            return;
        }
        try {
            if (!base.isDirectory() && !base.mkdirs()) {
                Log.e(TAG, "No se pudo crear " + base);
                return;
            }
            File[] hijos = raiz.listFiles();
            if (hijos == null) {
                // Sin permiso de almacenamiento todavía: se intenta otra vez en la siguiente llamada.
                Log.w(TAG, "No se pudo leer " + raiz);
                return;
            }
            mudado = true;
            for (File h : hijos) {
                String nombre = h.getName().toUpperCase(Locale.ROOT);
                if (SUELTOS_EN_RAIZ.contains(nombre)) {
                    mover(h, new File(base, nombre));
                }
            }
            File dcim = new File(raiz, "DCIM");
            File[] enDcim = dcim.listFiles();
            if (enDcim != null) {
                for (File h : enDcim) {
                    for (String n : EN_DCIM) {
                        if (h.getName().equalsIgnoreCase(n)) {
                            mover(h, new File(base, "DCIM/" + n));
                        }
                    }
                }
            }
        } catch (RuntimeException e) {
            Log.e(TAG, "Mudanza a " + NOMBRE + " incompleta", e);
        }
    }

    /** Mueve archivo o carpeta; si el destino ya existe, mezcla las carpetas y deja en la raíz lo repetido. */
    private static void mover(File origen, File destino) {
        if (!origen.exists()) {
            return;
        }
        if (!destino.exists()) {
            File padre = destino.getParentFile();
            if (padre != null && !padre.isDirectory()) {
                padre.mkdirs();
            }
            if (origen.renameTo(destino)) {
                Log.i(TAG, "Movido " + origen + " -> " + destino);
                return;
            }
        }
        if (origen.isDirectory() && (destino.isDirectory() || destino.mkdirs())) {
            File[] hijos = origen.listFiles();
            if (hijos != null) {
                for (File h : hijos) {
                    mover(h, new File(destino, h.getName()));
                }
            }
            String[] quedan = origen.list();
            if (quedan != null && quedan.length == 0) {
                origen.delete();
            }
            return;
        }
        Log.w(TAG, "Ya existe " + destino + ": se deja " + origen + " en la raíz");
    }
}
