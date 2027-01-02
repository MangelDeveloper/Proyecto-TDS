package es.um.proyecto.tds.controlador;

import es.um.proyecto.tds.arranque.App;
import es.um.proyecto.tds.modelo.Categoria;
import es.um.proyecto.tds.modelo.Registro;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Screen;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador JavaFX de la ventana principal
 */
public class MainViewController {
    // ---- Vista (inyectada desde main-view.fxml) ----
    @FXML private ComboBox<Categoria> cmbFiltroCategoria;
    @FXML private TextField txtBusqueda;
    @FXML private TableView<Registro> tablaGastos;
    @FXML private TableColumn<Registro, LocalDate> colFecha;
    @FXML private TableColumn<Registro, BigDecimal> colCantidad;
    @FXML private TableColumn<Registro, String> colCategoria;
    @FXML private TableColumn<Registro, String> colConcepto;
    @FXML private TableColumn<Registro, String> colMetodoPago;
    @FXML private TableColumn<Registro, Void> colAcciones;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private TextField txtConcepto;
    @FXML private TextField txtMetodoPago;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelarEdicion;
    @FXML private Label lblTituloFormulario;
    @FXML private Label lblMensaje;
    @FXML private Button btnNoLeidas;
    @FXML private Button btnAbrirVentana;
    @FXML private Button btnAddAlerta;
    @FXML private Button btnNotificaciones;
    @FXML private Button btnCuentasCompartidas;
    
    // ---- Modelo ----
    private final ControladorRegistro controlador = ControladorRegistro.INSTANCE;
    private final ObservableList<Registro> registros = FXCollections.observableArrayList();
    private final DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Registro registroEditando;
    
    //Rutas de las vistas
    private final String PATH_BASE = "/es/um/proyecto/tds/view/";
    private final String PATH_VIEW_ALERTA = PATH_BASE+"alerta-view.fxml";
    private final String PATH_VIEW_LECTURA = PATH_BASE+"lectura-view.fxml";
    private final String PATH_VIEW_CATEGORIA = PATH_BASE+"categorias-view.fxml";
    private final String PATH_VIEW_NOTIFICACIONES = PATH_BASE+"notificaciones-view.fxml";
    private final String PATH_VIEW_CCOMPARTIDAS = PATH_BASE+"ccompartidas-view.fxml";
    
    //Dimensiones de la ventana alerta
    private final double WIDTH_ALERTA = 0.22;
    private final double HEIGHT_ALERTA = 0.15;
    private final int MIN_WIDTH_ALERTA_WINDOW = 900;
    private final int MIN_HEIGHT_ALERTA_WINDOW = 700;
    private final int MAX_WIDTH_ALERTA_WINDOW = 1080;
    private final int MAX_HEIGHT_ALERTA_WINDOW = 900;

    //Dimensiones de la ventana notificaciones
    private final double WIDTH_NOTIFICACIONES = 0.22;
    private final double HEIGHT_NOTIFICACIONES = 0.15;
    private final int MIN_WIDTH_NOTIFICACIONES_WINDOW = 900;
    private final int MIN_HEIGHT_NOTIFICACIONES_WINDOW = 700;
    private final int MAX_WIDTH_NOTIFICACIONES_WINDOW = 1080;
    private final int MAX_HEIGHT_NOTIFICACIONES_WINDOW = 900;
    
  //Dimensiones de la ventana cuentas compartidas
    private final double WIDTH_CCOMPARTIDAS = 0.22;
    private final double HEIGHT_CCOMPARTIDAS = 0.15;
    private final int MIN_WIDTH_CCOMPARTIDAS_WINDOW = 900;
    private final int MIN_HEIGHT_CCOMPARTIDAS_WINDOW = 700;
    private final int MAX_WIDTH_CCOMPARTIDAS_WINDOW = 1080;
    private final int MAX_HEIGHT_CCOMPARTIDAS_WINDOW = 900;
    
