package com.todoteg.service;

import com.todoteg.model.Factura;

import reactor.core.publisher.Mono;

public interface IFacturaService extends ICRUD<Factura, String>{
	
	Mono<byte[]> generarReporte(String idFactura); //byte Tipico dato para exponer recursos multimedia
}
