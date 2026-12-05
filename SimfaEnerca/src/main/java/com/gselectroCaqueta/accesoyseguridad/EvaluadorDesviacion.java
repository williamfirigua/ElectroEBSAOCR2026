package com.gselectroCaqueta.accesoyseguridad;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Evaluación de desviaciones significativas (Res. CREG 105 007 + analítica EBSA) para el medidor 1 (activa).
 *
 * El consumo se evalúa normalizado al período de facturación: consumo * (30 * periodicidad) / días transcurridos,
 * donde los días son días de calendario entre la fecha de la lectura anterior y la actual (la hora no cuenta) y la periodicidad son
 * los meses del ciclo (1 mensual, 3 trimestral). Las bandas de lm_suscriptor_dsvcion vienen en esa misma escala
 * (en rutas trimestrales equivalen a 3 meses). El consumo que se factura cuando la decisión es REAL sigue siendo
 * el consumo medido, sin normalizar.
 *
 * Sin dependencias de Android para poder probarla con JUnit.
 */
public final class EvaluadorDesviacion {

    public static final int DIAS_BASE = 30;
    /** Días por mes de periodicidad por encima de los cuales la fecha anterior se considera no confiable (p. ej. fecha por defecto). */
    public static final int DIAS_MAXIMOS_POR_MES = 100;
    private static final long MS_DIA = 24L * 60 * 60 * 1000;
    private static final String[] FORMATOS_FECHA = {"dd/MM/yyyy HH:mm:ss", "dd/MM/yyyy HH:mm", "dd/MM/yyyy",
            "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd"};

    public enum Decision {
        /** Cuenta estacionaria o nueva: se liquida por diferencia (paso 2/3 → 8). */
        REAL_ESTACIONARIA_O_NUEVA,
        /** Dentro de la banda de la resolución (paso 4 → 8). */
        REAL_BANDA_RESOLUCION,
        /** Por debajo de la banda de la resolución: no se cobra promedio. */
        REAL_BAJO_BANDA,
        /** Fuera de la resolución pero no supera el consumo de subsistencia (5a → 9). */
        REAL_SUBSISTENCIA,
        /** Cambio de clase, nivel de tensión o normalización (5b → 9). */
        REAL_CAMBIOS,
        /** Dentro de la banda de tipo de uso, ciclo y clase (6a → 9). */
        REAL_BANDA_TIPO_USO,
        /** Dentro del mínimo y máximo de los últimos 12 meses (6b → 9). */
        REAL_BANDA_ANUAL,
        /** Fuera de todas las bandas: promedio, observación 18 y remisión a inspección (paso 7). */
        PROMEDIO;

        public boolean cobraPromedio() {
            return this == PROMEDIO;
        }
    }

    /** Valores de lm_suscriptor_dsvcion para la cuenta. Un límite <= 0 en subsistencia o tipo de uso se toma como no definido. */
    public static final class Bandas {
        final String lqdaCsmo;
        final double liRes, lsRes, lsSubs, liAnual, lsAnual, liTpoUs, lsTpoUs;
        final boolean cambioClase, cambioNivel, normalizacion;

        public Bandas(String lqdaCsmo, double liRes, double lsRes, double lsSubs, double liAnual, double lsAnual,
                      double liTpoUs, double lsTpoUs, boolean cambioClase, boolean cambioNivel, boolean normalizacion) {
            this.lqdaCsmo = lqdaCsmo == null ? "" : lqdaCsmo.trim().toUpperCase(Locale.ROOT);
            this.liRes = liRes;
            this.lsRes = lsRes;
            this.lsSubs = lsSubs;
            this.liAnual = liAnual;
            this.lsAnual = lsAnual;
            this.liTpoUs = liTpoUs;
            this.lsTpoUs = lsTpoUs;
            this.cambioClase = cambioClase;
            this.cambioNivel = cambioNivel;
            this.normalizacion = normalizacion;
        }
    }

    public static final class Resultado {
        public final Decision decision;
        public final double consumoNormalizado;
        public final int dias;

        Resultado(Decision decision, double consumoNormalizado, int dias) {
            this.decision = decision;
            this.consumoNormalizado = consumoNormalizado;
            this.dias = dias;
        }
    }

    private EvaluadorDesviacion() {
    }

