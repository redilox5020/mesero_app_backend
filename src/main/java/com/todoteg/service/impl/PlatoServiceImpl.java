package com.todoteg.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todoteg.model.Plato;
import com.todoteg.repo.IGenericRepo;
import com.todoteg.repo.IPlatoRepo;
import com.todoteg.service.IPlatoService;


@Service
public class PlatoServiceImpl extends CRUDImpl<Plato, String> implements IPlatoService {
	
	@Autowired
	private IPlatoRepo repo;

	@Override
	protected IGenericRepo<Plato, String> getRepo() {
		return repo;
	}


}
