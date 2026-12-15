package soporte.hoja;

/** HOJA: impresora de un laboratorio. Mantenimiento: $80 al mes. */
public class Impresora extends EquipoBase {

    public Impresora(String id) {
        this(id, false);
    }

    public Impresora(String id, boolean conFalla) {
        super(id, conFalla);
    }

    @Override
    protected String tipo() {
        return "Impresora";
    }

    @Override
    public double costoMantenimiento() {
        return 80;
    }
}
