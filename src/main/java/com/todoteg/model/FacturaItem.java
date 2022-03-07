package com.todoteg.model;

import com.fasterxml.jackson.annotation.JsonInclude;

// clase de apoyo para saber la estructura interna que tiene la lista item en la coleccion facturas
@JsonInclude(JsonInclude.Include.NON_NULL) // Para evitar que se expongan campos nulos en la respuesta del servicio
public class FacturaItem {
	
	private Integer cantidad;
	private Plato plato;
	
	public Integer getCantidad() {
		return cantidad;
	}
	public void setCantidad(Integer cantidad) {
		this.cantidad = cantidad;
	}
	public Plato getPlato() {
		return plato;
	}
	public void setPlato(Plato plato) {
		this.plato = plato;
	}
	
	

}
