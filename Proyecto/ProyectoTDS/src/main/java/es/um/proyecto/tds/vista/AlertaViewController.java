package es.um.proyecto.tds.vista;



import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

import es.um.proyecto.tds.arranque.Configuracion;
import es.um.proyecto.tds.controlador.AppController;
import es.um.proyecto.tds.controlador.AppControllerImpl;
import es.um.proyecto.tds.controlador.ControlAlertaImpl;
import es.um.proyecto.tds.modelo.Alerta;
import es.um.proyecto.tds.modelo.Categoria;
import es.um.proyecto.tds.modelo.Periodicidad;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;


/**
 * Controlador JavaFX de la ventana principal
 */
public class AlertaViewController {
	
	@FXML private Label lblTituloAlerta;
	
	@FXML private Label lblLimiteGasto;
	@FXML private TextField txtLimiteGasto;
	@FXML private Label lblErrorLimiteGasto;
	
	@FXML private Label lblPeriodicidad;
	@FXML private RadioButton rbSemanal;
	@FXML private RadioButton rbMensual;
	
	@FXML private Label lblCategoria;
	@FXML private ComboBox<Categoria> cmbCategoria;
	
    @FXML private Button btnCrearAlerta;
    
    @FXML private TableView<Alerta> tblAlertas;
    @FXML private TableColumn<Alerta, Integer> colId;
    @FXML private TableColumn<Alerta, Double> colLimite;
    @FXML private TableColumn<Alerta, LocalDate> colFechaInicio;
    @FXML private TableColumn<Alerta, LocalDate> colFechaFin;
    @FXML private TableColumn<Alerta, String> colCategoria;
    @FXML private TableColumn<Alerta, Void> colAcciones;
    
    // ---- Modelo ----
    private final AppController controlador = Configuracion.getInstancia().getAppController();
    private final ObservableList<Categoria> categorias = FXCollections.observableArrayList();
    private final ObservableList<Alerta> alertas = FXCollections.observableArrayList();
    private boolean isEditando = false;
    private Alerta alertaEditando;
    
    @FXML
    private void initialize() {
    	try {
    		configurarTabla();
    		txtLimiteGasto.setTextFormatter(
        			new TextFormatter<String>(change -> {
        				
        				String texto = change.getControlNewText();
        				if (texto.isEmpty() || texto.matches("\\d{1,7}(\\.\\d{0,2})?"))
        	                return change;
        	            

        	            return null;
        			})
        	);
    		
			alertas.addAll(controlador.getAlertasAll());
			tblAlertas.setItems(alertas);
			
	    	rbSemanal.setSelected(true);
	    	
	    	cmbCategoria.setPromptText("No hay categorías.");
	    	cmbCategoria.setItems(categorias);
	    	recargar();
	    	cmbCategoria.getSelectionModel().selectLast();
		} catch (Exception e) {
			e.printStackTrace();
		}
    	
    }

