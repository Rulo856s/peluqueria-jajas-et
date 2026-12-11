package cl.duoc.jajas.dao;

import cl.duoc.jajas.conexion.ConexionBD;
import cl.duoc.jajas.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del DAO de clientes con JDBC y sentencias parametrizadas.
 */
public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        String sql = "SELECT id, nombre, telefono, correo FROM cliente ORDER BY nombre";
        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo"));
                cliente.setId(rs.getInt("id"));
                lista.add(cliente);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de clientes.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (nombre, telefono, correo) VALUES (?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.executeUpdate();

            // Recuperamos el id generado por la base de datos
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cliente.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el ID generado del cliente.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el cliente.", e);
        }
    }
}
