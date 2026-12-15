package soporte;

import soporte.cliente.ReporteInventario;
import soporte.componente.ElementoInfraestructura;
import soporte.compuesto.GrupoInfraestructura;
import soporte.hoja.Computadora;
import soporte.hoja.Impresora;
import soporte.hoja.Proyector;

/**
 * Punto de entrada. Arma el árbol de infraestructura del edificio de cómputo
 * y aplica la MISMA operación a una hoja, a un subárbol y al árbol completo.
 */
public class Principal {

    public static void main(String[] args) {
        System.out.println("=== Sistema de Gestión de Soporte Técnico - Patrón Composite ===");
        System.out.println("=== Inventario de infraestructura de los laboratorios ===\n");
        ReporteInventario reporte = new ReporteInventario();

        // ---------------- armado del árbol: Edificio → Laboratorios → Mesas → Equipos
        Computadora pc02 = new Computadora("PC-02", true);
        Computadora pc06 = new Computadora("PC-06", true);

        GrupoInfraestructura mesa1Lab1 = new GrupoInfraestructura("Mesa", "1 (LAB-1)")
                .agregar(new Computadora("PC-01"))
                .agregar(pc02);
        GrupoInfraestructura mesa2Lab1 = new GrupoInfraestructura("Mesa", "2 (LAB-1)")
                .agregar(new Computadora("PC-03"))
                .agregar(new Computadora("PC-04"));
        GrupoInfraestructura lab1 = new GrupoInfraestructura("Laboratorio", "LAB-1")
                .agregar(mesa1Lab1)
                .agregar(mesa2Lab1)
                .agregar(new Impresora("IMP-01"));

        GrupoInfraestructura mesa1Lab2 = new GrupoInfraestructura("Mesa", "1 (LAB-2)")
                .agregar(new Computadora("PC-05"))
                .agregar(pc06);
        GrupoInfraestructura lab2 = new GrupoInfraestructura("Laboratorio", "LAB-2")
                .agregar(mesa1Lab2)
                .agregar(new Proyector("PRY-01", true));

        GrupoInfraestructura edificio = new GrupoInfraestructura("Edificio", "C - Cómputo")
                .agregar(lab1)
                .agregar(lab2)
                .agregar(new Impresora("IMP-COORD"));   // hoja colgada directo del edificio

        System.out.println("[1] La misma operación sobre una HOJA (un solo equipo)");
        reporte.generar("Reporte de la computadora PC-02", pc02);

        System.out.println("[2] La misma operación sobre un COMPUESTO (un laboratorio)");
        reporte.generar("Reporte del LAB-1", lab1);

        System.out.println("[3] La misma operación sobre TODA la estructura (recursión en 3 niveles)");
        reporte.generar("Reporte del edificio completo", edificio);

        System.out.println("[4] Agregar y quitar hijos: se da de baja la PC-06 y llegan dos equipos nuevos");
        System.out.printf("    Antes:   %d equipos, $%,.2f/mes%n", edificio.contarEquipos(), edificio.costoMantenimiento());
        boolean quitada = mesa1Lab2.quitar(pc06);
        mesa1Lab2.agregar(new Computadora("PC-07"));
        lab2.agregar(new GrupoInfraestructura("Mesa", "2 (LAB-2)").agregar(new Computadora("PC-08")));
        System.out.println("    ¿Se quitó la PC-06? " + (quitada ? "sí" : "no"));
        System.out.printf("    Después: %d equipos, $%,.2f/mes  (los totales se recalculan solos)%n%n",
                edificio.contarEquipos(), edificio.costoMantenimiento());
        reporte.generar("Reporte del LAB-2 actualizado", lab2);

        System.out.println("[5] Diferencias que la interfaz uniforme oculta");
        GrupoInfraestructura mesaVacia = new GrupoInfraestructura("Mesa", "3 (LAB-2, vacía)");
        Computadora pcSuelta = new Computadora("PC-09");
        System.out.println("    a) Para el cliente ambos son \"ElementoInfraestructura\"; solo el resultado revela que uno es un grupo vacío:");
        System.out.printf("       %s → %d equipo(s)   |   %s → %d equipo(s)%n",
                mesaVacia.nombre(), mesaVacia.contarEquipos(), pcSuelta.nombre(), pcSuelta.contarEquipos());
        System.out.println("    b) Solo el compuesto acepta hijos. El cliente debe saber qué tiene para agregar:");
        for (ElementoInfraestructura elemento : new ElementoInfraestructura[]{mesaVacia, pcSuelta}) {
            if (elemento instanceof GrupoInfraestructura grupo) {
                grupo.agregar(new Computadora("PC-10"));
                System.out.println("       " + elemento.nombre() + ": se agregó PC-10");
            } else {
                System.out.println("       " + elemento.nombre() + ": es una hoja, no puede contener equipos");
            }
        }
        System.out.println("    c) Meter LAB-1 dentro de una de sus propias mesas formaría un ciclo infinito:");
        try {
            mesa1Lab1.agregar(lab1);
        } catch (IllegalArgumentException e) {
            System.out.println("       Rechazado: " + e.getMessage());
        }
    }
}
