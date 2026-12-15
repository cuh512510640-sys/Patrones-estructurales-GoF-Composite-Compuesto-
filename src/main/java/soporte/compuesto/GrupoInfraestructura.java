package soporte.compuesto;

import soporte.componente.ElementoInfraestructura;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * COMPUESTO: un edificio, un laboratorio o una mesa.
 *
 * Administra una colección de componentes (hojas u otros grupos), permite
 * agregar y quitar hijos, y resuelve cada operación RECORRIENDO RECURSIVAMENTE
 * a sus hijos y combinando los resultados.
 */
public class GrupoInfraestructura implements ElementoInfraestructura {

    private final String tipo;
    private final String nombre;
    private final List<ElementoInfraestructura> hijos = new ArrayList<>();

    public GrupoInfraestructura(String tipo, String nombre) {
        this.tipo = tipo;
        this.nombre = nombre;
    }

    // ----------------------------------------------------- administración de hijos

    public GrupoInfraestructura agregar(ElementoInfraestructura elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se puede agregar un elemento nulo");
        }
        if (elemento == this || (elemento instanceof GrupoInfraestructura grupo && grupo.contiene(this))) {
            throw new IllegalArgumentException("No se puede agregar \"" + elemento.nombre()
                    + "\" dentro de \"" + nombre() + "\": se formaría un ciclo");
        }
        hijos.add(elemento);
        return this;                                // permite encadenar llamadas
    }

    public boolean quitar(ElementoInfraestructura elemento) {
        return hijos.remove(elemento);
    }

    public List<ElementoInfraestructura> obtenerHijos() {
        return Collections.unmodifiableList(hijos);
    }

    /** ¿El elemento está en este grupo o en alguno de sus subgrupos? (recursivo) */
    public boolean contiene(ElementoInfraestructura buscado) {
        for (ElementoInfraestructura hijo : hijos) {
            if (hijo == buscado
                    || (hijo instanceof GrupoInfraestructura grupo && grupo.contiene(buscado))) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------- operaciones del componente

    @Override
    public String nombre() {
        return tipo + " " + nombre;
    }

    @Override
    public int contarEquipos() {
        int total = 0;
        for (ElementoInfraestructura hijo : hijos) {
            total += hijo.contarEquipos();          // recursión: el hijo puede ser otro grupo
        }
        return total;
    }

    @Override
    public double costoMantenimiento() {
        double total = 0;
        for (ElementoInfraestructura hijo : hijos) {
            total += hijo.costoMantenimiento();
        }
        return total;
    }

    @Override
    public List<String> equiposConFalla() {
        List<String> fallas = new ArrayList<>();
        for (ElementoInfraestructura hijo : hijos) {
            fallas.addAll(hijo.equiposConFalla());
        }
        return fallas;
    }

    @Override
    public void mostrar(String sangria) {
        System.out.printf("%s+ %s  [%d equipo(s), $%,.2f/mes]%n", sangria, nombre(),
                contarEquipos(), costoMantenimiento());
        for (ElementoInfraestructura hijo : hijos) {
            hijo.mostrar(sangria + "    ");          // cada nivel se imprime más adentro
        }
    }
}
