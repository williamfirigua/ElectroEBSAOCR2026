package com.gselectroCaqueta.accesoyseguridad;

import java.util.Locale;

/**
 * Tipos de operador (LECTOR.TXT campo 4 / operadores.indicador_operador en la web) y lo que cada uno puede hacer.
 *
 * <ul>
 * <li>L Lector: solo en el equipo licenciado a él y con sus rutas; cumple todas las reglas.</li>
 * <li>S Supervisor: entra en cualquier equipo licenciado, carga cualquier ruta, borra sin haber leído todo y
 * sincroniza lo que lee.</li>
 * <li>A Administrador: como el supervisor, pero nunca sincroniza (pruebas) y borra sin verificar envíos.</li>
 * <li>G Global: como el administrador y sin las demás restricciones. Solo lo asigna un usuario @global.com.</li>
 * </ul>
 */
public final class TipoOperador {

    public static final String LECTOR = "L";
    public static final String SUPERVISOR = "S";
    public static final String ADMINISTRADOR = "A";
    public static final String GLOBAL = "G";

    private TipoOperador() {
    }

    public static String normalizar(String tipo) {
        return tipo == null ? "" : tipo.trim().toUpperCase(Locale.US);
    }

    /** Supervisor, Administrador o Global: entran en cualquier equipo licenciado y ven todas las rutas. */
    public static boolean esPrivilegiado(String tipo) {
        String t = normalizar(tipo);
        return SUPERVISOR.equals(t) || ADMINISTRADOR.equals(t) || GLOBAL.equals(t);
    }

    /** Administrador o Global. */
    public static boolean esAdministrador(String tipo) {
        String t = normalizar(tipo);
        return ADMINISTRADOR.equals(t) || GLOBAL.equals(t);
    }

    /** Lo que lee no se envía al servidor (Administrador y Global). */
    public static boolean noSincroniza(String tipo) {
        return esAdministrador(tipo);
    }

    /** Puede borrar la ruta sin haberla leído toda (Supervisor, Administrador y Global). */
    public static boolean borraSinLeerTodo(String tipo) {
        return esPrivilegiado(tipo);
    }

    public static String nombre(String tipo) {
        switch (normalizar(tipo)) {
            case SUPERVISOR:
                return "Supervisor";
            case ADMINISTRADOR:
                return "Administrador";
            case GLOBAL:
                return "Global";
            default:
                return "Lector";
        }
    }
}