    @FXML
    private void initialize() {
        configurarTabla();
        tablaGastos.setItems(registros);
        tablaGastos.setPlaceholder(new Label("No hay gastos registrados."));
        txtCantidad.setTextFormatter(
    			new TextFormatter<String>(change -> {
    				
    				String texto = change.getControlNewText();
    				if (texto.isEmpty() || texto.matches("\\d{1,7}(\\.\\d{0,2})?"))
    	                return change;
    	            

    	            return null;
    			})
    	);
        cargarCategorias();
        limpiarFormulario();
        refrescarLista();
    }

    @FXML
    private void onCuentasCompartidas() {
    	FXMLLoader loader = new FXMLLoader(App.class.getResource(PATH_VIEW_CCOMPARTIDAS));
    	
    	Scene scene;
		try {
			Screen screen = Screen.getPrimary();
			Rectangle2D bounds = screen.getVisualBounds();

			double width = bounds.getWidth() * WIDTH_CCOMPARTIDAS;
			double height = bounds.getHeight() * HEIGHT_CCOMPARTIDAS;
			
			scene = new Scene(loader.load(), width, height);
			Stage stage = new Stage();
	        stage.setTitle("Gestión de cuentas compartidas");
	        stage.setScene(scene);
	        stage.setMinWidth(MIN_WIDTH_CCOMPARTIDAS_WINDOW);
	        stage.setMaxWidth(MAX_WIDTH_CCOMPARTIDAS_WINDOW);
	        stage.setMinHeight(MIN_HEIGHT_CCOMPARTIDAS_WINDOW);
	        stage.setMaxHeight(MAX_HEIGHT_CCOMPARTIDAS_WINDOW);
	        stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		}
    }
    
    // ------------------------------------------------------------------
    // Manejadores de eventos
    // ------------------------------------------------------------------

    @FXML
    private void onFiltrar() {
        refrescarLista();
    }
    
    @FXML
    private void onVerNotificaciones() {
    	FXMLLoader loader = new FXMLLoader(
                App.class.getResource(PATH_VIEW_NOTIFICACIONES));
    	
    	Scene scene;
		try {
			Screen screen = Screen.getPrimary();
			Rectangle2D bounds = screen.getVisualBounds();

			double width = bounds.getWidth() * WIDTH_NOTIFICACIONES;
			double height = bounds.getHeight() * HEIGHT_NOTIFICACIONES;
			
			scene = new Scene(loader.load(), width, height);
			Stage stage = new Stage();
	        stage.setTitle("Historial de notificaciones");
	        stage.setScene(scene);
	        stage.setMinWidth(MIN_WIDTH_NOTIFICACIONES_WINDOW);
	        stage.setMaxWidth(MAX_WIDTH_NOTIFICACIONES_WINDOW);
	        stage.setMinHeight(MIN_HEIGHT_NOTIFICACIONES_WINDOW);
	        stage.setMaxHeight(MAX_HEIGHT_NOTIFICACIONES_WINDOW);
	        stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		}
    }
    
    @FXML
    private void onAddAlerta() {
    	FXMLLoader loader = new FXMLLoader(
                App.class.getResource(PATH_VIEW_ALERTA));
    	
    	Scene scene;
		try {
			Screen screen = Screen.getPrimary();
			Rectangle2D bounds = screen.getVisualBounds();

			double width = bounds.getWidth() * WIDTH_ALERTA;
			double height = bounds.getHeight() * HEIGHT_ALERTA;
			
			scene = new Scene(loader.load(), width, height);
			Stage stage = new Stage();
	        stage.setTitle("Creación de una nueva alerta");
	        stage.setScene(scene);
	        stage.setMinWidth(MIN_WIDTH_ALERTA_WINDOW);
	        stage.setMaxWidth(MAX_WIDTH_ALERTA_WINDOW);
	        stage.setMinHeight(MIN_HEIGHT_ALERTA_WINDOW);
	        stage.setMaxHeight(MAX_HEIGHT_ALERTA_WINDOW);
	        stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		}
    }

    @FXML
    private void onQuitarFiltro() {
        cmbFiltroCategoria.setValue(null);
        txtBusqueda.clear();
        refrescarLista();
    }

