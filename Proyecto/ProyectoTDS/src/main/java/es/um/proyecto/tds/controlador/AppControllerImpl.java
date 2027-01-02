package es.um.proyecto.tds.controlador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import es.um.proyecto.tds.modelo.Alerta;
import es.um.proyecto.tds.modelo.Categoria;
import es.um.proyecto.tds.modelo.Divisa;
import es.um.proyecto.tds.modelo.Notificacion;
import es.um.proyecto.tds.modelo.Periodicidad;
import es.um.proyecto.tds.modelo.Registro;
import es.um.proyecto.tds.repositorio.dao.AlertaDAO;
import es.um.proyecto.tds.repositorio.dao.FactoryDAO;
import es.um.proyecto.tds.repositorio.dao.NotificacionDAO;

public class AppControllerImpl implements AppController{
	private FactoryDAO factory;
	private ControlAlertaImpl controladorAlerta;
	private ControlRegistroImpl controladorRegistro;
	
	public AppControllerImpl(FactoryDAO factory) {
		this.factory = factory;
		this.controladorAlerta = new ControlAlertaImpl(factory);
		this.controladorRegistro = new ControlRegistroImpl(factory, controladorAlerta);
	}

	@Override
	public List<Categoria> listarCategorias() throws Exception {
		return this.controladorRegistro.listarCategorias();
	}

	@Override
	public void inicializarCategorias() throws Exception {
		this.controladorRegistro.inicializarCategorias();
	}

	@Override
	public void crearCategoria(Categoria categoria) throws Exception {
		this.controladorRegistro.crearCategoria(categoria);
	}

	@Override
	public void crearCategoria(String nombre) throws Exception {
		this.controladorRegistro.crearCategoria(nombre);
	}

	@Override
	public void modificarCategoria(Categoria categoria, String nuevoNombre) throws Exception {
		this.controladorRegistro.modificarCategoria(categoria, nuevoNombre);
	}

	@Override
	public void borrarCategoria(String nombre) throws Exception {
		this.controladorRegistro.borrarCategoria(nombre);
	}

	@Override
	public List<Registro> listarRegistros() throws Exception {
		return this.controladorRegistro.listarRegistros();
	}

	@Override
	public Registro obtenerRegistro(int id) throws Exception {
		return this.controladorRegistro.obtenerRegistro(id);
	}

	@Override
	public void crearRegistro(Registro registro) throws Exception {
		this.controladorRegistro.crearRegistro(
				registro.getFecha(), 
				registro.getCantidad(), 
				registro.getCategoria(), 
				registro.getConcepto(), 
				registro.getMetodoPago());
	}

	@Override
	public void crearRegistro(LocalDate fecha, BigDecimal cantidad, Categoria categoria, String concepto,String metodoPago) throws Exception {
		Registro registro = new Registro(fecha, cantidad, categoria);
		registro.setConcepto(concepto != null ? concepto : "");
		registro.setMetodoPago(metodoPago != null ? metodoPago : "");
		crearRegistro(registro);
	}

	@Override
	public void modificarRegistro(Registro registro) throws Exception {
		this.controladorRegistro.modificarRegistro(
				registro.getId(), 
				registro.getFecha(), 
				registro.getCantidad(), 
				registro.getCategoria(), 
				registro.getConcepto(), 
				registro.getConcepto());
	}

	@Override
	public void modificarRegistro(int id, LocalDate fecha, BigDecimal cantidad, Categoria categoria, String concepto,
			String metodoPago) throws Exception {
		Registro registro = obtenerRegistro(id);
		registro.setFecha(fecha);
		registro.setCantidad(cantidad);
		registro.setCategoria(categoria);
		registro.setConcepto(concepto != null ? concepto : "");
		registro.setMetodoPago(metodoPago != null ? metodoPago : "");
		modificarRegistro(registro);
	}

	@Override
	public void borrarRegistro(int id) throws Exception {
		this.controladorRegistro.borrarRegistro(id);
	}

	@Override
	public List<Alerta> getAlertasAll() throws Exception {
		return this.controladorAlerta.getAlertasAll();
	}

	@Override
	public List<Alerta> getAlertasBy(Categoria categoria) throws Exception {
		return this.controladorAlerta.getAlertasBy(categoria);
	}

	@Override
	public Optional<Alerta> getAlertasBy(int id) throws Exception {
		return this.controladorAlerta.getAlertasBy(id);
	}

	@Override
	public void crearAlertas(double limite, Categoria categoria, Periodicidad periodicidad) throws Exception {
		this.controladorAlerta.crearAlertas(limite, categoria, periodicidad);
	}

	@Override
	public void modificarAlertas(int id, double limite, Categoria categoria, Periodicidad periodicidad)
			throws Exception {
		this.controladorAlerta.modificarAlertas(id, limite, categoria, periodicidad);
	}

	@Override
	public void borrarAlertas(int id) throws Exception {
		this.controladorAlerta.borrarAlertas(id);
	}

	@Override
	public List<Notificacion> getNotificacionesAll() throws Exception {
		return this.controladorAlerta.getNotificacionesAll();
	}

}
