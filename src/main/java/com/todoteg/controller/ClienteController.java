package com.todoteg.controller;

import static org.springframework.hateoas.server.reactive.WebFluxLinkBuilder.linkTo;
import static org.springframework.hateoas.server.reactive.WebFluxLinkBuilder.methodOn;
import static reactor.function.TupleUtils.function;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.util.Map;

import javax.validation.Valid;

import org.cloudinary.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.Links;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.todoteg.model.Cliente;
import com.todoteg.pagination.PageSupport;
import com.todoteg.service.IClienteService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/clientes") // para establecer una direccion en particular
public class ClienteController {
	
	@Autowired
	private IClienteService service;
	
	// ResponseEntity: Clase que me permite extender funcionalidades sobre la peticion http, controlar el status code.
	@GetMapping
	public Mono<ResponseEntity<Flux<Cliente>>> Listar(){
		Flux<Cliente> fxClientes = service.listar();
		return Mono.just(ResponseEntity
				.ok() //200
				.contentType(MediaType.APPLICATION_JSON)
				.body(fxClientes));
	}
	
	@GetMapping("/{id}")
	public Mono<ResponseEntity<Cliente>> ListarPorId(@PathVariable("id") String id){
		return service.listarPorId(id) // Hasta Aqui esto devuelve un Mono<Cliente>
				.map(cl -> ResponseEntity
						.ok()
						.contentType(MediaType.APPLICATION_JSON)
						.body(cl))
				.defaultIfEmpty(ResponseEntity.notFound().build()); //build: Cree la entidad de respuesta sin cuerpo.
	}
	
	// @Valid anotacion necesaria para que se respete el uso de los java validation constrain
	@PostMapping 
	public Mono<ResponseEntity<Cliente>> registrar(@Valid @RequestBody Cliente cliente, final ServerHttpRequest req){
		return service.registrar(cliente) // Mono<Cliente>
				.map(cl -> ResponseEntity
							.created(URI.create(req.getURI().toString().concat("/").concat(cl.getId()))) // se obtiene url dinamica del recurso
							.contentType(MediaType.APPLICATION_JSON)
							.body(cl));
	}
	
	@PutMapping("/{id}")
	public Mono<ResponseEntity<Cliente>> modificar(@Valid @PathVariable("id") String id, @RequestBody Cliente cliente){
		Mono<Cliente> clienteBody = Mono.just(cliente);
		Mono<Cliente> clienteDB = service.listarPorId(id);
				
		return clienteDB
				.zipWith(clienteBody, (bd, body) -> {
					bd.setId(id);
					bd.setNombres(body.getNombres());
					bd.setApellidos(body.getApellidos());
					bd.setFechaNac(body.getFechaNac());
					bd.setUrlFoto(body.getUrlFoto());	
					return bd; // Cliente Modificado
				})
				.flatMap(service::modificar)//Mono<Cliente>
				.map(cl -> ResponseEntity
							.ok()
							.contentType(MediaType.APPLICATION_JSON)
							.body(cl))
				.defaultIfEmpty(new ResponseEntity<Cliente>(HttpStatus.NOT_FOUND));
	}
	
	@DeleteMapping("/{id}")
	public Mono<ResponseEntity<Void>> eliminar(@PathVariable String id){
		return service.listarPorId(id)
			.flatMap(cl -> {
				return service.eliminar(cl.getId())// devuelve Mono<Void>
						//.then(Mono.just(new ResponseEntity<Void>(HttpStatus.NO_CONTENT)));
						.thenReturn(new ResponseEntity<Void>(HttpStatus.NO_CONTENT)); // Espera a la resolucion del flujo anterior y luego emite el valor proporcionado
			})
			.defaultIfEmpty(new ResponseEntity<Void>(HttpStatus.NOT_FOUND));
		
	}
	
	// HATEOAS: Conciste en agregar a la respuesta del servicio informacion complementaria 
	// de un recurso como el endpoint donde consultarlo independiente
	
