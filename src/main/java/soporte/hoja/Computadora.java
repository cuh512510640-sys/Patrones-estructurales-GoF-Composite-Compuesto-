package soporte.hoja;

/** HOJA: computadora de un laboratorio. Mantenimiento: $120 al mes. */
public class Computadora extends EquipoBase {

    public Computadora(String id) {
        this(id, false);
    }

    public Computadora(String id, boolean conFalla) {
        super(id, conFalla);
    }

    @Override
    protected String tipo() {
        return "Computadora";
    }

    @Override
    public double costoMantenimiento() {
        return 120;
    }
}
