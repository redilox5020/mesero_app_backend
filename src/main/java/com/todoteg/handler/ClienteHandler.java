package com.todoteg.handler;

import java.net.URI;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.todoteg.model.Cliente;
import com.todoteg.service.IClienteService;
import com.todoteg.validator.RequestValidator;

import reactor.core.publisher.Mono;

@Component
public class ClienteHandler {
	
	@Autowired
	private IClienteService service;
	
	@Autowired
	private RequestValidator validadorGeneral;
	
	public Mono<ServerResponse> listar(ServerRequest req){
		return ServerResponse
				.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(service.listar(), Cliente.class);
	}
	
	public Mono<ServerResponse> listarPorId(ServerRequest req){
		String id = req.pathVariable("id"); // capturo el id que viaja en el request
		
		return service.listarPorId(id) // Devuelve Mono<Cliente>
				.flatMap(cl -> ServerResponse
							.ok()
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(cl))
						)
				.switchIfEmpty(ServerResponse.notFound().build()); //build: Cree la entidad de respuesta sin cuerpo.
	}
	
	
	public Mono<ServerResponse> registrar(ServerRequest req){
		Mono<Cliente> monoCliente = req.bodyToMono(Cliente.class); // se recupera el contenido que se envia como JSON a la peticion y se convierte a Mono
		
		return monoCliente
				.flatMap(validadorGeneral::validate)
				.flatMap(service::registrar) // c -> service.registrar(c)
				.flatMap(cl -> ServerResponse.created(URI.create(req.uri().toString().concat(cl.getId()))) // 201 siempre devuelve la url del recurso generado o bloque de localizacion;
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(cl))
				);
	}
	
	public Mono<ServerResponse> modificar(ServerRequest req){
		Mono<Cliente> clienteBody = req.bodyToMono(Cliente.class); // Json de plato que recibe el endpoint
		Mono<Cliente> clienteBD = service.listarPorId(req.pathVariable("id")); // se consulta el id del plato, recibido por url 
		
		return clienteBD
				.zipWith(clienteBody, (clBD, clBody) -> {
					// Seteando Nueva info del plato
					clBD.setId(req.pathVariable("id"));
					clBD.setNombres(clBody.getNombres());
					clBD.setApellidos(clBody.getApellidos());
					clBD.setFechaNac(clBody.getFechaNac());
					clBD.setUrlFoto(clBody.getUrlFoto());	
					return clBD;
				})
				.flatMap(validadorGeneral::validate)
				.flatMap(service::modificar) // se envia el plato modificado al servicio, para guardarlo
				.flatMap(cl -> ServerResponse.ok() // se responde con un 200 ok
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(cl))  // se expone el plato modificado en el body de la respuesta
						)
				.switchIfEmpty(ServerResponse.notFound().build()); // en caso de no existir el id recibido; se ejecuta este bloque
	}
	
	public Mono<ServerResponse> eliminar(ServerRequest req){
		String id = req.pathVariable("id");
		
		return service.listarPorId(id)
				.flatMap(cl -> service.eliminar(cl.getId())
						.then(ServerResponse.noContent().build()))
				.switchIfEmpty(ServerResponse.notFound().build());
	}
	
}
