package com.gselectroCaqueta.accesoyseguridad;

import android.content.Context;
import android.content.SharedPreferences;

import com.gselectroCaqueta.sync.ConfigSync;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Fecha de trabajo del Administrador y de Global (Utilidades del equipo): Android no deja cambiar la fecha del
 * celular, así que la app usa esta en lugar de "hoy" para la fecha de lectura, los días del período, el
 * vencimiento y Ahorrar Paga. Solo rige mientras el que trabaja es Administrador o Global; con un lector o un
 * supervisor la app usa la fecha real.
 */
public final class FechaTrabajo {

    private static final String PREFS = "EbsaFechaTrabajo";
    private static final String K_FECHA = "fecha"; // yyyyMMdd; vacío = hoy

    /** yyyyMMdd mientras rige; null = fecha real. */
    private static volatile String activa;

    private FechaTrabajo() {
    }

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Se llama al entrar a la liquidación y al cambiarla: decide si rige según el tipo del que ingresó. */
    public static void cargar(Context ctx) {
        String f = guardada(ctx);
        boolean puede = TipoOperador.esAdministrador(new ConfigSync(ctx).tipoOperador());
        activa = puede && !f.isEmpty() ? f : null;
    }

    /** La fecha guardada (yyyyMMdd) o vacío. */
    public static String guardada(Context ctx) {
        String f = prefs(ctx).getString(K_FECHA, "");
        return parsear(f) != null ? f : "";
    }

    /** @param yyyyMMdd vacío o null = volver a la fecha de hoy */
    public static void guardar(Context ctx, String yyyyMMdd) {
        String f = yyyyMMdd == null || parsear(yyyyMMdd) == null ? "" : yyyyMMdd;
        prefs(ctx).edit().putString(K_FECHA, f).commit();
        cargar(ctx);
    }

    public static boolean rige() {
        return activa != null;
    }

    /** Hoy, o la fecha de trabajo con la hora actual. */
    public static Date hoy() {
        Date f = parsear(activa);
        if (f == null) return new Date();
        Calendar dia = Calendar.getInstance();
        dia.setTime(f);
        Calendar c = Calendar.getInstance();
        c.set(dia.get(Calendar.YEAR), dia.get(Calendar.MONTH), dia.get(Calendar.DAY_OF_MONTH));
        return c.getTime();
    }

    /** dd/MM/yyyy de una fecha yyyyMMdd (vacío si no es válida). */
    public static String texto(String yyyyMMdd) {
        Date f = parsear(yyyyMMdd);
        return f == null ? "" : new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(f);
    }

    private static Date parsear(String yyyyMMdd) {
        if (yyyyMMdd == null || yyyyMMdd.length() != 8) return null;
        try {
            SimpleDateFormat df = new SimpleDateFormat("yyyyMMdd", Locale.US);
            df.setLenient(false);
            return df.parse(yyyyMMdd);
        } catch (ParseException e) {
            return null;
        }
    }
}
