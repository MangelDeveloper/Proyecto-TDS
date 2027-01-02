package es.um.proyecto.tds.controlador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import es.um.proyecto.tds.modelo.Alerta;
import es.um.proyecto.tds.modelo.Categoria;
import es.um.proyecto.tds.modelo.Notificacion;
import es.um.proyecto.tds.modelo.Periodicidad;
import es.um.proyecto.tds.modelo.Registro;
import es.um.proyecto.tds.repositorio.dao.AlertaDAO;
import es.um.proyecto.tds.repositorio.dao.FactoryDAO;
import es.um.proyecto.tds.repositorio.dao.NotificacionDAO;
import javafx.scene.control.Alert;

public class ControlAlertaImpl implements ControlAlerta{
	
	private final AlertaDAO alertaDAO;
	private final NotificacionDAO notificacionDAO;
	
	public ControlAlertaImpl(FactoryDAO factory) {
		this.alertaDAO = factory.getAlertaDAO();
		this.notificacionDAO = factory.getNotificacionDAO();
	}
	
	@Override
	public void comprobarAlertas(List<Registro> registros) throws Exception {
		List<Alerta> alertas = alertaDAO.getAll();

		for (Alerta alerta : alertas) {

		    LocalDate fechaInicio = alerta.getPeriodicidad().getInicioPeriodo();
		    LocalDate fechaFin = alerta.getPeriodicidad().getFinPeriodo();

		    BigDecimal suma = registros.stream()
		        //Comprobar que el registro pertenece al periodo semanal o mensual
		        .filter(r ->
		            !r.getFecha().isBefore(fechaInicio) &&
		            !r.getFecha().isAfter(fechaFin)
		        )
		        //Si la alerta tiene categoría, filtrar por ella
		        .filter(r ->
		            alerta.getCategoria() == null ||
		            (r.getCategoria() != null &&
		             r.getCategoria().getNombre().equals(
		                 alerta.getCategoria().getNombre()
		             ))
		        )
		        //Obtener las cantidades
		        .map(Registro::getCantidad)
		        //Sumar los importes
		        .reduce(BigDecimal.ZERO, BigDecimal::add);

		    //Comprobar si se ha superado el límite
		    if (suma.compareTo(BigDecimal.valueOf(alerta.getLimite())) > 0) {

		        Notificacion notificacion =
		            new Notificacion(alerta.getId(), LocalDate.now(), false);

		        notificacionDAO.crear(notificacion);

		        Alert warning = new Alert(Alert.AlertType.WARNING);
		        warning.setTitle("Notificación");
		        warning.setHeaderText(null);
		        warning.setContentText(
		            "Se ha excedido el límite de gasto " + alerta.getLimite()
		        );
		        warning.showAndWait();
		    }
		}
	}
	


	@Override
	public List<Alerta> getAlertasAll() throws Exception {
		try {
			return alertaDAO.getAll();
		} catch (Exception e) {
			System.err
					.println("[ControladorRegistro] No se pudieron cargar las alertas de la base de datos. Detalle: "
							+ e.getMessage());
			e.printStackTrace();
			throw new Exception("No se pudieron cargar las alertas de la base de datos.", e);
		}
	}
	
	@Override
	public List<Alerta> getAlertasBy(Categoria categoria) throws Exception {
		try {
			return alertaDAO.getByCategory(categoria);
		} catch (Exception e) {
			System.err
					.println("[ControladorRegistro] No se pudieron cargar las alertas de la base de datos. Detalle: "
							+ e.getMessage());
			e.printStackTrace();
			throw new Exception("No se pudieron cargar las alertas de la base de datos.", e);
		}
	}

	@Override
	public Optional<Alerta> getAlertasBy(int id) throws Exception{
		try {
			return alertaDAO.getById(id);
		} catch (Exception e) {
			System.err
					.println("[ControladorRegistro] No se pudieron cargar la alerta de la base de datos. Detalle: "
							+ e.getMessage());
			e.printStackTrace();
			throw new Exception("No se pudieron cargar la alerta de la base de datos.", e);
		}
	}
	
	@Override
	public void crearAlertas(double limite, Categoria categoria, Periodicidad periodicidad) throws Exception {
		Alerta alerta = new Alerta(limite, categoria, periodicidad);
		
		try {
			alertaDAO.crear(alerta);
		} catch (Exception e) {
			System.err.println("[ControladorRegistro] No se pudo guardar la alerta en la base de datos. Detalle: "
					+ e.getMessage());
			e.printStackTrace();
			throw new Exception("No se pudo guardar la alerta en la base de datos.", e);
		}
	}

	@Override
	public void modificarAlertas(int id, double limite, Categoria categoria, Periodicidad periodicidad)
			throws Exception {
		Alerta alerta = new Alerta(limite, categoria, periodicidad);
		alerta.setId(id);
		alertaDAO.actualizar(alerta);
		
	}

	@Override
	public void borrarAlertas(int id) throws Exception {
		alertaDAO.borrar(id);
	}
	
	public List<Notificacion> getNotificacionesAll() throws Exception {
	    try {
	        return notificacionDAO.getAll();
	    } catch (Exception e) {
	        throw new Exception(
	            "No se pudieron recuperar las notificaciones.", e
	        );
	    }
	}
}
