package com.todoteg.controller;

import java.time.Duration;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.todoteg.model.Plato;

import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/backpressure")
public class BackPressureController {

	@GetMapping(path = "/stream", produces = "application/json")
	public Flux<Plato> stream(){
		return Flux.interval(Duration.ofMillis(100))
				.map(t -> new Plato("1", "ARROZ", 20.0, true));
	}
	
	//JSON
	//[{},{},{},{},{},{},{},{}] //JSON.parse
	
	//STREAM+JSON
	//{}{}{}{}{}{}{}
	
	
	@GetMapping(path = "/noStream", produces = "application/stream+json")
	public Flux<Plato> noStream(){
		return Flux.interval(Duration.ofMillis(100))
				.map(t -> new Plato("1", "ARROZ", 20.0, true));
	}
	

	@GetMapping(path = "/noStreamFinito", produces = "application/json")
	public Flux<Plato> fluxFinitonoStream() {
	    return Flux.range(0, 5000)
	             .map(t -> new Plato("1", "ARROZ", 20.0, true));
	}
	
	
	@GetMapping(path = "/streamFinito", produces = "application/stream+json")
	public Flux<Plato> fluxFinitoStream() {
	    return Flux.range(0, 5000)
	             .map(t -> new Plato("1", "ARROZ", 20.0, true));
	}
	
	@GetMapping("/buffer")
	public Flux<Integer> probarContrapresion(){
		return Flux.range(1, 100)
				.log()
				.limitRate(10,5)
				.delayElements(Duration.ofMillis(1));
	}
}