	//private Cliente platoHateoas; 
	
	@GetMapping("/hateoas/{id}")
	public Mono<EntityModel<Cliente>> listarHateoasPorId(@PathVariable("id") String id){
		// Se crea el link a partir del url de la clase asociada concatenado al metodo de interes
		// quiero generar un link a partir del metodo que se encuentra en plato controller y ese metodo se va ha llamar listarporid 
		// un dato importante. no es que estemos ejecutando el metodo listarPorId() lo que se hace es extraer la url de estos metodos
		Mono<Link> link1 = linkTo(methodOn(ClienteController.class).ListarPorId(id)).withSelfRel().toMono();
		Mono<Link> link2 = linkTo(methodOn(ClienteController.class).ListarPorId(id)).withSelfRel().toMono();
		
		// PRACTICA NO RECOMENDADA
		/*return service.listarPorId(id) // devuelve Mono<Cliente>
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
	public Mono<ResponseEntity<PageSupport<Cliente>>> listarPageable(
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
	
	@PostMapping("/v1/subir/{id}")
	public Mono<ResponseEntity<Cliente>> subirV1(@PathVariable("id") String id, @RequestPart FilePart file) throws IOException {
		
		// Se genera una instancia de cloudinary
		Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
				"cloud_name", "dqxq7tupx",
				"api_key", "766931669467673",
				"api_secret","RgPWDVJJHRln7SfqQy0guySl_YA"));
		
		File f = Files.createTempFile("temp", file.filename()).toFile();
		
		return file.transferTo(f)
				.then(service.listarPorId(id) // Devuelve Info Cliente
						.flatMap(c -> {
							Map response;
							// cloudinary en su metodo upload espera que pueda devolver una excepcion, debido a que esta liberia no cuenta con soporte reactivo entonces va ha exigir que se trabaje con try-catch
							// proceso bloqueante
							try {
								response = cloudinary.uploader().upload(f, ObjectUtils.asMap("resource_type", "auto")); // se envia el archivo y el tipo de archivo -> auto: indica automaticamente la extension del archivo, raw -> cualquier tipo de dato, image
								
								// cloudinary devuelve un response y a traves de metodos que este mismo dispone se obtiene la url
								JSONObject json = new JSONObject(response); 
								String url = json.getString("url");
								
								c.setUrlFoto(url);
							} catch (IOException e){
								e.printStackTrace();
							}
							return service.modificar(c).thenReturn(ResponseEntity.ok().body(c)); // se llama el servicio para la moodificacion y con el thenReturn se espera la respuesta del flujo para etiquetarlo como peticion exitosa
						})
						.defaultIfEmpty(ResponseEntity.notFound().build())
						); // Me asegura que se va ejecutar al final de la resolucion del flujo, solo aqui es cuando estamos seguros de que se hizo la transferencia a la carpeta en memoria
	}
	
	@PostMapping("/v2/subir/{id}")
	public Mono<ResponseEntity<Cliente>> subirV2(@PathVariable String id, @RequestPart FilePart file) {
		
		Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
				"cloud_name", "dqxq7tupx",
				"api_key", "766931669467673",
				"api_secret", "RgPWDVJJHRln7SfqQy0guySl_YA"));
		
		return service.listarPorId(id)					
				.flatMap(c -> {
					try {
						File f = Files.createTempFile("temp", file.filename()).toFile();
						file.transferTo(f).block(); // Block forza a que termine este proceso para continuar con las lineas concecuentes
						
						Map response= cloudinary.uploader().upload(f, ObjectUtils.asMap("resource_type", "auto"));
						JSONObject json = new JSONObject(response);
						String url = json.getString("url");
						
						c.setUrlFoto(url);
						return service.modificar(c).thenReturn(ResponseEntity.ok().body(c));
					}catch(Exception e) {
						System.out.println(e.getMessage());
					}	
					return Mono.just(ResponseEntity.ok().body(c));
				})
				.defaultIfEmpty(ResponseEntity.notFound().build());
	
	}
	
}


