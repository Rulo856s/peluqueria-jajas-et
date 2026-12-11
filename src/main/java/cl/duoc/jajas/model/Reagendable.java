package cl.duoc.jajas.model;

/**
 * Comportamiento común (C3): las citas que se pueden reagendar cambiando su fecha.
 * Lo implementan Corte y Coloracion; Tratamiento no, porque se desarrolla por sesiones.
 */
public interface Reagendable {

    /** Cambia la fecha de la cita (formato AAAA-MM-DD). */
    void reagendar(String nuevaFecha);
}
