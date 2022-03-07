package com.todoteg.model;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL) // Para evitar que se expongan campos nulos en la respuesta del servicio
@Document(collection = "platos")
public class Plato {
	
	@Id
	private String id;
	
	// @Field(name = "nombre_plato") -> si es que se desea cambiar el nombre del atributo en la coleccion
	
	@Size(min = 3)
	private String nombre;
	@NotNull
	@Min(1)
	private Double precio;
	
	@NotNull
	private Boolean estado;
	
	public Plato() {
		
	}

	public Plato(String id, @Size(min = 3) String nombre, @NotNull @Min(1) Double precio, @NotNull Boolean estado) {		
		this.id = id;
		this.nombre = nombre;
		this.precio = precio;
		this.estado = estado;
	}
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
	}
	public Double getPrecio() {
		return precio;
	}
	public void setPrecio(Double precio) {
		this.precio = precio;
	}
	public Boolean getEstado() {
		return estado;
	}
	public void setEstado(Boolean estado) {
		this.estado = estado;
	}
	
	
}