    /**
     * Días de calendario entre la fecha de la lectura anterior y la actual: solo cuenta la fecha, no la hora
     * (del 18/09 a cualquier hora al 14/10 a cualquier hora son 26 días). Devuelve los días base del período
     * (30 * periodicidad, equivale a no normalizar) si la fecha anterior no es válida (vacía o en ceros), si el
     * resultado no es positivo o si supera {@link #DIAS_MAXIMOS_POR_MES} por mes del período.
     */
    public static int diasTranscurridos(String fechaLecturaAnterior, Date fechaLecturaActual, int periodicidadMeses) {
        int meses = periodicidadValida(periodicidadMeses);
        int diasBase = DIAS_BASE * meses;
        Date anterior = parsearFecha(fechaLecturaAnterior);
        if (anterior == null || fechaLecturaActual == null) {
            return diasBase;
        }
        long dias = diasEntreFechas(anterior, fechaLecturaActual);
        return dias > 0 && dias <= (long) DIAS_MAXIMOS_POR_MES * meses ? (int) dias : diasBase;
    }

    /** Días de calendario de una fecha a otra, sin tener en cuenta la hora. */
    static long diasEntreFechas(Date desde, Date hasta) {
        return Math.round((inicioDelDia(hasta) - inicioDelDia(desde)) / (double) MS_DIA);
    }

    private static long inicioDelDia(Date fecha) {
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** Ruta mensual. */
    public static int diasTranscurridos(String fechaLecturaAnterior, Date fechaLecturaActual) {
        return diasTranscurridos(fechaLecturaAnterior, fechaLecturaActual, 1);
    }

    /**
     * Igual que {@link #diasTranscurridos(String, Date, int)} pero recibiendo la fecha actual como texto:
     * la FECHA_FACTURADA que llega en la liquidación automática. Si ese texto viene vacío o no es una fecha
     * válida se usa la fecha del equipo (hoy), de modo que la lectura manual —que no trae ese dato— sigue
     * comportándose igual que antes.
     */
    public static int diasTranscurridos(String fechaLecturaAnterior, String fechaLecturaActual, int periodicidadMeses) {
        Date actual = parsearFecha(fechaLecturaActual);
        return diasTranscurridos(fechaLecturaAnterior, actual != null ? actual : FechaTrabajo.hoy(), periodicidadMeses);
    }

    /**
     * Parsea una fecha en los formatos aceptados ({@code dd/MM/yyyy} o {@code yyyy-MM-dd}, con o sin hora).
     * Devuelve {@code null} si el texto viene vacío, en ceros o no es una fecha válida. La hora no se usa para
     * contar los días.
     */
    public static Date parsearFecha(String texto) {
        if (texto == null) {
            return null;
        }
        String t = texto.trim();
        if (t.isEmpty()) {
            return null;
        }
        for (String formato : FORMATOS_FECHA) {
            SimpleDateFormat sdf = new SimpleDateFormat(formato, Locale.ROOT);
            sdf.setLenient(false);
            try {
                return sdf.parse(t);
            } catch (ParseException ignored) {
                // siguiente formato
            }
        }
        return null;
    }

    private static int periodicidadValida(int periodicidadMeses) {
        return periodicidadMeses > 0 ? periodicidadMeses : 1;
    }

    public static double normalizar(double consumo, int dias, int periodicidadMeses) {
        return dias > 0 ? consumo * DIAS_BASE * periodicidadValida(periodicidadMeses) / dias : consumo;
    }

    public static Resultado evaluar(double consumoMedido, int dias, int periodicidadMeses, Bandas b) {
        double c = normalizar(consumoMedido, dias, periodicidadMeses);
        return new Resultado(decidir(c, b), c, dias);
    }

    /** Ruta mensual. */
    public static Resultado evaluar(double consumoMedido, int dias, Bandas b) {
        return evaluar(consumoMedido, dias, 1, b);
    }

    static Decision decidir(double c, Bandas b) {
        if ("E".equals(b.lqdaCsmo) || "N".equals(b.lqdaCsmo)) {
            return Decision.REAL_ESTACIONARIA_O_NUEVA;
        }
        if (c >= b.liRes && c <= b.lsRes) {
            return Decision.REAL_BANDA_RESOLUCION;
        }
        if (c < b.liRes) {
            return Decision.REAL_BAJO_BANDA;
        }
        if (b.lsSubs <= 0 || c <= b.lsSubs) {
            return Decision.REAL_SUBSISTENCIA;
        }
        if (b.cambioClase || b.cambioNivel || b.normalizacion) {
            return Decision.REAL_CAMBIOS;
        }
        if (b.lsTpoUs <= 0 || (c >= b.liTpoUs && c <= b.lsTpoUs)) {
            return Decision.REAL_BANDA_TIPO_USO;
        }
        if (c >= b.liAnual && c <= b.lsAnual) {
            return Decision.REAL_BANDA_ANUAL;
        }
        return Decision.PROMEDIO;
    }
}
