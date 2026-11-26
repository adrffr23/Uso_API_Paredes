package com.consultas.licencias.controller;

import com.consultas.licencias.service.LicenciaService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cache")
@CrossOrigin(origins = "http://localhost:4200")
public class CacheController {

    private final LicenciaService licenciaService;

    public CacheController(LicenciaService licenciaService) {
        this.licenciaService = licenciaService;
    }

    @GetMapping("/consulta")
    public Map<String, Object> consultar() {

        return licenciaService.consultarPrueba();
    }
}