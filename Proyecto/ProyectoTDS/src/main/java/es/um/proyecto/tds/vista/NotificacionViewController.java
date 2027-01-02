
package es.um.proyecto.tds.vista;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableCell;
import es.um.proyecto.tds.arranque.Configuracion;
import es.um.proyecto.tds.controlador.AppController;
import es.um.proyecto.tds.modelo.Notificacion;

public class NotificacionViewController {

    @FXML
    private TableView<Notificacion> tblNotificaciones;
    @FXML
    private TableColumn<Notificacion,Integer> colAlerta;
    @FXML
    private TableColumn<Notificacion,LocalDate> colFecha;
    @FXML
    private TableColumn<Notificacion, String> colEstado;

    private final AppController controlador = Configuracion.getInstancia().getAppController();
    private final ObservableList<Notificacion> notificaciones = FXCollections.observableArrayList();
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        configurarTabla();
        tblNotificaciones.setItems(notificaciones);
        cargarNotificaciones();
    }

    private void configurarTabla() {

        //Identificador de la alerta
        colAlerta.setCellValueFactory(
            celda -> new SimpleObjectProperty<>(
                celda.getValue().getAlerta()
            )
        );

        //Fecha de la notificación
        colFecha.setCellValueFactory(
            celda -> new SimpleObjectProperty<>(
                celda.getValue().getFecha()
            )
        );

        colFecha.setCellFactory(columna -> new TableCell<>() {

            @Override
            protected void updateItem(LocalDate fecha, boolean empty) {

                super.updateItem(fecha, empty);

                if (empty || fecha == null) setText(null);
                else setText(fecha.format(FORMATO_FECHA));
                
            }
        });

        // Estado de la notificación
        colEstado.setCellValueFactory(
            celda -> new SimpleStringProperty(
                celda.getValue().isLeida()
                    ? "Leída"
                    : "Pendiente"
            )
        );
    }

    private void cargarNotificaciones() {

        try {
            notificaciones.setAll(controlador.getNotificacionesAll());
        } catch (Exception e) {

            Alert error = new Alert(Alert.AlertType.ERROR);
            error.setTitle("Error");
            error.setHeaderText("No se pudieron cargar las notificaciones");
            error.setContentText(e.getMessage());
            error.showAndWait();
        }
    }
}
