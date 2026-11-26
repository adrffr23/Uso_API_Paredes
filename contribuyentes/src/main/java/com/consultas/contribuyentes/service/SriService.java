package com.consultas.contribuyentes.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class SriService {

    private final RestTemplate restTemplate;

    private final String URL_BASE =
            "https://srienlinea.sri.gob.ec/" +
                    "sri-catastro-sujeto-servicio-internet/" +
                    "rest/ConsolidadoContribuyente/";

    public SriService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Boolean existeRuc(String ruc) {

        String url = URL_BASE +
                "existePorNumeroRuc?numeroRuc=" + ruc;

        return restTemplate.getForObject(
                url, Boolean.class);
    }

    public List<?> obtenerContribuyente(String ruc) {

        String url = URL_BASE +
                "obtenerPorNumerosRuc?ruc=" + ruc;

        return restTemplate.getForObject(
                url, List.class);
    }

    public boolean esPersonaNatural(List<?> datos) {

        if (datos == null || datos.isEmpty()) {
            return false;
        }

        if (datos.get(0) instanceof Map<?, ?> persona) {

            return "PERSONA NATURAL".equalsIgnoreCase(
                    String.valueOf(
                            persona.get("tipoContribuyente")
                    )
            );
        }

        return false;
    }
}