package cl.duoc.jajas.dao;

import cl.duoc.jajas.model.Cliente;

import java.util.List;

/**
 * Contrato de acceso a datos para los clientes.
 */
public interface ClienteDAO {

    /** @return todos los clientes registrados. */
    List<Cliente> obtenerTodos() throws PersistenciaException;

    /** Guarda un cliente nuevo. El id lo genera la base de datos y se asigna al objeto. */
    void insertar(Cliente cliente) throws PersistenciaException;
}
