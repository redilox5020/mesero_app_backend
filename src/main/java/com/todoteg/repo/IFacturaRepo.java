package com.todoteg.repo;


import org.bson.types.ObjectId;

import com.todoteg.model.Factura;

import reactor.core.publisher.Flux;


public interface IFacturaRepo extends IGenericRepo<Factura, String>{

	Flux<Factura> findByCliente_Id(ObjectId clienteId);
}
