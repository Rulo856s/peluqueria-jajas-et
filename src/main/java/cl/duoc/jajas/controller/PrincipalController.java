package cl.duoc.jajas.controller;

import cl.duoc.jajas.App;
import cl.duoc.jajas.dao.CitaDAOImpl;
import cl.duoc.jajas.dao.ClienteDAOImpl;
import cl.duoc.jajas.dao.PersistenciaException;
import cl.duoc.jajas.model.Cita;
import cl.duoc.jajas.repository.CitaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controlador de la vista principal: tabla de citas, búsqueda y acciones.
 * Accede a los datos únicamente a través de CitaRepository.
 */
public class PrincipalController {

    private final CitaRepository repository = new CitaRepository(new CitaDAOImpl(), new ClienteDAOImpl());

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Cita> tabla;
    @FXML private TableColumn<Cita, String> colCodigo;
    @FXML private TableColumn<Cita, String> colTipo;
    @FXML private TableColumn<Cita, String> colCliente;
    @FXML private TableColumn<Cita, String> colEstado;
    @FXML private TableColumn<Cita, String> colPrecio;
    @FXML private Button btnConfirmar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    /** Cita que espera la confirmación del usuario para ser eliminada (null si no hay ninguna). */
    private Cita porEliminar;

    /** Todas las citas leídas desde la base de datos (la tabla muestra las que pasan el filtro). */
    private List<Cita> todas = new ArrayList<>();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecio.setCellValueFactory(c ->
                new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));
        tabla.setPlaceholder(new Label("No hay citas para mostrar."));

        // Búsqueda en tiempo real (RF3): cada cambio en el texto vuelve a filtrar la tabla
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Cita seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una cita de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    /** Primer paso (RF5): pide la confirmación. La eliminación ocurre al presionar "Confirmar". */
    @FXML
    private void onEliminar() {
        Cita seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una cita de la tabla para eliminar.");
            return;
        }
        porEliminar = seleccionada;
        btnConfirmar.setDisable(false);
        btnCancelar.setDisable(false);
        mostrarAviso("¿Eliminar la cita " + seleccionada.getCodigo()
                + "? Presiona \"Confirmar eliminación\" o \"Cancelar\".");
    }

    /** Segundo paso (RF5): el usuario confirmó, se elimina la cita. */
    @FXML
    private void onConfirmarEliminar() {
        if (porEliminar == null) {
            return;
        }
        try {
            repository.eliminarCita(porEliminar.getId());
            cargarTabla();
            mostrarExito("Cita " + porEliminar.getCodigo() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
        terminarConfirmacion();
    }

    @FXML
    private void onCancelarEliminar() {
        terminarConfirmacion();
        mostrarAviso("Eliminación cancelada.");
    }

    private void terminarConfirmacion() {
        porEliminar = null;
        btnConfirmar.setDisable(true);
        btnCancelar.setDisable(true);
    }

    // ---------------------------------------------------------------- apoyo

    /** Vuelve a leer las citas desde la base de datos. También la llama el formulario al guardar. */
    public void cargarTabla() {
        try {
            todas = repository.listarCitas();
            aplicarFiltro();
        } catch (PersistenciaException e) {
            todas = new ArrayList<>();
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    /** Muestra en la tabla las citas que cumplen con el texto de búsqueda (RF3). */
    private void aplicarFiltro() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        List<Cita> filtradas = new ArrayList<>();
        for (Cita cita : todas) {
            if (texto.isEmpty() || coincide(cita, texto)) {
                filtradas.add(cita);
            }
        }
        tabla.setItems(FXCollections.observableArrayList(filtradas));
    }

    /** Indica si el texto aparece en el código de la cita o en algún dato de su cliente. */
    private boolean coincide(Cita cita, String texto) {
        return cita.getCodigo().toLowerCase().contains(texto)
                || cita.getCliente().getNombre().toLowerCase().contains(texto)
                || cita.getCliente().getTelefono().contains(texto)
                || cita.getCliente().getCorreo().toLowerCase().contains(texto);
    }

    /** Abre el formulario en una vista secundaria. Con cita == null registra una nueva; si no, edita esa. */
    private void abrirFormulario(Cita cita) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario.fxml"));
            Scene scene = new Scene(loader.load());
            FormularioController controlador = loader.getController();
            controlador.iniciar(repository, this, cita);

            Stage ventana = new Stage();
            ventana.setTitle(cita == null ? "Registrar cita" : "Editar cita " + cita.getCodigo());
            ventana.setScene(scene);
            ventana.show();
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario.");
        }
    }

    private String formatearPrecio(double precio) {
        return String.format(LOCALE_CL, "$%,.0f", precio);
    }

    public void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarAviso(String mensaje) {
        mostrarMensaje(mensaje, "#fff8e6", "#e8cf8a", "#6b4e00");
    }

    public void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
