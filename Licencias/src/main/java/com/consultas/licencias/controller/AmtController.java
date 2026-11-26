package com.consultas.licencias.controller;

import com.consultas.licencias.service.AmtService;
import com.consultas.licencias.service.LicenciaService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/amt")
@CrossOrigin(origins = "http://localhost:4200")
public class AmtController {

    private final AmtService amtService;
    private final LicenciaService licenciaService;

    public AmtController(
            AmtService amtService,
            LicenciaService licenciaService) {

        this.amtService = amtService;
        this.licenciaService = licenciaService;
    }

    @PostMapping("/procesar")
    public ResponseEntity<?> procesar(
            @RequestBody String respuesta) {

        try {

            String idConsulta =
                    UUID.randomUUID().toString();

            if (respuesta.isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Respuesta vacia");
            }

            licenciaService.guardarConsulta(
                    idConsulta, respuesta);

            return ResponseEntity.ok(Map.of(
                    "fuente", "IMPORTACION_MANUAL",
                    "idConsulta", idConsulta,
                    "cache", "GUARDADO",
                    "datos", respuesta
            ));

        } catch (Exception e) {

            return ResponseEntity.status(503)
                    .body("Error al guardar consulta");
        }
    }

    @GetMapping("/consulta/{idConsulta}")
    public ResponseEntity<?> consultar(
            @PathVariable String idConsulta) {

        try {

            String datos =
                    licenciaService.consultarCache(idConsulta);

            if (datos == null) {

                return ResponseEntity.status(404)
                        .body("No existe informacion en cache");
            }

            return ResponseEntity.ok()
                    .header("X-Fuente", "CACHE")
                    .contentType(
                            org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(datos);

        } catch (Exception e) {

            return ResponseEntity.status(503)
                    .body("Error al recuperar consulta");
        }
    }
}