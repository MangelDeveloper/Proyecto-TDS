package es.um.proyecto.tds.repositorio.dao;

public abstract class FactoryDAO {
	
	public abstract RegistroDAO getRegistroDAO();
	public abstract CategoriaDAO getCategoriaDAO();
	public abstract CuentaCompartidaDAO getCuentasCompartidasDAO();
	public abstract ParticipanteDAO getParticipanteDAO();
	public abstract AlertaDAO getAlertaDAO();
	public abstract NotificacionDAO getNotificacionDAO();
}
