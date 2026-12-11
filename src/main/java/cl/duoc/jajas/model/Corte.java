package cl.duoc.jajas.model;

/**
 * Corte de pelo.
 * Precio: base de $8.000; si el estilo es degradé, se suman $3.000.
 */
public class Corte extends Cita implements Reagendable {

    public static final String TIPO = "Corte";
    public static final String[] ESTILOS = {"Clásico", "Degradé", "Navaja"};
    private static final double PRECIO_BASE = 8000;
    private static final double RECARGO_DEGRADE = 3000;

    private String estilo;
    private int largoCm;

    public Corte(String codigo, Cliente cliente, String estilista, String fecha, int duracion,
                 String estilo, int largoCm) {
        super(codigo, cliente, estilista, fecha, duracion);
        setEstilo(estilo);
        setLargoCm(largoCm);
    }

    public String getEstilo() {
        return estilo;
    }

    public void setEstilo(String estilo) {
        if (!estaEn(ESTILOS, estilo)) {
            throw new IllegalArgumentException("El estilo debe ser: Clásico, Degradé o Navaja.");
        }
        this.estilo = estilo;
    }

    public int getLargoCm() {
        return largoCm;
    }

    public void setLargoCm(int largoCm) {
        if (largoCm < 1 || largoCm > 30) {
            throw new IllegalArgumentException("El largo a cortar debe estar entre 1 y 30 cm.");
        }
        this.largoCm = largoCm;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE;
        if (estilo.equals("Degradé")) {
            precio += RECARGO_DEGRADE;
        }
        return precio;
    }

    @Override
    public void reagendar(String nuevaFecha) {
        setFecha(nuevaFecha);
    }
}
