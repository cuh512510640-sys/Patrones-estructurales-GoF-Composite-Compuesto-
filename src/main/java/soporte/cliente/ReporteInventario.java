package soporte.cliente;

import soporte.componente.ElementoInfraestructura;

import java.util.List;

/**
 * CLIENTE: genera el reporte de inventario de CUALQUIER elemento.
 * Solo conoce {@link ElementoInfraestructura}: no distingue si recibe
 * un equipo suelto o un edificio completo.
 */
public class ReporteInventario {

    public void generar(String titulo, ElementoInfraestructura elemento) {
        System.out.println("  ▶ " + titulo);
        elemento.mostrar("    ");
        List<String> fallas = elemento.equiposConFalla();
        System.out.printf("    Total: %d equipo(s) | Mantenimiento: $%,.2f/mes | Con falla: %s%n%n",
                elemento.contarEquipos(), elemento.costoMantenimiento(),
                fallas.isEmpty() ? "ninguno" : String.join(", ", fallas));
    }
}
