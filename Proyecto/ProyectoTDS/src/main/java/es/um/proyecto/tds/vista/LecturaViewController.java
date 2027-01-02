package es.um.proyecto.tds.vista;

import es.um.proyecto.tds.arranque.Configuracion;
import es.um.proyecto.tds.controlador.AppController;
import es.um.proyecto.tds.controlador.ControlRegistroImpl;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;

/**
 * Controlador JavaFX de la ventana principal
 */
public class LecturaViewController {

    @FXML private Label lblTituloCategoria;
    @FXML private TextArea txtDetalle;
    @FXML private Label lblSeccion;
    @FXML private Label lblEstado;
    @FXML private Label lblNumString;
    @FXML private Button btnLeida;
    @FXML private Button btnCerrar;
    
    // ---- Modelo ----
    private final AppController controlador = Configuracion.getInstancia().getAppController();
    
    
    @FXML
    private void initialize() {
        
    }

    @FXML
    private void onMarcarLeida() {
    	
    }
    
    @FXML
    private void onCerrar() {
    	btnCerrar.getScene().getWindow();
    }
    

  

    

    
}
