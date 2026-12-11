package cl.duoc.jajas.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones (IE 3.2.2).
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // TODO(EA3): completa los datos de conexión de tu MySQL.
    private static final String URL = "jdbc:mysql://localhost:3306/peluqueria_jajas";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
