package com.gselectroCaqueta.accesoyseguridad;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fecha (solo el día) de cualquier texto que traiga una, venga del archivo que venga. Las mismas reglas que
 * App\Support\FechaLimpia de la web.
 *
 * Los archivos no traen las fechas igual: con o sin hora, con la hora cortada por un tope de ancho
 * ("15/04/2026 1:5", "17/04/2026 10:"), con el día o el mes sin cero, al revés (aaaa-mm-dd), pegada
 * (aaaammdd), con el mes en letras (17-ABR-26) o con centinelas en ceros. Se evalúa el comienzo del texto y se
 * devuelve solo la fecha, validada (día que existe, año 1900-2100). La hora no se usa.
 *
 * Formatos (ejemplos): 17/04/2026 · 17/04/2026 10: · 8/4/2026 1:5 · 17-04-2026 · 17.04.2026 · 17/04/26 ·
 * 2026-04-17 · 2026-04-17 13:50:00 · 2026/04/17 · 20260417 · 20260417 135000 · 17-ABR-2026 · 17 abril 2026 ·
 * APR 17 2026. El orden por defecto es día/mes; si así la fecha no existe y al revés sí (04/17/2026), se toma
 * como mes/día. Vacío, ceros o texto sin fecha: null.
 */
public final class FechaLimpia {

    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
    private static final Pattern ANIO_PRIMERO = Pattern.compile("^(\\d{4})([-/.])(\\d{1,2})\\2(\\d{1,2})(?!\\d)");
    private static final Pattern PEGADA = Pattern.compile("^(\\d{4})(\\d{2})(\\d{2})(?!\\d)");
    private static final Pattern DIA_PRIMERO = Pattern.compile("^(\\d{1,2})([-/.])(\\d{1,2})\\2(\\d{4}|\\d{2})(?!\\d)");
    private static final Pattern DIA_MES_LETRAS = Pattern.compile(
            "^(\\d{1,2})[-/. ]+(?:de\\s+)?(\\p{L}{3,})\\.?[-/. ]+(?:de\\s+|del\\s+)?(\\d{4}|\\d{2})(?!\\d)", FLAGS);
    private static final Pattern MES_LETRAS_DIA = Pattern.compile(
            "^(\\p{L}{3,})\\.?[-/ ]+(\\d{1,2}),?[-/ ]+(\\d{4})(?!\\d)", FLAGS);
    private static final String[] MESES = {"ENE", "FEB", "MAR", "ABR", "MAY", "JUN", "JUL", "AGO", "SEP", "OCT",
            "NOV", "DIC"};
    private static final String[] MESES_EN = {"JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT",
            "NOV", "DEC"};

    private FechaLimpia() {
    }

    /** {año, mes, día}, o null si el texto no trae una fecha válida. */
    public static int[] partes(String valor) {
        if (valor == null) {
            return null;
        }
        String t = limpiar(valor);
        if (t.isEmpty()) {
            return null;
        }
        try {
            Matcher m = ANIO_PRIMERO.matcher(t);
            if (m.find()) {
                return armar(entero(m.group(1)), entero(m.group(3)), entero(m.group(4)));
            }
            m = PEGADA.matcher(t);
            if (m.find()) {
                return armar(entero(m.group(1)), entero(m.group(2)), entero(m.group(3)));
            }
            m = DIA_PRIMERO.matcher(t);
            if (m.find()) {
                int a = anio(m.group(4));
                int[] dm = armar(a, entero(m.group(3)), entero(m.group(1)));
                return dm != null ? dm : armar(a, entero(m.group(1)), entero(m.group(3)));
            }
            m = DIA_MES_LETRAS.matcher(t);
            if (m.find()) {
                int mes = mes(m.group(2));
                return mes == 0 ? null : armar(anio(m.group(3)), mes, entero(m.group(1)));
            }
            m = MES_LETRAS_DIA.matcher(t);
            if (m.find()) {
                int mes = mes(m.group(1));
                return mes == 0 ? null : armar(entero(m.group(3)), mes, entero(m.group(2)));
            }
        } catch (RuntimeException e) {
            return null;
        }
        return null;
    }

    /** La fecha a las 00:00 (hora local), o null si el texto no trae una fecha válida. */
    public static Date dia(String valor) {
        int[] p = partes(valor);
        if (p == null) {
            return null;
        }
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(p[0], p[1] - 1, p[2], 0, 0, 0);
        return c.getTime();
    }

    /** dd/MM/yyyy, o "" si el texto no trae una fecha válida. */
    public static String diaPlano(String valor) {
        int[] p = partes(valor);
        return p == null ? "" : String.format(Locale.ROOT, "%02d/%02d/%04d", p[2], p[1], p[0]);
    }

    private static String limpiar(String valor) {
        String t = valor.replace(' ', ' ').replace('\t', ' ').replace('\r', ' ').replace('\n', ' ');
        int i = 0, f = t.length();
        while (i < f && esRelleno(t.charAt(i))) i++;
        while (f > i && esRelleno(t.charAt(f - 1))) f--;
        return t.substring(i, f);
    }

    private static boolean esRelleno(char c) {
        return c == ' ' || c == '\'' || c == '"';
    }

    private static int entero(String s) {
        return Integer.parseInt(s);
    }

    private static int anio(String a) {
        return a.length() == 2 ? 2000 + entero(a) : entero(a);
    }

    /** 1-12, o 0 si el nombre no es un mes (español o inglés, se miran las tres primeras letras). */
    private static int mes(String nombre) {
        String n = nombre.toUpperCase(Locale.ROOT);
        if (n.length() < 3) {
            return 0;
        }
        n = n.substring(0, 3);
        if (n.equals("SET")) {
            return 9;
        }
        for (int i = 0; i < 12; i++) {
            if (MESES[i].equals(n) || MESES_EN[i].equals(n)) {
                return i + 1;
            }
        }
        return 0;
    }

    private static int[] armar(int a, int mes, int d) {
        if (a < 1900 || a > 2100 || mes < 1 || mes > 12 || d < 1 || d > diasDelMes(a, mes)) {
            return null;
        }
        return new int[]{a, mes, d};
    }

    private static int diasDelMes(int a, int mes) {
        switch (mes) {
            case 2:
                return (a % 4 == 0 && a % 100 != 0) || a % 400 == 0 ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }
}
