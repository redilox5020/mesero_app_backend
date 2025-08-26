package com.todoteg.exception;

import java.util.ArrayList;
import java.util.List;

import com.todoteg.dto.ValidacionDTO;

public class ValidacionException extends RuntimeException{
	private static final long serialVersionUID = 1L;
	private List<ValidacionDTO> errores;
	
	public ValidacionException(String message) {
		super(message);
		this.errores = new ArrayList<>();
	}
	
	public ValidacionException(String message, List<ValidacionDTO> errores) {
		super(message);
		this.errores = errores;
	}
	
	public List<ValidacionDTO> getErrores(){
		return this.errores;
	}
}
