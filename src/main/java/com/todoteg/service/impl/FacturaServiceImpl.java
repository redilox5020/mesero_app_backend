package com.todoteg.service.impl;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.todoteg.model.Factura;
import com.todoteg.repo.IClienteRepo;
import com.todoteg.repo.IFacturaRepo;
import com.todoteg.repo.IGenericRepo;
import com.todoteg.repo.IPlatoRepo;
import com.todoteg.service.IFacturaService;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@Service
public class FacturaServiceImpl extends CRUDImpl<Factura, String> implements IFacturaService {
	
	@Autowired
	private IFacturaRepo repo;
	
	@Autowired
	private IClienteRepo clienteRepo;
	
	@Autowired
	private IPlatoRepo platoRepo;

	@Override
	protected IGenericRepo<Factura, String> getRepo() {
		return repo;
	}

	@Override
	public Mono<byte[]> generarReporte(String idFactura) {
		return repo.findById(idFactura) // Mono<Factura>
				// Obteniendo Cliente
				.flatMap(f -> {
					return Mono.just(f)
							.zipWith(clienteRepo.findById(f.getCliente().getId()), (fa, cl) -> {
								fa.setCliente(cl); // Se repobla el cliente con la info completa, producto de la consulta 
								return fa;
							});
				})
				//Obteniendo cada Plato
				.flatMap(f -> {
					// se necesita iterar por cuantas veces items existan; por tanto el uso del flux es crucial ante un clasico for
					return Flux.fromIterable(f.getItems())
							// por cada item se va a realizar un proceso
							.flatMap(it -> {
								return platoRepo.findById(it.getPlato().getId()) // devuelve Mono<Plato>
										// se transforma el elemento interno del Mono
										.map(p -> {
											it.setPlato(p);
											return it;
										});
							}).collectList().flatMap(List -> {
								//Seteando la nueva lista a factura
								f.setItems(List);
								return Mono.just(f); // Factura con todos los campos expuestos
							});
				})
				.map(f -> {
					InputStream stream;
					try {
						Map<String, Object> parametros = new HashMap<String, Object>();
						
						parametros.put("txt_cliente", f.getCliente().getNombres() + " " + f.getCliente().getApellidos());
						
						// Proceso de compilacion del archivo jrxml
						stream = getClass().getResourceAsStream("/reporte.jrxml");
						JasperReport report = JasperCompileManager.compileReport(stream);
						JasperPrint print = JasperFillManager.fillReport(report, parametros, new JRBeanCollectionDataSource(f.getItems()));// llenamos el reporte
						
						return JasperExportManager.exportReportToPdf(print);
					}catch(Exception e) {
						e.printStackTrace();
					}
					return new byte[0];
				});
	}

	@Override
	public Flux<Factura> BuscarPorCliente(ObjectId id) {
		// TODO Auto-generated method stub
		return repo.findByCliente_Id(id);
	}


}
