package com.todoteg.validator;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import reactor.core.publisher.Mono;

@Component
public class RequestValidator {

	@Autowired
	private Validator validator;
	
	public <T> Mono<T> validate(T obj){
		// se valida si el objeto es nulo para entonces lanzar un bloque de error
		if(obj == null) {
			return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST)); // 400
		}
		// pasamos el objeto implicado al metodo validate, este ultimo va a evaluar si es que el objeto no cumple con las restricciones que se definieron desde el Modelo
		Set<ConstraintViolation<T>> violations = this.validator.validate(obj); // si hay violacciones se expresan en esta variable
		
		if(violations == null || violations.isEmpty()) {
			// si no existen violaciones se devuelve el objeto tal y como esta
			return Mono.just(obj);
		}
		// si es que hay violaciones retornamos un bad request 
		return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST));
	}
}
