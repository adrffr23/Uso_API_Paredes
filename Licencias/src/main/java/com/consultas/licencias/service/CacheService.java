package com.consultas.licencias.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.Map;
import java.util.List;

@Service
public class CacheService {

    private final RestTemplate restTemplate;

    @Value("${upstash.url}")
    private String url;

    @Value("${upstash.token}")
    private String token;

    public CacheService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    private Object ejecutar(List<String> comando) {

        HttpHeaders headers = new HttpHeaders();

        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<List<String>> request =
                new HttpEntity<>(comando, headers);

        Map<?, ?> respuesta = restTemplate.postForObject(
                url, request, Map.class);

        if (respuesta == null
                || respuesta.containsKey("error")
                || !respuesta.containsKey("result")) {

            throw new IllegalStateException(
                    "Respuesta incorrecta de Upstash");
        }

        return respuesta.get("result");
    }

    public void guardar(String clave, String valor) {

        Object resultado = ejecutar(List.of(
                "SET", clave, valor, "EX", "3600"
        ));

        if (!"OK".equals(resultado)) {
            throw new IllegalStateException(
                    "No se pudo guardar en cache");
        }
    }

    public String obtener(String clave) {

        Object resultado = ejecutar(List.of(
                "GET", clave
        ));

        return resultado == null
                ? null : resultado.toString();
    }
}