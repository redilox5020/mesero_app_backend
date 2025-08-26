package com.todoteg.service;

import org.bson.types.ObjectId;

import com.todoteg.model.Factura;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IFacturaService extends ICRUD<Factura, String>{
	
	Mono<byte[]> generarReporte(String idFactura); //byte Tipico dato para exponer recursos multimedia
	
	Flux<Factura> BuscarPorCliente(ObjectId id);
}
