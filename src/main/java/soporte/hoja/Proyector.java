package soporte.hoja;

/** HOJA: proyector de un laboratorio. Mantenimiento: $60 al mes. */
public class Proyector extends EquipoBase {

    public Proyector(String id) {
        this(id, false);
    }

    public Proyector(String id, boolean conFalla) {
        super(id, conFalla);
    }

    @Override
    protected String tipo() {
        return "Proyector";
    }

    @Override
    public double costoMantenimiento() {
        return 60;
    }
}
