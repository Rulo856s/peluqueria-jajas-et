package cl.duoc.jajas.repository;

import cl.duoc.jajas.dao.CitaDAO;
import cl.duoc.jajas.dao.ClienteDAO;
import cl.duoc.jajas.dao.PersistenciaException;
import cl.duoc.jajas.model.Cita;
import cl.duoc.jajas.model.Cliente;

import java.util.List;

/**
 * Repository (IE 2.7.1): centraliza las operaciones sobre citas y clientes.
 * Trabaja solo con las interfaces DAO; el controlador solo habla con esta clase.
 */
public class CitaRepository {

    private final CitaDAO citaDao;
    private final ClienteDAO clienteDao;

    public CitaRepository(CitaDAO citaDao, ClienteDAO clienteDao) {
        this.citaDao = citaDao;
        this.clienteDao = clienteDao;
    }

    public List<Cita> listarCitas() throws PersistenciaException {
        return citaDao.obtenerTodos();
    }

    public List<Cliente> listarClientes() throws PersistenciaException {
        return clienteDao.obtenerTodos();
    }

    public void registrarCliente(Cliente cliente) throws PersistenciaException {
        clienteDao.insertar(cliente);
    }

    public void registrarCita(Cita cita) throws PersistenciaException {
        // TODO(EA1): aquí se validan las reglas de negocio de tu variante sorteada
        //            (por ejemplo, el límite de citas por cliente o la capacidad por tipo)
        //            antes de llamar al DAO. Rechazar con PersistenciaException y un mensaje claro.
        citaDao.insertar(cita);
    }

    public void actualizarCita(Cita cita) throws PersistenciaException {
        citaDao.actualizar(cita);
    }

    public void eliminarCita(int id) throws PersistenciaException {
        citaDao.eliminar(id);
    }
}
