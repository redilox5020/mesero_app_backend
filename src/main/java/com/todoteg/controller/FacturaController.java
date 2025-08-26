package com.todoteg.controller;

import static org.springframework.hateoas.server.reactive.WebFluxLinkBuilder.linkTo;
import static org.springframework.hateoas.server.reactive.WebFluxLinkBuilder.methodOn;
import static reactor.function.TupleUtils.function;

import java.net.URI;

import javax.validation.Valid;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.Links;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.todoteg.dto.BuscarFacturaRequest;
import com.todoteg.model.Factura;
import com.todoteg.pagination.PageSupport;
import com.todoteg.service.IFacturaService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/facturas") // para establecer una direccion en particular
public class FacturaController {
	
	@Autowired
	private IFacturaService service;
	
	// ResponseEntity: Clase que me permite extender funcionalidades sobre la peticion http, controlar el status code.
	@GetMapping
	public Mono<ResponseEntity<Flux<Factura>>> Listar(){
		Flux<Factura> fxPlatos = service.listar();
		return Mono.just(ResponseEntity
				.ok() //200
				.contentType(MediaType.APPLICATION_JSON)
				.body(fxPlatos));
	}
	
	@PostMapping("/buscar")
	public Mono<ResponseEntity<Flux<Factura>>> listarPorCliente(@RequestBody BuscarFacturaRequest request ){
		ObjectId clienteId = new ObjectId(request.getIdCliente());
		Flux<Factura> fxFactura = service.BuscarPorCliente(clienteId);
		
		return Mono.just(ResponseEntity.ok()
								.contentType(MediaType.APPLICATION_JSON)
								.body(fxFactura));
	}
	
	@GetMapping("/{id}")
	public Mono<ResponseEntity<Factura>> ListarPorId(@PathVariable("id") String id){
		return service.listarPorId(id) // Hasta Aqui esto devuelve un Mono<Factura>
				.map(p -> ResponseEntity
						.ok()
						.contentType(MediaType.APPLICATION_JSON)
						.body(p))
				.defaultIfEmpty(ResponseEntity.notFound().build()); //build: Cree la entidad de respuesta sin cuerpo.
	}
	
	// @Valid anotacion necesaria para que se respete el uso de los java validation constrain
	@PostMapping 
	public Mono<ResponseEntity<Factura>> registrar(@Valid @RequestBody Factura factura, final ServerHttpRequest req){
		return service.registrar(factura) // Mono<Factura>
				.map(pl -> ResponseEntity
							.created(URI.create(req.getURI().toString().concat("/").concat(pl.getId()))) // se obtiene url dinamica del recurso
							.contentType(MediaType.APPLICATION_JSON)
							.body(pl));
	}
	
	@PutMapping("/{id}")
	public Mono<ResponseEntity<Factura>> modificar(@Valid @PathVariable("id") String id, @RequestBody Factura factura){
		Mono<Factura> platoBody = Mono.just(factura);
		Mono<Factura> platoDB = service.listarPorId(id);
				
		return platoDB
				.zipWith(platoBody, (bd, f) -> {
					bd.setId(id);
					bd.setCliente(f.getCliente());
					bd.setDescripcion(f.getDescripcion());
					bd.setObservacion(f.getObservacion());
					bd.setItems(f.getItems());	
					return bd;
				})
				.flatMap(service::modificar)//Mono<Factura>
				.map(pl -> ResponseEntity
							.ok()
							.contentType(MediaType.APPLICATION_JSON)
							.body(pl))
				.defaultIfEmpty(new ResponseEntity<Factura>(HttpStatus.NOT_FOUND));
	}
	
	@DeleteMapping("/{id}")
	public Mono<ResponseEntity<Void>> eliminar(@PathVariable String id){
		return service.listarPorId(id)
			.flatMap(p -> {
				return service.eliminar(p.getId())// devuelve Mono<Void>
						//.then(Mono.just(new ResponseEntity<Void>(HttpStatus.NO_CONTENT)));
						.thenReturn(new ResponseEntity<Void>(HttpStatus.NO_CONTENT));
			})
			.defaultIfEmpty(new ResponseEntity<Void>(HttpStatus.NOT_FOUND));
		
	}
	
	// HATEOAS: Conciste en agregar a la respuesta del servicio informacion complementaria 
	// de un recurso como el endpoint donde consultarlo independiente
	
	//private Factura platoHateoas; 
	
	@GetMapping("/hateoas/{id}")
	public Mono<EntityModel<Factura>> listarHateoasPorId(@PathVariable("id") String id){
		// Se crea el link a partir del url de la clase asociada concatenado al metodo de interes
		// quiero generar un link a partir del metodo que se encuentra en plato controller y ese metodo se va ha llamar listarporid 
		// un dato importante. no es que estemos ejecutando el metodo listarPorId() lo que se hace es extraer la url de estos metodos
		Mono<Link> link1 = linkTo(methodOn(FacturaController.class).ListarPorId(id)).withSelfRel().toMono();
		Mono<Link> link2 = linkTo(methodOn(FacturaController.class).ListarPorId(id)).withSelfRel().toMono();
		
		// PRACTICA NO RECOMENDADA
		/*return service.listarPorId(id) // devuelve Mono<Factura>
				.flatMap(p -> {
					platoHateoas = p; // se le asigna el plato resultante a la variable global
					return link1;	  // retorna el flujo mono<Link>
				})
				.map(lk -> EntityModel.of(platoHateoas, lk)); // Transformo el link resultante de la operacion anterior a la salida que pide el servicio
				// EntityModel.of() es un metodo de instanciacion y espera el contenido a mostra junto con el link generado
		}*/
		
		//block: este operador permite extraer el contenido como una subscripcion inmediata pero genera un proceso bloqueante
		/*return service.listarPorId(id)
				.map(p -> EntityModel.of(p))
				.map(e -> e.add(link1.block()))
				.flatMap(pl -> Mono.just(pl));
		*/
		// PRACTICA INTERMEDIA
		/*return service.listarPorId(id)
				.flatMap(p -> {
					return link1.map(lk -> EntityModel.of(p, lk));
				});
		*/
		// PRACTICA IDEAL
		/*return service.listarPorId(id)
				.zipWith(link1, (p, lk) -> EntityModel.of(p, lk));
		*/
		// En caso de agregar mas de 1 link 
		return link1
				.zipWith(link2)
				.map(function((lk1, lk2) -> Links.of(lk1,lk2)))
				.zipWith(service.listarPorId(id), (lk, p) -> EntityModel.of(p, lk));
	}
	
	@GetMapping("/pageable")
	public Mono<ResponseEntity<PageSupport<Factura>>> listarPageable(
			@RequestParam(name = "page", defaultValue = "0") int page,
			@RequestParam(name = "size", defaultValue = "5") int size
			){
		
		Pageable pageRequest = PageRequest.of(page, size);
		
		return service.listarPage(pageRequest)
				.map(pag -> ResponseEntity.ok()
						.contentType(MediaType.APPLICATION_JSON)
						.body(pag))
				.defaultIfEmpty(ResponseEntity.noContent().build());
	}
	
	@GetMapping("/generarReporte/{id}")
	public Mono<ResponseEntity<byte[]>> generarReporte(@PathVariable("id") String id){		
		
		Mono<byte[]> monoReporte = service.generarReporte(id); 		
	
		return monoReporte
				.map(bytes -> ResponseEntity.ok()
						.contentType(MediaType.APPLICATION_PDF) //APPLICATION_PDF
						.body(bytes)
				).defaultIfEmpty(new ResponseEntity<byte[]>(HttpStatus.NO_CONTENT));
	}
}


