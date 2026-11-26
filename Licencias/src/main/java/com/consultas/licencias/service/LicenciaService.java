package com.consultas.licencias.service;

import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class LicenciaService {

    private final CacheService cacheService;

    public LicenciaService(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    public void guardarConsulta(String idConsulta, String datos) {

        cacheService.guardar(
                "amt:importado:" + idConsulta, datos);
    }

    public String consultarCache(String idConsulta) {

        return cacheService.obtener(
                "amt:importado:" + idConsulta);
    }

    public Map<String, Object> consultarPrueba() {

        String clave = "demo:transito:001";

        String datos = cacheService.obtener(clave);

        if (datos != null) {
            return Map.of(
                    "modo", "PRUEBA",
                    "fuente", "CACHE",
                    "datos", datos
            );
        }

        String respuesta = "Datos ficticios de transito";

        cacheService.guardar(clave, respuesta);

        return Map.of(
                "modo", "PRUEBA",
                "fuente", "SIMULACION",
                "datos", respuesta
        );
    }
}