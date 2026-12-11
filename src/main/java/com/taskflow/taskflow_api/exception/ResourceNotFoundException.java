package com.taskflow.taskflow_api.exception;

public class ResourceNotFoundException extends RuntimeException {
	public ResourceNotFoundException(String resource) {
		super(resource + " no encontrado");
	}
}