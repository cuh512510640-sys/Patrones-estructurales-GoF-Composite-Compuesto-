package soporte.hoja;

import soporte.componente.ElementoInfraestructura;

import java.util.ArrayList;
import java.util.List;

/**
 * Código común de las HOJAS: un equipo individual, sin hijos.
 * Cada operación se resuelve directamente, sin recorrer nada.
 */
public abstract class EquipoBase implements ElementoInfraestructura {

    private final String id;
    private final boolean conFalla;

    protected EquipoBase(String id, boolean conFalla) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El equipo necesita un identificador");
        }
        this.id = id;
        this.conFalla = conFalla;
    }

    protected abstract String tipo();

    @Override
    public String nombre() {
        return tipo() + " " + id;
    }

    @Override
    public int contarEquipos() {
        return 1;                                   // una hoja es un solo equipo
    }

    @Override
    public List<String> equiposConFalla() {
        List<String> fallas = new ArrayList<>();
        if (conFalla) {
            fallas.add(id);
        }
        return fallas;
    }

    @Override
    public void mostrar(String sangria) {
        System.out.printf("%s- %s  ($%,.2f/mes)%s%n", sangria, nombre(), costoMantenimiento(),
                conFalla ? "  ⚠ FALLA" : "");
    }
}
