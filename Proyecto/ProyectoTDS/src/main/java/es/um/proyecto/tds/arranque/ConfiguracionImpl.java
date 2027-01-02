package es.um.proyecto.tds.arranque;

import es.um.proyecto.tds.controlador.AppController;
import es.um.proyecto.tds.controlador.AppControllerImpl;
import es.um.proyecto.tds.repositorio.FactorySQLite;

public class ConfiguracionImpl extends Configuracion{
	private AppController controlador;

	public ConfiguracionImpl() {
		this.controlador = new AppControllerImpl(new FactorySQLite());
	}

	@Override
	public AppController getAppController() {
		return controlador;
	}
	
}