    @FXML
    private void onGuardarGasto() {
        BigDecimal cantidad;
        try {
            cantidad = new BigDecimal(txtCantidad.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            mostrarError("El importe debe ser un número válido.");
            return;
        }

        Categoria categoria = cmbCategoria.getValue();
        String concepto = txtConcepto.getText();
        String metodoPago = txtMetodoPago.getText();
        boolean editando = registroEditando != null;

        try {
            if (editando) {
                controlador.modificarRegistro(registroEditando.getId(), dpFecha.getValue(), cantidad,
                        categoria, concepto, metodoPago);
            } else {
                controlador.crearRegistro(dpFecha.getValue(), cantidad, categoria, concepto, metodoPago);
            }
            limpiarFormulario();
            refrescarLista();
            mostrarMensaje(editando ? "Gasto modificado correctamente." : "Gasto añadido correctamente.", false);
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelarEdicion() {
        limpiarFormulario();
    }

    @FXML
    private void onAbrirVentana(){
    	
    	FXMLLoader loader = new FXMLLoader(
                App.class.getResource(PATH_VIEW_LECTURA));
    	
    	Scene scene;
		try {
			scene = new Scene(loader.load(), 600, 600);
			Stage stage = new Stage();
	        stage.setTitle("Información de la noticia");
	        stage.setScene(scene);
	        stage.show();
		} catch (IOException e) {
			e.printStackTrace();
		}
    	
    }

    @FXML
    private void onAbrirCategorias() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    App.class.getResource(PATH_VIEW_CATEGORIA));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            if (btnGuardar.getScene() != null && btnGuardar.getScene().getWindow() != null) {
                stage.initOwner(btnGuardar.getScene().getWindow());
            }
            stage.setTitle("Gestión de categorías");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cargarCategorias();
            refrescarLista();
        } catch (Exception e) {
            mostrarError("No se pudo abrir la gestión de categorías: " + e.getMessage());
        }
    }

    private void onEditarRegistro(Registro registro) {
        if (registro == null) {
            return;
        }
        registroEditando = registro;
        dpFecha.setValue(registro.getFecha());
        txtCantidad.setText(registro.getCantidad() == null ? ""
                : registro.getCantidad().stripTrailingZeros().toPlainString());
        cmbCategoria.setValue(buscarCategoria(cmbCategoria.getItems(),
                registro.getCategoria() != null ? registro.getCategoria().getNombre() : null));
        txtConcepto.setText(registro.getConcepto() == null ? "" : registro.getConcepto());
        txtMetodoPago.setText(registro.getMetodoPago() == null ? "" : registro.getMetodoPago());
        lblTituloFormulario.setText("Editar gasto");
        btnGuardar.setText("Guardar cambios");
        lblMensaje.setText("");
    }

