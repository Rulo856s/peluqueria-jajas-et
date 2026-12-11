package cl.duoc.jajas.model;

/**
 * Tratamiento capilar. No implementa Reagendable: se desarrolla por sesiones.
 * Precio: $15.000 por cada sesión.
 */
public class Tratamiento extends Cita {

    public static final String TIPO = "Tratamiento";
    public static final String[] PRODUCTOS = {"Keratina", "Hidratación", "Botox capilar"};
    private static final double PRECIO_POR_SESION = 15000;

    private String producto;
    private int sesiones;

    public Tratamiento(String codigo, Cliente cliente, String estilista, String fecha, int duracion,
                       String producto, int sesiones) {
        super(codigo, cliente, estilista, fecha, duracion);
        setProducto(producto);
        setSesiones(sesiones);
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        if (!estaEn(PRODUCTOS, producto)) {
            throw new IllegalArgumentException("El producto debe ser: Keratina, Hidratación o Botox capilar.");
        }
        this.producto = producto;
    }

    public int getSesiones() {
        return sesiones;
    }

    public void setSesiones(int sesiones) {
        if (sesiones < 1 || sesiones > 6) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 6.");
        }
        this.sesiones = sesiones;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        return PRECIO_POR_SESION * sesiones;
    }
}
