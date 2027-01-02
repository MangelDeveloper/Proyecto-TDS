package es.um.proyecto.tds.controlador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import es.um.proyecto.tds.modelo.CuentaCompartida;
import es.um.proyecto.tds.modelo.Participante;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.util.converter.IntegerStringConverter;

public class CCompartidaViewController {

    @FXML private TableView<CuentaCompartida> tblCuentas;
    @FXML private TableColumn<CuentaCompartida, String> colNombreCuenta;
    @FXML private TableColumn<CuentaCompartida, String> colDistribucion;
    @FXML private TableColumn<CuentaCompartida, Integer> colNumeroPersonas;

    @FXML private TableView<Participante> tblParticipantes;
    @FXML private TableColumn<Participante, String> colNombreParticipante;
    @FXML private TableColumn<Participante, Integer> colPorcentaje;

    @FXML private TextField txtNombreCuenta;
    @FXML private RadioButton rbEquitativo;
    @FXML private RadioButton rbPersonalizado;

    @FXML private TextField txtNombrePersona;
    @FXML private TableView<Participante> tblPersonasNuevas;
    @FXML private TableColumn<Participante, String> colNuevaPersona;
    @FXML private TableColumn<Participante, Integer> colNuevoPorcentaje;

    @FXML private Label lblMensaje;

    private final ControladorRegistro controlador = ControladorRegistro.INSTANCE;

    private final ObservableList<CuentaCompartida> cuentas = FXCollections.observableArrayList();
    private final ObservableList<Participante> participantes = FXCollections.observableArrayList();
    private final ObservableList<Participante> personasNuevas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        configurarTablaCuentas();
        configurarTablaParticipantes();
        configurarTablaPersonasNuevas();

        tblCuentas.setItems(cuentas);
        tblParticipantes.setItems(participantes);
        tblPersonasNuevas.setItems(personasNuevas);

        tblCuentas.setPlaceholder(new Label("No hay cuentas compartidas."));
        tblParticipantes.setPlaceholder(new Label("Selecciona una cuenta compartida."));
        tblPersonasNuevas.setPlaceholder(new Label("Añade personas a la nueva cuenta."));