    private void onEliminarRegistro(Registro registro) {
        if (registro == null) return;
        
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar gasto");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Seguro que quieres borrar el gasto seleccionado?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) return;
        

        try {
            controlador.borrarRegistro(registro.getId());
            if (registroEditando != null && registroEditando.getId() == registro.getId()) {
                limpiarFormulario();
            }
            refrescarLista();
            mostrarMensaje("Gasto eliminado correctamente.", false);
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // Lógica de la pantalla
    // ------------------------------------------------------------------

    private void configurarTabla() {
        colFecha.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFecha()));
        colFecha.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean empty) {
                super.updateItem(fecha, empty);
                setText((empty || fecha == null) ? null : fecha.format(formatoFecha));
            }
        });

        colCantidad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getCantidad()));
        colCantidad.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(BigDecimal cantidad, boolean empty) {
                super.updateItem(cantidad, empty);
                setText((empty || cantidad == null) ? null : String.format(Locale.ROOT, "%.2f €", cantidad));
            }
        });

        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCategoria() != null ? c.getValue().getCategoria().getNombre() : ""));
        colConcepto.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getConcepto() != null ? c.getValue().getConcepto() : ""));
        colMetodoPago.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getMetodoPago() != null ? c.getValue().getMetodoPago() : ""));

        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Button btnEditar = new Button("Editar");
            private final Button btnEliminar = new Button("Eliminar");

            {
                btnEditar.setOnAction(e -> {
                    int indice = getIndex();
                    if (indice >= 0 && indice < getTableView().getItems().size()) {
                        onEditarRegistro(getTableView().getItems().get(indice));
                    }
                });
                btnEliminar.setOnAction(e -> {
                    int indice = getIndex();
                    if (indice >= 0 && indice < getTableView().getItems().size()) {
                        onEliminarRegistro(getTableView().getItems().get(indice));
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

    private void cargarCategorias() {
        try {
            List<Categoria> categorias = controlador.listarCategorias();
            String nombreFiltro = cmbFiltroCategoria.getValue() != null ? cmbFiltroCategoria.getValue().getNombre() : null;
            String nombreFormulario = cmbCategoria.getValue() != null ? cmbCategoria.getValue().getNombre() : null;

            cmbFiltroCategoria.getItems().setAll(categorias);
            cmbCategoria.getItems().setAll(categorias);
            cmbFiltroCategoria.setValue(buscarCategoria(categorias, nombreFiltro));

            Categoria seleccion = buscarCategoria(categorias, nombreFormulario);
            if (seleccion == null) {
                seleccion = buscarCategoria(categorias, Categoria.CATEGORIA_POR_DEFECTO);
            }
            if (seleccion == null && !categorias.isEmpty()) {
                seleccion = categorias.get(0);
            }
            cmbCategoria.setValue(seleccion);
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private Categoria buscarCategoria(List<Categoria> categorias, String nombre) {
        if (nombre == null) {
            return null;
        }
        return categorias.stream()
                .filter(c -> c.getNombre() != null && c.getNombre().equalsIgnoreCase(nombre))
                .findFirst()
                .orElse(null);
    }

    private void refrescarLista() {
        try {
            Categoria filtroCategoria = cmbFiltroCategoria.getValue();
            String texto = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase();
            List<Registro> filtrados = new ArrayList<>();

            for (Registro registro : controlador.listarRegistros()) {
                if (filtroCategoria != null && (registro.getCategoria() == null
                        || !filtroCategoria.getNombre().equalsIgnoreCase(registro.getCategoria().getNombre()))) {
                    continue;
                }
                if (!texto.isEmpty()) {
                    String concepto = registro.getConcepto() == null ? "" : registro.getConcepto().toLowerCase();
                    String metodoPago = registro.getMetodoPago() == null ? "" : registro.getMetodoPago().toLowerCase();
                    if (!concepto.contains(texto) && !metodoPago.contains(texto)) {
                        continue;
                    }
                }
                filtrados.add(registro);
            }
            registros.setAll(filtrados);
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiarFormulario() {
        registroEditando = null;
        dpFecha.setValue(LocalDate.now());
        txtCantidad.clear();
        txtConcepto.clear();
        txtMetodoPago.clear();
        if (lblTituloFormulario != null) {
            lblTituloFormulario.setText("Nuevo gasto");
        }
        if (btnGuardar != null) {
            btnGuardar.setText("Añadir gasto");
        }
        if (cmbCategoria != null) {
            Categoria porDefecto = buscarCategoria(cmbCategoria.getItems(), Categoria.CATEGORIA_POR_DEFECTO);
            if (porDefecto == null && !cmbCategoria.getItems().isEmpty()) {
                porDefecto = cmbCategoria.getItems().get(0);
            }
            cmbCategoria.setValue(porDefecto);
        }
        if (lblMensaje != null) {
            lblMensaje.setText("");
        }
    }

    private void mostrarMensaje(String texto, boolean esError) {
        lblMensaje.setText(texto);
        lblMensaje.setStyle(esError ? "-fx-text-fill: #c0392b;" : "-fx-text-fill: #27ae60;");
    }

    private void mostrarError(String mensaje) {
        String texto = (mensaje == null || mensaje.isBlank()) ? "Ha ocurrido un error." : mensaje;
        if (lblMensaje != null) {
            mostrarMensaje(texto, true);
        }
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(texto);
        alerta.showAndWait();
    }
}
