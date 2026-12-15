package com.gselectroCaqueta.accesoyseguridad;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;

import com.gselectroCaqueta.sync.ColaEnvio;
import com.gselectroCaqueta.sync.ColaEnvioSqlite;
import com.gselectroCaqueta.sync.ConfigSync;
import com.gselectroCaqueta.sync.EventoMovil;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Cierres inesperados de la app (la app "se revienta"): antes de que Android la cierre se escribe el error en
 * DATOSDESALIDA/CIERRES.LOG (pantalla, version, hilo y la traza) y se deja el evento cierre_app pendiente; al
 * volver a abrir la app ese evento entra a la cola de envio y llega a la oficina con lo demas.
 * <p>
 * No cambia lo que pasa en pantalla: despues de anotar se le pasa el error al manejador de Android, que
 * cierra la app como siempre.
 */
public final class CierresApp {

    public static final String ARCHIVO = "CIERRES.LOG";
    private static final String PENDIENTES = "cierres_pendientes";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int MAX_TRAZA = 6000;

    /** Pantalla al frente (la ultima que paso por onResume). */
    private static volatile String pantalla = "";

    private CierresApp() {
    }

    public static void instalar(final Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(Activity a) { pantalla = a.getClass().getSimpleName(); }
            @Override public void onActivityCreated(Activity a, Bundle b) { }
            @Override public void onActivityStarted(Activity a) { }
            @Override public void onActivityPaused(Activity a) { }
            @Override public void onActivityStopped(Activity a) { }
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
            @Override public void onActivityDestroyed(Activity a) { }
        });
        final Thread.UncaughtExceptionHandler anterior = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) -> {
            try {
                anotar(app, hilo, error);
            } catch (Throwable ignorado) {
                // anotar nunca debe impedir el cierre normal
            }
            if (anterior != null) anterior.uncaughtException(hilo, error);
        });
        encolarPendientes(app);
    }

    private static void anotar(Context ctx, Thread hilo, Throwable error) throws Exception {
        long ahora = System.currentTimeMillis();
        String cuando = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(new Date(ahora));
        StringWriter sw = new StringWriter();
        error.printStackTrace(new PrintWriter(sw));
        String traza = sw.toString();
        if (traza.length() > MAX_TRAZA) traza = traza.substring(0, MAX_TRAZA) + "\n...";
        String version = version(ctx);

        // 1. En el celular, legible: DATOSDESALIDA/CIERRES.LOG
        String dir = VariablesGlobales.directorioactual;
        if (dir == null || dir.trim().isEmpty()) dir = CarpetaApp.base(ctx);
        File salida = new File(dir, "DATOSDESALIDA");
        if (salida.isDirectory() || salida.mkdirs()) {
            try (FileOutputStream o = new FileOutputStream(new File(salida, ARCHIVO), true)) {
                o.write(("==== " + cuando + " | " + version + " | pantalla " + pantalla + " | hilo " + hilo.getName()
                        + " | " + Build.MANUFACTURER + " " + Build.MODEL + " Android " + Build.VERSION.RELEASE + "\n"
                        + traza + "\n").getBytes(UTF8));
            }
        }

        // 2. Para la oficina: el evento queda en la carpeta interna y entra a la cola al abrir de nuevo la app
        //    (en este momento la app se esta cerrando: no se toca la base de datos).
        Map<String, Object> d = new LinkedHashMap<>();
        d.put("pantalla", pantalla);
        d.put("version", version);
        d.put("hilo", hilo.getName());
        d.put("equipo", Build.MANUFACTURER + " " + Build.MODEL + " Android " + Build.VERSION.RELEASE);
        d.put("error", String.valueOf(error));
        d.put("traza", traza);
        String uid = EventoMovil.nuevoUid();
        File pend = new File(ctx.getFilesDir(), PENDIENTES);
        if (pend.isDirectory() || pend.mkdirs()) {
            try (FileOutputStream o = new FileOutputStream(new File(pend, uid + ".json"))) {
                o.write(EventoMovil.armar(uid, EventoMovil.CIERRE_APP, "", "", "", ahora, null, null, d).getBytes(UTF8));
            }
        }
    }

    /** Al abrir la app: los cierres anotados pasan a la cola de envio (se mandan cuando corra la sincronizacion). */
    private static void encolarPendientes(Context ctx) {
        try {
            File[] f = new File(ctx.getFilesDir(), PENDIENTES).listFiles((d, n) -> n.endsWith(".json"));
            if (f == null || f.length == 0 || !ConfigSync.modoRest(ctx)) return;
            ColaEnvioSqlite cola = ColaEnvioSqlite.de(ctx);
            for (File x : f) {
                String uid = x.getName().substring(0, x.getName().length() - 5);
                cola.encolar(ColaEnvio.EVENTO, uid, leer(x), null);
                //noinspection ResultOfMethodCallIgnored
                x.delete();
            }
        } catch (Exception ignorado) {
            // queda para la proxima vez que se abra la app
        }
    }

    private static String leer(File f) throws Exception {
        byte[] b = new byte[(int) f.length()];
        try (FileInputStream in = new FileInputStream(f)) {
            int n = 0;
            while (n < b.length) {
                int r = in.read(b, n, b.length - n);
                if (r < 0) break;
                n += r;
            }
        }
        return new String(b, UTF8);
    }

    private static String version(Context ctx) {
        try {
            return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "?";
        }
    }
}
