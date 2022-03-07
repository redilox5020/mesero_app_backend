package com.todoteg.repo;


import org.springframework.data.mongodb.repository.Query;

import com.todoteg.model.Menu;

import reactor.core.publisher.Flux;


public interface IMenuRepo extends IGenericRepo<Menu, String>{

	/* Desde el documento menus voy a buscar en el campo roles lo que este como parametro expresado aqui;
	 * "{'roles': {?0}}" con este query seria suficiente si la entrada se tratase de un valor simple,
	 * pero como lo que recibo es un arreglo no puedo igualarlo a este valor;
	 * por tanto hay que agregar una expresion adicional; "{'roles': { $in: ?0}}" con esto se especifica 
	 * que se quiere buscar dentro de los roles, todos lo que se encuentren en el arreglo que estoy enviando */
	
	// ?0 da entender que es el primer parametro del metodo
	// $in es para buscar dentro de un arreglo
	@Query("{'roles':  { $in: ?0 }}")
	Flux<Menu> obtenerMenus(String[] roles);
}
