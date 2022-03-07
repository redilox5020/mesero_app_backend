package com.todoteg.service;

import com.todoteg.model.Menu;

import reactor.core.publisher.Flux;

public interface IMenuService extends ICRUD<Menu, String>{

	Flux<Menu> obtenerMenus(String[] rol);
}
