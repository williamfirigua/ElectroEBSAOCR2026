package com.gselectroCaqueta.accesoyseguridad;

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

    public enum Decision {
        /** Cuenta nueva por debajo del tope de 2.000: se liquida por diferencia. */
        REAL_ESTACIONARIA_O_NUEVA,
        /** Dentro de la banda de la resolución (paso 4 → 8). */
        REAL_BANDA_RESOLUCION,
        /** Por debajo de la banda de la resolución: no se cobra promedio. */
        REAL_BAJO_BANDA,
        /** Fuera de la resolución pero no supera el consumo de subsistencia (5a → 9). */
        REAL_SUBSISTENCIA,
        /** Estacionaria, normalización o cambio de clase o nivel por encima de la RES: PRMDIO × 3 alcanza el consumo. */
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
        /** PRMDIO de lm_suscriptor_dsvccion: promedio del periodo (ya en escala de 30 × periodicidad). */
        final double prmdio;

        public Bandas(String lqdaCsmo, double liRes, double lsRes, double lsSubs, double liAnual, double lsAnual,
                      double liTpoUs, double lsTpoUs, boolean cambioClase, boolean cambioNivel, boolean normalizacion) {
            this(lqdaCsmo, liRes, lsRes, lsSubs, liAnual, lsAnual, liTpoUs, lsTpoUs, cambioClase, cambioNivel, normalizacion, 0);
        }

        public Bandas(String lqdaCsmo, double liRes, double lsRes, double lsSubs, double liAnual, double lsAnual,
                      double liTpoUs, double lsTpoUs, boolean cambioClase, boolean cambioNivel, boolean normalizacion,
                      double prmdio) {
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
            this.prmdio = prmdio;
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
     * Fecha (a las 00:00) de un texto en cualquiera de los formatos que reconoce {@link FechaLimpia}: con o sin
     * hora, hora cortada, día o mes sin cero, aaaa-mm-dd, aaaammdd, mes en letras. Devuelve {@code null} si el
     * texto viene vacío, en ceros o no es una fecha válida. La hora no se usa para contar los días.
     */
    public static Date parsearFecha(String texto) {
        return FechaLimpia.dia(texto);
    }

    private static int periodicidadValida(int periodicidadMeses) {
        return periodicidadMeses > 0 ? periodicidadMeses : 1;
    }

    /**
     * Consumo normalizado como SIEC (PK_DESVIACION.DETERMINA_CONSUMO_NORMALIZADO, respuesta de EBSA del 15-dic, 2.5):
     * ROUND(consumo * 30 * periodicidad / dias). 100 kWh en 35 dias de una ruta mensual dan 86.
     * Ciclo 0 mes 10: con esta formula la decision lectura/promedio coincide con SIEC en 94.375 de 94.375 cuentas;
     * con la anterior (consumo * dias / (30 * periodicidad)) fallaba en 7.
     */
    public static double normalizar(double consumo, int dias, int periodicidadMeses) {
        return dias > 0 ? Math.round(consumo * DIAS_BASE * periodicidadValida(periodicidadMeses) / dias) : consumo;
    }

    /**
     * Cuenta nueva (LQDA_CSMO = N: menos de 12 consumos). SIEC no marca desviacion si el consumo es menor que
     * TPMNMCNS (TOPE_MINIMO_USUARIOS_NUEVOS, 2.000 en la lista de EBSA); si es igual o mayor asigna la 18 y cobra
     * promedio (respuesta de EBSA del 15-dic, 8.3). Se compara el consumo normalizado, como el resto de la critica.
     */
    public static final int TOPE_CUENTA_NUEVA = 2000;

    public static boolean cuentaNuevaCobraPromedio(String lqdaCsmo, double consumoNormalizado) {
        return "N".equals(lqdaCsmo == null ? "" : lqdaCsmo.trim().toUpperCase(Locale.ROOT))
                && consumoNormalizado >= TOPE_CUENTA_NUEVA;
    }

    public static Resultado evaluar(double consumoMedido, int dias, int periodicidadMeses, Bandas b) {
        double c = normalizar(consumoMedido, dias, periodicidadMeses);
        return new Resultado(decidir(c, b), c, dias);
    }

    /** Ruta mensual. */
    public static Resultado evaluar(double consumoMedido, int dias, Bandas b) {
        return evaluar(consumoMedido, dias, 1, b);
    }

    /**
     * Estacionaria (LQDA_CSMO = E), en normalizacion o con cambio de clase o de nivel (respuesta de EBSA del 15-dic,
     * 1.1 y 1.6): por encima de la banda RES la lectura solo vale si PRMDIO × 3 alcanza el consumo normalizado; si no,
     * observacion 18 y PRMDIO. SIEC no usa el factor 5. Con PRMDIO en 0 conserva la lectura.
     * Ciclo 0 mes 10: con la regla en este punto la decision coincide con SIEC en las 385 cuentas de este tipo que
     * SIEC no corrigio despues, y manda a 18 a 17 de las 19 que SIEC corrigio despues (giros de 999.993, 98.000 kWh).
     */
    static boolean pruebaPrmdioTres(Bandas b) {
        return "E".equals(b.lqdaCsmo) || b.cambioClase || b.cambioNivel || b.normalizacion;
    }

    static Decision decidir(double c, Bandas b) {
        if ("N".equals(b.lqdaCsmo) && c >= TOPE_CUENTA_NUEVA) {
            return Decision.PROMEDIO;
        }
        if ("N".equals(b.lqdaCsmo)) {
            return Decision.REAL_ESTACIONARIA_O_NUEVA;
        }
        if (c >= b.liRes && c <= b.lsRes) {
            return Decision.REAL_BANDA_RESOLUCION;
        }
        if (c < b.liRes) {
            return Decision.REAL_BAJO_BANDA;
        }
        if (pruebaPrmdioTres(b)) {
            return b.prmdio <= 0 || b.prmdio * 3 >= c ? Decision.REAL_CAMBIOS : Decision.PROMEDIO;
        }
        if (b.lsSubs <= 0 || c <= b.lsSubs) {
            return Decision.REAL_SUBSISTENCIA;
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
