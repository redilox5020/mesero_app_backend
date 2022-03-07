package com.todoteg.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todoteg.model.Cliente;
import com.todoteg.repo.IClienteRepo;
import com.todoteg.repo.IGenericRepo;
import com.todoteg.service.IClienteService;


@Service
public class ClienteServiceImpl extends CRUDImpl<Cliente, String> implements IClienteService {
	
	@Autowired
	private IClienteRepo repo;

	@Override
	protected IGenericRepo<Cliente, String> getRepo() {
		return repo;
	}


}
