package com.web_service.exception;

import java.io.Serializable;

public class ApiError implements Serializable {
	private static final long serialVersionUID = 1L;

	private String error;
	
	public ApiError(String error) {
		this.error = error;
	}
	
	public String getError() {
		return this.error;
	}
}
