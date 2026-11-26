package com.consultas.licencias.controller;

import com.consultas.licencias.service.CacheService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
@RequestMapping("/api/redis")
public class RedisController {

    private final CacheService cacheService;

    public RedisController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @GetMapping("/prueba")
    public ResponseEntity<?> probarConexion() {

        try {

            cacheService.guardar(
                    "prueba",
                    "Upstash conectado correctamente"
            );

            String resultado =
                    cacheService.obtener("prueba");

            if (resultado == null) {
                return ResponseEntity.status(502)
                        .body("No se recupero el dato");
            }

            return ResponseEntity.ok(Map.of(
                    "estado", "Conectado",
                    "proveedor", "Upstash Redis",
                    "mensaje", resultado
            ));

        } catch (Exception e) {

            return ResponseEntity.status(503)
                    .body("Error Upstash: "
                            + e.getClass().getSimpleName());
        }
    }
}