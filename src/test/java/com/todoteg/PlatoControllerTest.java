package com.todoteg;

import static org.mockito.ArgumentMatchers.any;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.WebProperties.Resources;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.todoteg.controller.PlatoController;
import com.todoteg.model.Plato;
import com.todoteg.repo.IPlatoRepo;
import com.todoteg.service.impl.PlatoServiceImpl;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@ExtendWith(SpringExtension.class)
@WebFluxTest(controllers = PlatoController.class) // indica que se va hacer una prueba para temas de programacion reactiva y se especifica que la prueba va a ser en controladores
@Import(PlatoServiceImpl.class) // Este controlador internamente necesita una instancia del servicio, por tanto este import se asocia a la dependencia de la primera anotacion
class PlatoControllerTest {

	/* se define un simulacion al repo que requiere el servicio antes importado;
	 * no se esta creando la instancia en si, mas bien se esta simulando, solo tengo acceso a las definiciones que tiene este objecto;
	 * por tanto debo indicarle de forma explicita cual es el resultado esperado sin afectar BD 
	 */
	@MockBean
	private IPlatoRepo repo;
	
	// se simula esta instancia necesaria desde spring boot 2.6
	@MockBean
	private Resources resources;
	
	/* se tiene que invocar un peticion http para simular el resultado de una operacion; 
	para esto se trae una instancia real de una clase que permite hacer peticiones en el lado backend
	*/
	@Autowired
	private WebTestClient client; // en clase comun de desarrolo WebClient como el fin de esta clase es testear se agrega Test en medio
	
	@Test
	void listarText() {
		// PASO 1 -> Definir Entradas
		Plato plato = new Plato();
		plato.setId("1");
		plato.setNombre("pizza");
		plato.setPrecio(25.50);
		plato.setEstado(true);
		
		List<Plato> list = new ArrayList<>(); // Lista simulacion del resultado del metodo plato
		list.add(plato);
		
		// PASO 2 -> Suponer Respuestas
		
		/* Se simula la respuesta interna que tiene el service
		 * dentro de when se debe colocar el metodo que vas a simular
		 * 
		 * cuando se invoca el servicio internamente se esta llamando 
		 * el metodo findAll() y como no se tiene instancia real  
		 * lo que se va hacer es retornar una simulacion de respuesta
		 * de lo contrario sera Nulo
		 */
		Mockito.when(repo.findAll()).thenReturn(Flux.fromIterable(list));
		
		// PASO 3 -> Contrastar esas respuestas
		
		/* es importante aclarar que se contrasta contra el codigo, no se esta realmente ejecutando el resultado 
		 * esperado al invocar platos, por tanto se contrasta el codigo que hay interno en esta definicion 
		 *
		 * en las pruebas ya se conoce los valores de entrada y de salida
		 */
		client.get()
		.uri("/platos")
		.accept(MediaType.APPLICATION_JSON)
		.exchange() 											// Con este metodo podemos contrastar con los resultados que el servicio deberia de devolver
		.expectStatus().isOk() 									// En la peticion GET me deberia de devolver un status 200
		.expectHeader().contentType(MediaType.APPLICATION_JSON) // Expecificamos el tipo de respuesta esperado
		.expectBodyList(Plato.class)							// se espera un retorno relacionado a la estructura de  Platos
		.hasSize(1); 											// para saber si se tienen 1 elemento como respuesta
	}
	
	@Test
	void registrarTest() {
		// PASO 1 -> Definir Entradas
		Plato plato = new Plato();
		plato.setId("1");
		plato.setNombre("pizza");
		plato.setPrecio(25.50);
		plato.setEstado(true);
		
		// PASO 2 -> Suponer Respuestas
		
		// Se simula la accion de guardar 
		// any - > simula cualquier instancia de lo que requiere el metodo save, esto por un tema de reutilizar el codigo
		Mockito.when(repo.save(any())).thenReturn(Mono.just(plato));
		
		// PASO 3 -> Contrastar esas respuestas
		client.post()
		.uri("/platos")
		.body(Mono.just(plato), Plato.class) 					// Se pasa el objecto esperado y su estructura
		.accept(MediaType.APPLICATION_JSON) 					// El servicio espera JSON
		.exchange() 											// Contrastamos las salidas
		.expectStatus().isCreated() 							// Se espera un status code 201
		.expectHeader().contentType(MediaType.APPLICATION_JSON) // Devuelve JSON
		.expectBody() 											// Se verifica si es que el body respecta los siguientes criterios:
		.jsonPath("$.nombre").isNotEmpty() 						// que el nombre no esta vacio
		.jsonPath("$.precio").isNumber();						// y el precio sea un numero
		
	}
	
	@Test
	void modificarTest() {
		// PASO 1 -> Definir Entradas
		Plato plato = new Plato();
		plato.setId("1");
		plato.setNombre("pizza");
		plato.setPrecio(25.50);
		plato.setEstado(true);
		
		// PASO 2 -> Suponer Respuestas
		
		// se hacen las simulaciones de las situaciones que presenta el metodo a invocar
		Mockito.when(repo.findById("1")).thenReturn(Mono.just(plato)); 	// primero se simula la accion de buscar
		Mockito.when(repo.save(any())).thenReturn(Mono.just(plato));  	// y por consecuente luego se simula la accion de guardar
		
		// PASO 3 -> Contrastar esas respuestas
		client.put()
		.uri("/platos" + plato.getId())
		.body(Mono.just(plato), Plato.class)
		.accept(MediaType.APPLICATION_JSON)
		.exchange()
		.expectStatus().isOk()
		.expectHeader().contentType(MediaType.APPLICATION_JSON)
		.expectBody()
		.jsonPath("$.nombre").isNotEmpty()
		.jsonPath("$.precio").isNumber();
		
	}
	
	@Test
	void eliminarTest() {
		// PASO 1 -> Definir Entradas
		Plato plato = new Plato();
		plato.setId("1");
		
		// PASO 2 -> Suponer Respuestas
		Mockito.when(repo.findById("1")).thenReturn(Mono.just(plato));
		Mockito.when(repo.deleteById("1")).thenReturn(Mono.empty());
		
		// PASO 3 -> Contrastar esas respuestas
		client.delete()
		.uri("/platos" + plato.getId())
		.exchange()
		.expectStatus().isNoContent();
		
	}

}
