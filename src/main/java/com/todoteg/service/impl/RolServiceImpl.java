package com.todoteg.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todoteg.model.Rol;
import com.todoteg.repo.IGenericRepo;
import com.todoteg.repo.IRolRepo;
import com.todoteg.service.IRolService;


@Service
public class RolServiceImpl extends CRUDImpl<Rol, String> implements IRolService {
	
	@Autowired
	private IRolRepo repo;

	@Override
	protected IGenericRepo<Rol, String> getRepo() {
		return repo;
	}


}
