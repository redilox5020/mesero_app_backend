package com.todoteg.handler;

import java.net.URI;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.todoteg.model.Factura;
import com.todoteg.service.IFacturaService;
import com.todoteg.validator.RequestValidator;

import reactor.core.publisher.Mono;

@Component
public class FacturaHandler {
	
	@Autowired
	private IFacturaService service;
	
	@Autowired
	private RequestValidator validadorGeneral;
	
	public Mono<ServerResponse> listar(ServerRequest req){
		return ServerResponse
				.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(service.listar(), Factura.class);
	}
	
	public Mono<ServerResponse> listarPorId(ServerRequest req){
		String id = req.pathVariable("id"); // capturo el id que viaja en el request
		
		return service.listarPorId(id) // Devuelve Mono<Factura>
				.flatMap(fac -> ServerResponse
							.ok()
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(fac))
						)
				.switchIfEmpty(ServerResponse.notFound().build()); //build: Cree la entidad de respuesta sin cuerpo.
	}
	
	
	public Mono<ServerResponse> registrar(ServerRequest req){
		Mono<Factura> monoFactura = req.bodyToMono(Factura.class); // se recupera el contenido que se envia como JSON a la peticion y se convierte a Mono
		
		return monoFactura
				.flatMap(validadorGeneral::validate)
				.flatMap(service::registrar) // fac -> service.registrar(fac)
				.flatMap(fac -> ServerResponse.created(URI.create(req.uri().toString().concat(fac.getId()))) // 201 siempre devuelve la url del recurso generado o bloque de localizacion;
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(fac))
				);
	}
	
	public Mono<ServerResponse> modificar(ServerRequest req){
		Mono<Factura> facturaBody = req.bodyToMono(Factura.class); // Json de plato que recibe el endpoint
		Mono<Factura> facturaBD = service.listarPorId(req.pathVariable("id")); // se consulta el id del plato, recibido por url 
		
		return facturaBD
				.zipWith(facturaBody, (fcBD, fcBody) -> {
					// Seteando Nueva info del plato
					fcBD.setId(req.pathVariable("id"));
					fcBD.setCliente(fcBody.getCliente());
					fcBD.setDescripcion(fcBody.getDescripcion());
					fcBD.setObservacion(fcBody.getObservacion());
					fcBD.setItems(fcBody.getItems());	
					return fcBD;
				})
				.flatMap(validadorGeneral::validate)
				.flatMap(service::modificar) // se envia el plato modificado al servicio, para guardarlo
				.flatMap(fac -> ServerResponse.ok() // se responde con un 200 ok
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(fac))  // se expone el plato modificado en el body de la respuesta
						)
				.switchIfEmpty(ServerResponse.notFound().build()); // en caso de no existir el id recibido; se ejecuta este bloque
	}
	
	public Mono<ServerResponse> eliminar(ServerRequest req){
		String id = req.pathVariable("id");
		
		return service.listarPorId(id) // Mono<Factura>
				.flatMap(fac -> service.eliminar(fac.getId())
						.then(ServerResponse.noContent().build()))
				.switchIfEmpty(ServerResponse.notFound().build());
	}

}
