package com.web_service.log;

public interface LogService {

	public LogEntity registra(String accion, String recurso, String estadoInicial, String estadoFinal, boolean resultado);

}