    private void configurarTabla() {

        //La columna de ID
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));

        //La columna de límite
        colLimite.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getLimite()));

        colLimite.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double limite, boolean empty) {
                super.updateItem(limite, empty);
                setText(empty || limite == null
                    ? null
                    : String.format(Locale.ROOT, "%.2f €", limite));
            }
        });

        //La columna de periodicidad
        colFechaInicio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPeriodicidad().getInicioPeriodo()));
        colFechaFin.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPeriodicidad().getFinPeriodo()));
        
        colFechaInicio.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean empty) {
                super.updateItem(fecha, empty);

                setText(empty || fecha == null
                    ? null
                    : fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        });

        colFechaFin.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean empty) {
                super.updateItem(fecha, empty);

                setText(empty || fecha == null
                    ? null
                    : fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        });

        //La columna de categoría
        colCategoria.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getCategoria() != null
                    ? c.getValue().getCategoria().getNombre()
                    : "Todas"
            ));
        
     // Columna de acciones
        colAcciones.setCellFactory(col -> new TableCell<>() {

            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEditar.setOnAction(e -> {
                    int indice = getIndex();

                    if (indice >= 0 && indice < getTableView().getItems().size()) {
                        Alerta alerta = getTableView().getItems().get(indice);
                        onEditarAlerta(alerta);
                    }
                });

                btnEliminar.setOnAction(e -> {
                    int indice = getIndex();

                    if (indice >= 0 && indice < getTableView().getItems().size()) {
                        Alerta alerta = getTableView().getItems().get(indice);
                        onEliminarAlerta(alerta);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                setGraphic(empty ? null : new HBox(5, btnEditar, btnEliminar));
            }
        });
    }
    
    
    private void onEliminarAlerta(Alerta alerta) {

        if (alerta == null) return;
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar alerta");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText(
            "¿Seguro que quieres borrar la alerta seleccionada?"
        );

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) return;

        try {
            controlador.borrarAlertas(alerta.getId());

            if (alertaEditando != null &&
                alertaEditando.getId() == alerta.getId()) {
                limpiarCasillas();
                alertaEditando = null;
                btnCrearAlerta.setText("Crear alerta");
            }

            alertas.setAll(controlador.getAlertasAll());

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }
    
    
    private void onEditarAlerta(Alerta alerta) {

        if (alerta == null) return;
        
        isEditando = true;
        
        alertaEditando = alerta;
        
        txtLimiteGasto.setText(String.valueOf(alerta.getLimite()));

        LocalDate fechaInicio = alerta.getPeriodicidad().getInicioPeriodo();
        LocalDate fechaFin = alerta.getPeriodicidad().getFinPeriodo();
        
        if (ChronoUnit.DAYS.between(fechaInicio, fechaFin) > 7) rbMensual.setSelected(true);
        else rbSemanal.setSelected(true);
        
        cmbCategoria.setValue(
            alerta.getCategoria() != null
                ? buscarCategoria(alerta.getCategoria().getNombre())
                : cmbCategoria.getItems().stream()
                    .filter(c -> c.getNombre().equals("Ninguna"))
                    .findFirst()
                    .orElse(null)
        );

        btnCrearAlerta.setText("Guardar cambios");
    }
    
    private Categoria buscarCategoria(String nombre) {
        return categorias.stream()
            .filter(c -> c.getNombre().equals(nombre))
            .findFirst()
            .orElse(null);
    }
    
    private void recargar() {
        try {
        	categorias.setAll(controlador.listarCategorias());
        	categorias.add(new Categoria("Ninguna"));
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        String texto = (mensaje == null || mensaje.isBlank()) ? "Ha ocurrido un error." : mensaje;
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
    
    //Acción asociado al botón para crear la alerta
    @FXML
    private void onCrearAlerta() throws Exception {
    	
    	if(txtLimiteGasto.getText().isBlank()) mostrarError("Se debe introducir un límite de gasto");
    	else {
    		double limite = Double.valueOf(txtLimiteGasto.getText());
    		Categoria elegida = cmbCategoria.getSelectionModel().getSelectedItem();
    		Categoria categoria = elegida.getNombre().equals("Ninguna") ? null : elegida;
    		String strPeriodicidad = rbSemanal.isSelected() ? "SEMANAL" : "MENSUAL";
    		Periodicidad periodicidad = Periodicidad.MAPA_TIPOS.get(strPeriodicidad);
    		
    		if(!isEditando) controlador.crearAlertas(limite, categoria, periodicidad);
    		else controlador.modificarAlertas(alertaEditando.getId(), limite, categoria, periodicidad);
    		
    		alertas.setAll(controlador.getAlertasAll());
    		limpiarCasillas();
    		
    		if(isEditando) isEditando = false;
    	}
    }
    
    private void limpiarCasillas() {
    	txtLimiteGasto.clear();
    	rbSemanal.setSelected(true);
    	cmbCategoria.getSelectionModel().selectLast();
    }
}
