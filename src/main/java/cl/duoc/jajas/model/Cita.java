package cl.duoc.jajas.model;

/**
 * Elemento principal (C1): datos comunes de todas las citas.
 * <p>
 * El identificador (id) vale 0 mientras la cita no ha sido almacenada.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica qué corregir (C7).
 */
public abstract class Cita {

    /** Estados en orden (C6). Toda cita se registra en el primero. */
    public static final String[] ESTADOS = {"Agendada", "En atención", "Finalizada", "Pagada"};

    private int id;
    private String codigo;
    private Cliente cliente;
    private String estilista;
    private String fecha;
    private int duracion;
    private String estado;

    protected Cita(String codigo, Cliente cliente, String estilista, String fecha, int duracion) {
        setCodigo(codigo);
        setCliente(cliente);
        setEstilista(estilista);
        setFecha(fecha);
        setDuracion(duracion);
        this.estado = ESTADOS[0];
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    /** Formato CT-NNNN (C5). Una vez registrada la cita, el código no se debe modificar. */
    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("CT-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato CT-NNNN (por ejemplo, CT-0001).");
        }
        this.codigo = codigo.trim();
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debes seleccionar o registrar un cliente.");
        }
        this.cliente = cliente;
    }

    public String getEstilista() {
        return estilista;
    }

    public void setEstilista(String estilista) {
        if (estilista == null || estilista.isBlank()) {
            throw new IllegalArgumentException("El nombre del estilista no puede estar vacío.");
        }
        this.estilista = estilista.trim();
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        if (fecha == null || !fecha.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new IllegalArgumentException("La fecha debe tener el formato AAAA-MM-DD (por ejemplo, 2026-12-15).");
        }
        this.fecha = fecha.trim();
    }

    public int getDuracion() {
        return duracion;
    }

    public void setDuracion(int duracion) {
        if (duracion < 15 || duracion > 240) {
            throw new IllegalArgumentException("La duración debe estar entre 15 y 240 minutos.");
        }
        this.duracion = duracion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!estaEn(ESTADOS, estado)) {
            throw new IllegalArgumentException("El estado debe ser: Agendada, En atención, Finalizada o Pagada.");
        }
        this.estado = estado;
    }

    /** Indica si el valor está en la lista cerrada (la usan las subclases para validar sus opciones). */
    protected static boolean estaEn(String[] lista, String valor) {
        for (String opcion : lista) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    /** @return tipo de la cita: "Corte", "Coloración" o "Tratamiento". */
    public abstract String getTipo();

    /** @return precio del servicio, en pesos (C2: cada tipo tiene su propia regla). */
    public abstract double calcularPrecio();
}
