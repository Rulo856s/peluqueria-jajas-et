package cl.duoc.jajas.model;

/**
 * Coloración.
 * Precio: base de $20.000 más $50 por cada mililitro de tinte.
 */
public class Coloracion extends Cita implements Reagendable {

    public static final String TIPO = "Coloración";
    public static final String[] TECNICAS = {"Global", "Mechas", "Balayage"};
    private static final double PRECIO_BASE = 20000;
    private static final double PRECIO_POR_ML = 50;

    private String tecnica;
    private int mlTinte;

    public Coloracion(String codigo, Cliente cliente, String estilista, String fecha, int duracion,
                      String tecnica, int mlTinte) {
        super(codigo, cliente, estilista, fecha, duracion);
        setTecnica(tecnica);
        setMlTinte(mlTinte);
    }

    public String getTecnica() {
        return tecnica;
    }

    public void setTecnica(String tecnica) {
        if (!estaEn(TECNICAS, tecnica)) {
            throw new IllegalArgumentException("La técnica debe ser: Global, Mechas o Balayage.");
        }
        this.tecnica = tecnica;
    }

    public int getMlTinte() {
        return mlTinte;
    }

    public void setMlTinte(int mlTinte) {
        if (mlTinte < 30 || mlTinte > 300) {
            throw new IllegalArgumentException("Los mililitros de tinte deben estar entre 30 y 300.");
        }
        this.mlTinte = mlTinte;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        return PRECIO_BASE + PRECIO_POR_ML * mlTinte;
    }

    @Override
    public void reagendar(String nuevaFecha) {
        setFecha(nuevaFecha);
    }
}
