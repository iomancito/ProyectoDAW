package com.web_service.exception;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.web_service.log.LogService;

@ControllerAdvice
public class ErrorExceptionHandler extends ResponseEntityExceptionHandler {

	@Autowired
	private LogService logService;

	@ExceptionHandler(DataIntegrityViolationException.class)
	protected ResponseEntity<?> handleEntityNotFound(DataIntegrityViolationException ex, WebRequest webRequest) {
		System.out.println("DataIntegrityViolationException capturada en ExceptionHandler: " + ex.getMessage());
		if (ex.getMessage().contains("Duplicate entry")) {
			logService.registra("CREAR", "Duplicado", "N/A", "N/A", false);
			return handleExceptionInternal(ex, new ApiError("Elemento duplicado."), new HttpHeaders(), HttpStatus.BAD_REQUEST,
					webRequest);
		}
		if (ex.getMessage().contains("Cannot delete or update")) {
			logService.registra("DELETE/UPDATE", "CONSTRAINT VIOLATION", "N/A", "N/A", false);
			return handleExceptionInternal(ex, new ApiError("Violación de restricción."), new HttpHeaders(),
					HttpStatus.BAD_REQUEST, webRequest);
		}
		return handleExceptionInternal(ex, new ApiError("ExceptionHandler: ".concat(ex.getMessage())), new HttpHeaders(),
				HttpStatus.NOT_FOUND, webRequest);
	}

	// @ExceptionHandler(Exception.class)
	// protected ResponseEntity<?> handleAllExceptions(Exception ex, WebRequest
	// webRequest){
	// logService.registra("ERROR", "GENERAL", ex.getMessage(), "N/A", false);
	// return handleExceptionInternal(ex, new ApiError("Error interno del
	// servidor"), new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, webRequest);
	// }

}
