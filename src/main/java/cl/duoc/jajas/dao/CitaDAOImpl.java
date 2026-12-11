package cl.duoc.jajas.dao;

import cl.duoc.jajas.conexion.ConexionBD;
import cl.duoc.jajas.model.Cita;
import cl.duoc.jajas.model.Cliente;
import cl.duoc.jajas.model.Coloracion;
import cl.duoc.jajas.model.Corte;
import cl.duoc.jajas.model.Tratamiento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación del DAO de citas con JDBC y sentencias parametrizadas (IE 3.3.1 y 3.4.1).
 * Es la única clase que conoce las tablas y el SQL de las citas.
 */
public class CitaDAOImpl implements CitaDAO {

    // Valores de la columna id_tipo (tabla tipo_cita)
    private static final int TIPO_CORTE = 1;
    private static final int TIPO_COLORACION = 2;
    private static final int TIPO_TRATAMIENTO = 3;

    @Override
    public List<Cita> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT c.id, c.codigo, c.id_tipo, c.id_estado, c.estilista, c.fecha, c.duracion_min,
                       c.estilo, c.largo_cm, c.tecnica, c.ml_tinte, c.producto, c.sesiones,
                       cl.id AS id_cliente, cl.nombre, cl.telefono, cl.correo
                FROM cita c
                INNER JOIN cliente cl ON c.id_cliente = cl.id
                ORDER BY c.id
                """;

        List<Cita> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("correo"));
                cliente.setId(rs.getInt("id_cliente"));

                String codigo = rs.getString("codigo");
                String estilista = rs.getString("estilista");
                String fecha = rs.getString("fecha");
                int duracion = rs.getInt("duracion_min");

                Cita cita;
                // Según id_tipo se crea la subclase que corresponde
                int idTipo = rs.getInt("id_tipo");
                if (idTipo == TIPO_CORTE) {
                    cita = new Corte(codigo, cliente, estilista, fecha, duracion,
                            rs.getString("estilo"), rs.getInt("largo_cm"));
                } else if (idTipo == TIPO_COLORACION) {
                    cita = new Coloracion(codigo, cliente, estilista, fecha, duracion,
                            rs.getString("tecnica"), rs.getInt("ml_tinte"));
                } else {
                    cita = new Tratamiento(codigo, cliente, estilista, fecha, duracion,
                            rs.getString("producto"), rs.getInt("sesiones"));
                }
                cita.setId(rs.getInt("id"));
                // id_estado 1..4 corresponde a la posición en Cita.ESTADOS
                cita.setEstado(Cita.ESTADOS[rs.getInt("id_estado") - 1]);
                lista.add(cita);
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de citas.", e);
        }
    }

    @Override
    public void insertar(Cita cita) throws PersistenciaException {
        String sql = """
                INSERT INTO cita (codigo, id_cliente, id_tipo, id_estado, estilista, fecha, duracion_min,
                                  estilo, largo_cm, tecnica, ml_tinte, producto, sesiones)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cita.getCodigo());
            ps.setInt(2, cita.getCliente().getId());
            ps.setInt(3, obtenerIdTipo(cita));
            ps.setInt(4, obtenerIdEstado(cita.getEstado()));
            ps.setString(5, cita.getEstilista());
            ps.setString(6, cita.getFecha());
            ps.setInt(7, cita.getDuracion());
            asignarDatosPropios(ps, cita, 8);

            ps.executeUpdate();

            // Recuperamos el id generado por la base de datos
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    cita.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el ID generado de la cita.");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No fue posible registrar la cita. Verifica que el código no esté repetido.", e);
        }
    }

    @Override
    public void actualizar(Cita cita) throws PersistenciaException {
        // El código y el tipo no se modifican una vez registrada la cita
        String sql = """
                UPDATE cita
                SET id_cliente = ?, id_estado = ?, estilista = ?, fecha = ?, duracion_min = ?,
                    estilo = ?, largo_cm = ?, tecnica = ?, ml_tinte = ?, producto = ?, sesiones = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cita.getCliente().getId());
            ps.setInt(2, obtenerIdEstado(cita.getEstado()));
            ps.setString(3, cita.getEstilista());
            ps.setString(4, cita.getFecha());
            ps.setInt(5, cita.getDuracion());
            asignarDatosPropios(ps, cita, 6);
            ps.setInt(12, cita.getId());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la cita que se quería actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la cita.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM cita WHERE id = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró la cita que se quería eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la cita.", e);
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** @return el valor de id_tipo que corresponde a la subclase de la cita. */
    private int obtenerIdTipo(Cita cita) {
        if (cita instanceof Corte) {
            return TIPO_CORTE;
        }
        if (cita instanceof Coloracion) {
            return TIPO_COLORACION;
        }
        return TIPO_TRATAMIENTO;
    }

    /** @return el valor de id_estado: la posición del estado en Cita.ESTADOS, empezando en 1. */
    private int obtenerIdEstado(String estado) {
        for (int i = 0; i < Cita.ESTADOS.length; i++) {
            if (Cita.ESTADOS[i].equals(estado)) {
                return i + 1;
            }
        }
        return 1;
    }

    /**
     * Asigna los 6 parámetros de los datos propios (estilo, largo_cm, tecnica, ml_tinte,
     * producto, sesiones) a partir de la posición indicada. Los que no son del tipo de la
     * cita se guardan como NULL.
     */
    private void asignarDatosPropios(PreparedStatement ps, Cita cita, int posicion) throws SQLException {
        if (cita instanceof Corte corte) {
            ps.setString(posicion, corte.getEstilo());
            ps.setInt(posicion + 1, corte.getLargoCm());
            ps.setNull(posicion + 2, Types.VARCHAR);
            ps.setNull(posicion + 3, Types.INTEGER);
            ps.setNull(posicion + 4, Types.VARCHAR);
            ps.setNull(posicion + 5, Types.INTEGER);
        } else if (cita instanceof Coloracion coloracion) {
            ps.setNull(posicion, Types.VARCHAR);
            ps.setNull(posicion + 1, Types.INTEGER);
            ps.setString(posicion + 2, coloracion.getTecnica());
            ps.setInt(posicion + 3, coloracion.getMlTinte());
            ps.setNull(posicion + 4, Types.VARCHAR);
            ps.setNull(posicion + 5, Types.INTEGER);
        } else if (cita instanceof Tratamiento tratamiento) {
            ps.setNull(posicion, Types.VARCHAR);
            ps.setNull(posicion + 1, Types.INTEGER);
            ps.setNull(posicion + 2, Types.VARCHAR);
            ps.setNull(posicion + 3, Types.INTEGER);
            ps.setString(posicion + 4, tratamiento.getProducto());
            ps.setInt(posicion + 5, tratamiento.getSesiones());
        }
    }
}
