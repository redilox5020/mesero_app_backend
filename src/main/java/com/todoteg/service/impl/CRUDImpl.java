package com.todoteg.service.impl;

import java.util.stream.Collectors;

import org.springframework.data.domain.Pageable;

import com.todoteg.pagination.PageSupport;
import com.todoteg.repo.IGenericRepo;
import com.todoteg.service.ICRUD;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public abstract class CRUDImpl<T,ID> implements ICRUD<T,ID> {
	
	protected abstract IGenericRepo<T,ID> getRepo();

	@Override
	public Mono<T> registrar(T t) {
		return getRepo().save(t);
	}

	@Override
	public Mono<T> modificar(T t) {
		return getRepo().save(t); 
	}

	@Override
	public Flux<T> listar() {
		return getRepo().findAll();
	}

	@Override
	public Mono<T> listarPorId(ID id) {
		return getRepo().findById(id);
	}

	@Override
	public Mono<Void> eliminar(ID id) {
		return getRepo().deleteById(id);
	}

	public Mono<PageSupport<T>> listarPage(Pageable page){
		return getRepo().findAll() //Flux<T>
				.collectList() // Mono<List<T>
				.map(list -> new PageSupport<>(
						list
						.stream()
						.skip(page.getPageNumber() * page.getPageSize()) // pagina actual * numero de elementos por pagina -> skip(): del inicio de la lista ignora el numero de elementos que se indiquen
						.limit(page.getPageSize()) // limit: del inicio de lista resultante en el operador anterior toma el numero de elementos que indiques
						.collect(Collectors.toList()),
						page.getPageNumber(), page.getPageSize(), list.size()
						)
					);
	}
}
