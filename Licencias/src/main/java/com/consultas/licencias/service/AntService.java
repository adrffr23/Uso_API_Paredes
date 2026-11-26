package com.consultas.licencias.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AntService {

    private final RestTemplate restTemplate;

    private final String URL_ANT =
            "https://consultaweb.ant.gob.ec/" +
                    "PortalWEB/paginas/clientes/" +
                    "clp_grid_citaciones.jsp" +
                    "?ps_tipo_identificacion=CED" +
                    "&ps_identificacion={cedula}" +
                    "&ps_placa=";

    public AntService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String consultarAnt(String cedula) {

        return restTemplate.getForObject(
                URL_ANT, String.class, cedula);
    }
}