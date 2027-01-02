package es.um.proyecto.tds.arranque;

import es.um.proyecto.tds.controlador.AppController;

public abstract class Configuracion {
	private static Configuracion instancia;
	
	/**
	 * Solo debe ser invocado desde App
	 */
	static void setInstancia(Configuracion impl) {
		Configuracion.instancia = impl; 
	}
	
	public static Configuracion getInstancia() {
		return Configuracion.instancia;
	}
	
	public abstract AppController getAppController();
}
