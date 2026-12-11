package com.taskflow.taskflow_api.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {
	public EmailAlreadyRegisteredException() {
		super("El correo ya está registrado");
	}
}