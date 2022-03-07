package com.todoteg.controller;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.todoteg.model.Menu;
import com.todoteg.service.IMenuService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/menus") //Se expone en esta ruta
public class MenuController {

	@Autowired
	private IMenuService service; // se instancia el servicio para hacer uso de su metodo obtenerMenus
	
	//CONSULTAR DE ACUERDO AL ROL DEL USUARIO QUE INICIO, DEVOLVER SUS MENUS
	@GetMapping
	public Mono<ResponseEntity<Flux<Menu>>> listar(){
		// cuando se inicio sesion ya se hizo la generacion del token internamente en el backend, por tanto el contexto de spring save a quien pertenece el token
		return ReactiveSecurityContextHolder.getContext() // se entra al contexto de Spring
				.map(SecurityContext::getAuthentication) // dentro de ese contexto hay un bloque de autenticacion
				.map(Authentication::getAuthorities) 	// y dentro de ese bloque de autenticacion esta los roles del usuario logeado
				.map(roles -> {
					// la lista de objetos recibida se transforma a una simple cadena de texto por comas
					String rolesString = roles.stream().map(Object::toString).collect(Collectors.joining(",")); // "ADMIN,USER"
					String[] strings = rolesString.split(","); // A partir de la cadena generada anteriormente se genera una lista de strings
					System.out.println(strings[0]);
					service.obtenerMenus(strings).collectList().subscribe(list -> System.out.println(list));
					return service.obtenerMenus(strings); 
				})
				.flatMap(fxMenus -> {
					return Mono.just(ResponseEntity.ok()
							.contentType(MediaType.APPLICATION_JSON)
							.body(fxMenus));
				});
	}
}
