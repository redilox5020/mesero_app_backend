package com.todoteg.service;

import org.springframework.data.domain.Pageable;

import com.todoteg.pagination.PageSupport;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ICRUD<T, ID> { // se definen genericos T de Tipo, ID Identificador
	Mono<T> registrar(T t);
	Mono<T> modificar(T t);
	Flux<T> listar();
	Mono<T> listarPorId(ID id);
	Mono<Void> eliminar(ID id);
	Mono<PageSupport<T>> listarPage(Pageable page);
}
