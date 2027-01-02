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

public class AppControllerImpl implements AppController{
	
	
	
	public AppControllerImpl(FactoryDAO factory) {
		
	}

	@Override
	public List<Categoria> listarCategorias() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void inicializarCategorias() throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void crearCategoria(Categoria categoria) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void crearCategoria(String nombre) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void modificarCategoria(Categoria categoria, String nuevoNombre) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void borrarCategoria(String nombre) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<Registro> listarRegistros() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Registro obtenerRegistro(int id) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void crearRegistro(Registro registro) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void crearRegistro(LocalDate fecha, BigDecimal cantidad, Categoria categoria, String concepto,
			String metodoPago) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void modificarRegistro(Registro registro) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void modificarRegistro(int id, LocalDate fecha, BigDecimal cantidad, Categoria categoria, String concepto,
			String metodoPago) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void borrarRegistro(int id) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<Alerta> getAlertasAll() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Alerta> getAlertasBy(Categoria categoria) throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Optional<Alerta> getAlertasBy(int id) throws Exception {
		// TODO Auto-generated method stub
		return Optional.empty();
	}

	@Override
	public void crearAlertas(double limite, Categoria categoria, Periodicidad periodicidad) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void modificarAlertas(int id, double limite, Categoria categoria, Periodicidad periodicidad)
			throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void borrarAlertas(int id) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<Notificacion> getNotificacionesAll() throws Exception {
		// TODO Auto-generated method stub
		return null;
	}

}
