package es.um.proyecto.tds.controlador;

import java.util.List;
import java.util.Optional;

import es.um.proyecto.tds.modelo.Alerta;
import es.um.proyecto.tds.modelo.Categoria;
import es.um.proyecto.tds.modelo.Notificacion;
import es.um.proyecto.tds.modelo.Periodicidad;
import es.um.proyecto.tds.modelo.Registro;

public interface ControlAlerta {

	// ALERTAS
	void comprobarAlertas(List<Registro> registros) throws Exception;
	List<Alerta> getAlertasAll() throws Exception;
	List<Alerta> getAlertasBy(Categoria categoria) throws Exception;
	Optional<Alerta> getAlertasBy(int id) throws Exception;
	void crearAlertas(double limite, Categoria categoria, Periodicidad periodicidad) throws Exception;
	void modificarAlertas(int id, double limite, Categoria categoria, Periodicidad periodicidad) throws Exception;
	void borrarAlertas(int id) throws Exception;

	// NOTIFICACIONES
	List<Notificacion> getNotificacionesAll() throws Exception;
	
}
