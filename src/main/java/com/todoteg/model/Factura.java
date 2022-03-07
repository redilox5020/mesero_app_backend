package com.todoteg.model;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL) // Para evitar que se expongan campos nulos en la respuesta del servicio
@Document(collection = "facturas")
public class Factura {

	@Id
	private String id;
	private String descripcion;
	private String observacion;
	
	// @DBRef : a partir del id Obtiene todos los atributos de esa clase sin necesidad de un query adicional
	// sin embargo con webflux esta sin soporte
	private Cliente cliente; // permite explorar los demas atributos que pueda tener esa clase
	
	private List<FacturaItem> items;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public String getObservacion() {
		return observacion;
	}

	public void setObservacion(String observacion) {
		this.observacion = observacion;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public List<FacturaItem> getItems() {
		return items;
	}

	public void setItems(List<FacturaItem> item) {
		this.items = item;
	}
	
	
}
