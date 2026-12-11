package cl.duoc.jajas.controller;

import cl.duoc.jajas.dao.PersistenciaException;
import cl.duoc.jajas.model.Cita;
import cl.duoc.jajas.model.Cliente;
import cl.duoc.jajas.model.Coloracion;
import cl.duoc.jajas.model.Corte;
import cl.duoc.jajas.model.Tratamiento;
import cl.duoc.jajas.repository.CitaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador del formulario (vista secundaria): registra una cita nueva o edita una existente.
 */
public class FormularioController {

    private CitaRepository repository;
    private PrincipalController principal;

    /** Cita que se está editando; null cuando el formulario registra una nueva. */
    private Cita enEdicion;

    // Datos comunes
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private TextField txtEstilista;
    @FXML private TextField txtFecha;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<String> cbEstado;

    // Cliente nuevo (RF1: registrarlo en ese momento)
    @FXML private TextField txtNuevoNombre;
    @FXML private TextField txtNuevoTelefono;
    @FXML private TextField txtNuevoCorreo;

    // Datos propios: Corte
    @FXML private ComboBox<String> cbEstilo;
    @FXML private TextField txtLargo;
    // Datos propios: Coloración
    @FXML private ComboBox<String> cbTecnica;
    @FXML private TextField txtMl;
    // Datos propios: Tratamiento
    @FXML private ComboBox<String> cbProducto;
    @FXML private TextField txtSesiones;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Corte.TIPO, Coloracion.TIPO, Tratamiento.TIPO));
        cbEstilo.setItems(FXCollections.observableArrayList(Corte.ESTILOS));
        cbTecnica.setItems(FXCollections.observableArrayList(Coloracion.TECNICAS));
        cbProducto.setItems(FXCollections.observableArrayList(Tratamiento.PRODUCTOS));
        cbEstado.setItems(FXCollections.observableArrayList(Cita.ESTADOS));

        // RF6: al elegir el tipo, solo se habilitan los datos propios de ese tipo
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();

        // Toda cita nueva se registra en el primer estado
        cbEstado.setValue(Cita.ESTADOS[0]);
        cbEstado.setDisable(true);
    }

    /** La llama la vista principal justo después de cargar el formulario. */
    public void iniciar(CitaRepository repository, PrincipalController principal, Cita cita) {
        this.repository = repository;
        this.principal = principal;
        this.enEdicion = cita;

        try {
            cbCliente.setItems(FXCollections.observableArrayList(repository.listarClientes()));
        } catch (PersistenciaException e) {
            mostrarError("No fue posible leer los clientes: " + e.getMessage());
        }

        if (cita != null) {
            cargarDatos(cita);
        }
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onGuardar() {
        // 1) Crear la cita con los datos del formulario; si algo es inválido, el modelo lanza
        //    IllegalArgumentException con un mensaje que indica qué corregir (C7).
        Cita cita;
        try {
            cita = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            // 2) Si el cliente es nuevo (id 0 = aún no almacenado), se registra primero (RF1)
            Cliente cliente = cita.getCliente();
            if (cliente.getId() == 0) {
                repository.registrarCliente(cliente);
                // Queda seleccionado: si el guardado de la cita falla, no se vuelve a registrar
                cbCliente.getItems().add(cliente);
                cbCliente.setValue(cliente);
                txtNuevoNombre.clear();
                txtNuevoTelefono.clear();
                txtNuevoCorreo.clear();
            }

            // 3) Registrar o actualizar la cita
            if (enEdicion == null) {
                repository.registrarCita(cita);
                principal.cargarTabla();
                principal.mostrarExito("Cita " + cita.getCodigo() + " registrada correctamente.");
            } else {
                cita.setId(enEdicion.getId());
                repository.actualizarCita(cita);
                principal.cargarTabla();
                principal.mostrarExito("Cita " + cita.getCodigo() + " actualizada correctamente.");
            }
            cerrar();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------------------------------------------------------------- apoyo

    /** Habilita solo los datos propios del tipo elegido (RF6). */
    private void actualizarCamposPorTipo() {
        boolean esCorte = Corte.TIPO.equals(cbTipo.getValue());
        boolean esColoracion = Coloracion.TIPO.equals(cbTipo.getValue());
        boolean esTratamiento = Tratamiento.TIPO.equals(cbTipo.getValue());
        cbEstilo.setDisable(!esCorte);
        txtLargo.setDisable(!esCorte);
        cbTecnica.setDisable(!esColoracion);
        txtMl.setDisable(!esColoracion);
        cbProducto.setDisable(!esTratamiento);
        txtSesiones.setDisable(!esTratamiento);
    }

    /** Carga en el formulario los datos de la cita que se va a editar (RF4). */
    private void cargarDatos(Cita cita) {
        // El tipo y el código no se pueden modificar una vez registrada la cita
        cbTipo.setValue(cita.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(cita.getCodigo());
        txtCodigo.setDisable(true);

        // El cliente de la lista es otro objeto que el de la cita: se busca por id
        for (Cliente cliente : cbCliente.getItems()) {
            if (cliente.getId() == cita.getCliente().getId()) {
                cbCliente.setValue(cliente);
            }
        }

        txtEstilista.setText(cita.getEstilista());
        txtFecha.setText(cita.getFecha());
        txtDuracion.setText(String.valueOf(cita.getDuracion()));
        cbEstado.setValue(cita.getEstado());
        cbEstado.setDisable(false);

        if (cita instanceof Corte corte) {
            cbEstilo.setValue(corte.getEstilo());
            txtLargo.setText(String.valueOf(corte.getLargoCm()));
        } else if (cita instanceof Coloracion coloracion) {
            cbTecnica.setValue(coloracion.getTecnica());
            txtMl.setText(String.valueOf(coloracion.getMlTinte()));
        } else if (cita instanceof Tratamiento tratamiento) {
            cbProducto.setValue(tratamiento.getProducto());
            txtSesiones.setText(String.valueOf(tratamiento.getSesiones()));
        }
    }

    /** Construye el Corte, Coloracion o Tratamiento que corresponde con los datos del formulario. */
    private Cita crearDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }

        String codigo = txtCodigo.getText();
        Cliente cliente = leerCliente();
        String estilista = txtEstilista.getText();
        String fecha = txtFecha.getText();
        int duracion = leerEntero(txtDuracion.getText(), "Duración: debe ser un número entero.");

        Cita cita;
        if (Corte.TIPO.equals(tipo)) {
            int largo = leerEntero(txtLargo.getText(), "Largo: debe ser un número entero.");
            cita = new Corte(codigo, cliente, estilista, fecha, duracion, cbEstilo.getValue(), largo);
        } else if (Coloracion.TIPO.equals(tipo)) {
            int ml = leerEntero(txtMl.getText(), "Tinte: debe ser un número entero de mililitros.");
            cita = new Coloracion(codigo, cliente, estilista, fecha, duracion, cbTecnica.getValue(), ml);
        } else {
            int sesiones = leerEntero(txtSesiones.getText(), "Sesiones: debe ser un número entero.");
            cita = new Tratamiento(codigo, cliente, estilista, fecha, duracion, cbProducto.getValue(), sesiones);
        }

        // Al editar, el estado se toma del formulario; una cita nueva queda en el primer estado
        if (enEdicion != null) {
            cita.setEstado(cbEstado.getValue());
        }
        return cita;
    }

    /**
     * Devuelve el cliente elegido en la lista o, si se completaron los datos del cliente nuevo,
     * un Cliente nuevo (con id 0). Devuelve null si no se indicó ninguno.
     */
    private Cliente leerCliente() {
        boolean hayDatosNuevos = !txtNuevoNombre.getText().isBlank()
                || !txtNuevoTelefono.getText().isBlank()
                || !txtNuevoCorreo.getText().isBlank();

        if (cbCliente.getValue() != null && hayDatosNuevos) {
            throw new IllegalArgumentException("Elige un cliente de la lista o registra uno nuevo, no ambos.");
        }
        if (hayDatosNuevos) {
            return new Cliente(txtNuevoNombre.getText(), txtNuevoTelefono.getText(), txtNuevoCorreo.getText());
        }
        return cbCliente.getValue();
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void cerrar() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}
