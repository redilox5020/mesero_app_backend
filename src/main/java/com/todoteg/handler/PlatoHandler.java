package com.todoteg.handler;

import static org.springframework.web.reactive.function.BodyInserters.fromValue;

import java.net.URI;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.todoteg.model.Plato;
import com.todoteg.service.IPlatoService;
import com.todoteg.validator.RequestValidator;

import reactor.core.publisher.Mono;

@Component
public class PlatoHandler {
	@Autowired
	private IPlatoService service;
	
	/*@Autowired
	private Validator validador;*/
	
	@Autowired
	private RequestValidator validadorGeneral;
	
	public Mono<ServerResponse> listar(ServerRequest req){
		return ServerResponse
				.ok()
				.contentType(MediaType.APPLICATION_JSON)
				.body(service.listar(), Plato.class);
	}
	
	
	public Mono<ServerResponse> listarPorId(ServerRequest req){
		String id = req.pathVariable("id"); // capturo el id que viaja en el request
		
		return service.listarPorId(id) // Devuelve Mono<Plato>
				.flatMap(p -> ServerResponse
							.ok()
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(p))
						)
				.switchIfEmpty(ServerResponse.notFound().build());
	}
	
	
	public Mono<ServerResponse> registrar(ServerRequest req){
		Mono<Plato> monoPlato = req.bodyToMono(Plato.class); // se recupera el contenido que se envia como JSON a la peticion y se convierte a Mono
		
		/*return monoPlato
				.flatMap(p -> {
					// Definicion Bloque de Errores
					// se pasa al constructor el objecto que se va analizar, y un apodo ha este objeto para que sea reconocido
					Errors errores = new BeanPropertyBindingResult(p, Plato.class.getName());
					validador.validate(p, errores);
					
					// Validamos si dentro del bloque de errores se encontro algun error
					if(errores.hasErrors()) {
						return Flux.fromIterable(errores.getFieldErrors()) // getFieldErrors -> devuelve lista de los campos con error
								// Por cada error se personaliza una clase que contenga el detalle del campo implicado y el mensaje relacionado
								.map(error -> new ValidacionDTO(error.getField(), error.getDefaultMessage())) // se genera una validacion por cada bloque de error
								.collectList() // Mono<List<ValidacionDTO>>
								.flatMap(listaErrores -> {
									return ServerResponse.badRequest()
											.contentType(MediaType.APPLICATION_JSON)
											.body(fromValue(listaErrores));
								});
					}else {
						return service.registrar(p)
								.flatMap(pdb -> ServerResponse
								.created(URI.create(req.uri().toString().concat(p.getId())))
								.contentType(MediaType.APPLICATION_JSON)
								.body(fromValue(pdb))
								);
					}
				});
		
		*/
		return monoPlato
				.flatMap(validadorGeneral::validate)
				.flatMap(service::registrar) // p -> service.registrar(p)
				.flatMap(p -> ServerResponse.created(URI.create(req.uri().toString().concat(p.getId()))) // 201 siempre devuelve la url del recurso generado o bloque de localizacion;
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(p))
				);

	}
	
	public Mono<ServerResponse> modificar(ServerRequest req){
		Mono<Plato> platoBody = req.bodyToMono(Plato.class); // Json de plato que recibe el endpoint
		Mono<Plato> platoBD = service.listarPorId(req.pathVariable("id")); // se consulta el id del plato, recibido por url 
		
		return platoBD
				.zipWith(platoBody, (plBD, plBody) -> {
					// Seteando Nueva info del plato
					plBD.setId(req.pathVariable("id"));
					plBD.setNombre(plBody.getNombre());
					plBD.setPrecio(plBody.getPrecio());
					plBD.setEstado(plBody.getEstado());
					return plBD;
				})
				.flatMap(validadorGeneral::validate)
				.flatMap(service::modificar) // se envia el plato modificado al servicio, para guardarlo
				.flatMap(p -> ServerResponse.ok() // se responde con un 200 ok
							.contentType(MediaType.APPLICATION_JSON)
							.body(fromValue(p))  // se expone el plato modificado en el body de la respuesta
						)
				.switchIfEmpty(ServerResponse.notFound().build()); // en caso de no existir el id recibido; se ejecuta este bloque
	}
	
	public Mono<ServerResponse> eliminar(ServerRequest req){
		String id = req.pathVariable("id");
		
		return service.listarPorId(id)
				.flatMap(p -> service.eliminar(p.getId())
						.then(ServerResponse.noContent().build()))
				.switchIfEmpty(ServerResponse.notFound().build());
	}
	
}
