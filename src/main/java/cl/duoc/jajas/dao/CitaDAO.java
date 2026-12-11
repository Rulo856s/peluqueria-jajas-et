package cl.duoc.jajas.dao;

import cl.duoc.jajas.model.Cita;

import java.util.List;

/**
 * Contrato de acceso a datos para las citas (IE 2.7.1).
 * Si una operación no puede completarse, lanza PersistenciaException con un mensaje claro.
 */
public interface CitaDAO {

    /** @return todas las citas, cada una como Corte, Coloracion o Tratamiento, con su cliente. */
    List<Cita> obtenerTodos() throws PersistenciaException;

    /** Guarda una cita nueva con sus datos propios. El id lo genera la base de datos. */
    void insertar(Cita cita) throws PersistenciaException;

    /** Modifica la cita que tiene el mismo id. El código no se modifica. */
    void actualizar(Cita cita) throws PersistenciaException;

    /** Elimina la cita con el id indicado. */
    void eliminar(int id) throws PersistenciaException;
}
