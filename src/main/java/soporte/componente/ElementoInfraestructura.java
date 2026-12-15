package soporte.componente;

import java.util.List;

/**
 * COMPONENTE (interfaz común).
 *
 * Declara las operaciones que el cliente ejecuta por igual sobre un equipo
 * individual (hoja) o sobre un grupo de equipos (compuesto).
 */
public interface ElementoInfraestructura {

    String nombre();

    /** Número de equipos físicos que contiene (una hoja cuenta 1). */
    int contarEquipos();

    /** Costo mensual de mantenimiento en pesos. */
    double costoMantenimiento();

    /** Identificadores de los equipos que reportan falla. */
    List<String> equiposConFalla();

    /** Imprime el elemento (y sus hijos, si los tiene) con la sangría indicada. */
    void mostrar(String sangria);
}
