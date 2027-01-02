package es.um.proyecto.tds.controlador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import es.um.proyecto.tds.modelo.Alerta;
import es.um.proyecto.tds.modelo.Categoria;
import es.um.proyecto.tds.modelo.Notificacion;
import es.um.proyecto.tds.modelo.Periodicidad;
import es.um.proyecto.tds.modelo.Registro;

public interface AppController {

	// CATEGORÍAS
	List<Categoria> listarCategorias() throws Exception;
	void inicializarCategorias() throws Exception;
	void crearCategoria(Categoria categoria) throws Exception;
	void crearCategoria(String nombre) throws Exception;
	void modificarCategoria(Categoria categoria, String nuevoNombre) throws Exception;
	void borrarCategoria(String nombre) throws Exception;

	// REGISTROS
	List<Registro> listarRegistros() throws Exception;
	Registro obtenerRegistro(int id) throws Exception;
	void crearRegistro(Registro registro) throws Exception;
	void crearRegistro(LocalDate fecha, BigDecimal cantidad, Categoria categoria, String concepto, String metodoPago) throws Exception;
	void modificarRegistro(Registro registro) throws Exception;
	void modificarRegistro(int id, LocalDate fecha, BigDecimal cantidad, Categoria categoria, String concepto, String metodoPago) throws Exception;
	void borrarRegistro(int id) throws Exception;

	// ALERTAS
	List<Alerta> getAlertasAll() throws Exception;
	List<Alerta> getAlertasBy(Categoria categoria) throws Exception;
	Optional<Alerta> getAlertasBy(int id) throws Exception;
	void crearAlertas(double limite, Categoria categoria, Periodicidad periodicidad) throws Exception;
	void modificarAlertas(int id, double limite, Categoria categoria, Periodicidad periodicidad) throws Exception;
	void borrarAlertas(int id) throws Exception;

	// NOTIFICACIONES
	List<Notificacion> getNotificacionesAll() throws Exception;



	
}
