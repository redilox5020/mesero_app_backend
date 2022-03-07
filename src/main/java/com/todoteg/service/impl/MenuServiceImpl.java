package com.todoteg.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todoteg.model.Menu;
import com.todoteg.repo.IGenericRepo;
import com.todoteg.repo.IMenuRepo;
import com.todoteg.service.IMenuService;

import reactor.core.publisher.Flux;


@Service
public class MenuServiceImpl extends CRUDImpl<Menu, String> implements IMenuService {
	
	@Autowired
	private IMenuRepo repo;

	@Override
	protected IGenericRepo<Menu, String> getRepo() {
		return repo;
	}

	@Override
	public Flux<Menu> obtenerMenus(String[] roles) {
		return repo.obtenerMenus(roles);
	}


}