        //Seleccionar una cuenta permite consultar sus participantes.
        tblCuentas.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionada) -> cargarParticipantes(seleccionada));

        //Al cambiar el tipo de distribución, actualizar los porcentajes.
        rbEquitativo.selectedProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado) {
                        colNuevoPorcentaje.setEditable(false);
                        repartirEquitativamente();
                    }
                });

        rbPersonalizado.selectedProperty().addListener(
                (observable, anterior, seleccionado) -> {
                    if (seleccionado) {
                        colNuevoPorcentaje.setEditable(true);
                        tblPersonasNuevas.refresh();
                    }
                });

        rbEquitativo.setSelected(true);
        refrescarCuentas();
    }

    private void configurarTablaCuentas() {

        colNombreCuenta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        colNumeroPersonas.setCellValueFactory(c -> {
            String nombreCuenta = c.getValue().getNombre();

            int numero = participantes.stream()
                    .filter(p -> nombreCuenta.equals(p.getCuentaCompartida()))
                    .map(Participante::getNombre)
                    .collect(Collectors.toSet())
                    .size();

            return new SimpleIntegerProperty(numero).asObject();
        });

        colDistribucion.setCellValueFactory(c -> {
            String nombreCuenta = c.getValue().getNombre();

            List<Participante> personasCuenta = participantes.stream()
                    .filter(p -> nombreCuenta.equals(p.getCuentaCompartida()))
                    .toList();

            return new SimpleStringProperty(esRepartoEquitativo(personasCuenta) ? "Equitativa" : "Personalizada");
        });
    }

    private void configurarTablaParticipantes() {
        colNombreParticipante.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colPorcentaje.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPorcentaje()).asObject());
    }

    private void configurarTablaPersonasNuevas() {

        colNuevaPersona.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        colNuevoPorcentaje.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPorcentaje()).asObject());

        //Esta tabla es editable porque todavía no se ha creado la cuenta.
        tblPersonasNuevas.setEditable(true);
        colNuevoPorcentaje.setEditable(true);

        colNuevoPorcentaje.setCellFactory(TextFieldTableCell.forTableColumn(new IntegerStringConverter()));

        colNuevoPorcentaje.setOnEditCommit(event -> {

            Participante participante = event.getRowValue();
            Integer porcentaje = event.getNewValue();

            if (porcentaje == null || porcentaje < 0 || porcentaje > 100) {
                mostrarError("El porcentaje debe estar comprendido entre 0 y 100.");
                tblPersonasNuevas.refresh();
                return;
            }

            participante.setPorcentaje(porcentaje);
            tblPersonasNuevas.refresh();
        });
    }

    
    @FXML
    private void onAnadirPersona() {

        String nombre = txtNombrePersona.getText() == null ? "" : txtNombrePersona.getText().trim();

        if (nombre.isEmpty()) {
            mostrarError("Introduce el nombre de la persona.");
            return;
        }

        boolean duplicada = personasNuevas.stream()
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));

        if (duplicada) {
            mostrarError("Esa persona ya está añadida a la cuenta.");
            return;
        }

        Participante participante = new Participante();
        participante.setNombre(nombre);
        participante.setPorcentaje(0);

        personasNuevas.add(participante);

        if (rbEquitativo.isSelected()) repartirEquitativamente();
        
        txtNombrePersona.clear();
        tblPersonasNuevas.refresh();
    }

    @FXML
    private void onQuitarPersona() {

        Participante seleccionado = tblPersonasNuevas.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona una persona de la lista.");
            return;
        }

        personasNuevas.remove(seleccionado);

        if (rbEquitativo.isSelected()) repartirEquitativamente();
        tblPersonasNuevas.refresh();
    }

    @FXML
    private void onCrearCuenta() {

        String nombreCuenta = txtNombreCuenta.getText() == null ? "" : txtNombreCuenta.getText().trim();

        if (nombreCuenta.isEmpty()) {
            mostrarError("Introduce el nombre de la cuenta.");
            return;
        }

        if (personasNuevas.size() < 2) {
            mostrarError("Una cuenta compartida debe tener al menos dos personas.");
            return;
        }

        //Comprobar que no exista ya una cuenta con ese nombre.
        boolean existe = cuentas.stream()
                .anyMatch(c -> c.getNombre().equalsIgnoreCase(nombreCuenta));

        if (existe) {
            mostrarError("Ya existe una cuenta compartida con ese nombre.");
            return;
        }

        //Calcular el reparto equitativo si corresponde.
        if (rbEquitativo.isSelected()) repartirEquitativamente();
        

        //Validar porcentajes.
        int sumaPorcentajes = personasNuevas.stream()
                .mapToInt(Participante::getPorcentaje)
                .sum();

        if (sumaPorcentajes != 100) {
            mostrarError("La suma de los porcentajes debe ser exactamente 100 %. Actualmente es "
                    + sumaPorcentajes + " %.");
            return;
        }

        boolean hayPorcentajesInvalidos = personasNuevas.stream()
                .anyMatch(p -> p.getPorcentaje() <= 0 || p.getPorcentaje() > 100);

        if (hayPorcentajesInvalidos) {
            mostrarError("Cada persona debe tener un porcentaje mayor que 0.");
            return;
        }

        try {

            CuentaCompartida cuenta = new CuentaCompartida();
            cuenta.setNombre(nombreCuenta);

            //Crear copias para no modificar los datos temporales de la vista.
            List<Participante> participantesCuenta = new ArrayList<>();

            for (Participante persona : personasNuevas) {

                Participante participante = new Participante();

                participante.setCuentaCompartida(nombreCuenta);
                participante.setNombre(persona.getNombre());
                participante.setPorcentaje(persona.getPorcentaje());

                participantesCuenta.add(participante);
            }

            //La vista delega la creación en el controlador de la aplicación.
            controlador.crearCuentaCompartida(cuenta, participantesCuenta);

            mostrarMensaje("Cuenta compartida creada correctamente.", false);

            limpiarFormulario();
            refrescarCuentas();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    
    private void refrescarCuentas() {

        try {

            List<CuentaCompartida> listaCuentas = controlador.getAllCuentasCompartidas();
            List<Participante> listaParticipantes = controlador.getAllParticipantes();

            cuentas.setAll(listaCuentas);
            participantes.setAll(listaParticipantes);

            tblCuentas.refresh();

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarParticipantes(CuentaCompartida cuenta) {

        participantes.clear();

        if (cuenta == null) return;
        

        try {

            List<Participante> lista = controlador.getAllParticipantes();

            participantes.setAll(
                    lista.stream()
                            .filter(p -> cuenta.getNombre().equals(p.getCuentaCompartida()))
                            .toList()
            );

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    
    private void repartirEquitativamente() {
        int numeroPersonas = personasNuevas.size();

        if (numeroPersonas == 0) return;
        
        int porcentajeBase = 100 / numeroPersonas;
        int resto = 100 % numeroPersonas;

        for (int i = 0; i < numeroPersonas; i++) {

            int porcentaje = porcentajeBase;

            //Repartir los puntos sobrantes entre las primeras personas.
            if (i < resto) porcentaje++;
            
            personasNuevas.get(i).setPorcentaje(porcentaje);
        }

        tblPersonasNuevas.refresh();
    }

    private boolean esRepartoEquitativo(List<Participante> lista) {

        if (lista.isEmpty()) return false;
        

        int numeroPersonas = lista.size();
        int porcentajeBase = 100 / numeroPersonas;
        int resto = 100 % numeroPersonas;

        List<Integer> porcentajesEsperados = new ArrayList<>();

        for (int i = 0; i < numeroPersonas; i++) {
            porcentajesEsperados.add(porcentajeBase + (i < resto ? 1 : 0));
        }

        List<Integer> porcentajesReales = lista.stream()
                .map(Participante::getPorcentaje)
                .sorted()
                .toList();

        porcentajesEsperados.sort(Comparator.naturalOrder());

        return porcentajesEsperados.equals(porcentajesReales);
    }

    private void limpiarFormulario() {

        txtNombreCuenta.clear();
        txtNombrePersona.clear();

        personasNuevas.clear();

        rbEquitativo.setSelected(true);
        colNuevoPorcentaje.setEditable(true);

        tblPersonasNuevas.refresh();
    }

    private void mostrarMensaje(String texto, boolean esError) {

        if (lblMensaje != null) {
            lblMensaje.setText(texto);
            lblMensaje.setStyle(esError
                    ? "-fx-text-fill: #c0392b;"
                    : "-fx-text-fill: #27ae60;");
        }
    }

    private void mostrarError(String mensaje) {

        String texto = (mensaje == null || mensaje.isBlank())
                ? "Ha ocurrido un error."
                : mensaje;

        mostrarMensaje(texto, true);

        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
}