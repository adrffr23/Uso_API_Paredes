package com.consultas.contribuyentes.controller;

import com.consultas.contribuyentes.service.SriService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contribuyentes")
@CrossOrigin(origins = "http://localhost:4200")
public class ContribuyenteController {

    private final SriService sriService;

    public ContribuyenteController(SriService sriService) {
        this.sriService = sriService;
    }

    @GetMapping("/existe/{ruc}")
    public ResponseEntity<?> verificarRuc(
            @PathVariable String ruc) {

        if (!ruc.matches("\\d{13}")) {
            return ResponseEntity.badRequest()
                    .body("El RUC debe tener 13 digitos");
        }

        try {
            return ResponseEntity.ok(
                    sriService.existeRuc(ruc));

        } catch (RestClientException e) {

            return ResponseEntity.status(503)
                    .body("Servicio SRI no disponible");
        }
    }

    @GetMapping("/datos/{ruc}")
    public ResponseEntity<?> obtenerDatos(
            @PathVariable String ruc) {

        if (!ruc.matches("\\d{13}")) {

            return ResponseEntity.badRequest()
                    .body("RUC invalido");
        }

        try {

            if (!Boolean.TRUE.equals(
                    sriService.existeRuc(ruc))) {

                return ResponseEntity.status(404)
                        .body("El contribuyente no existe");
            }

            List<?> datos =
                    sriService.obtenerContribuyente(ruc);

            if (datos == null || datos.isEmpty()) {

                return ResponseEntity.status(502)
                        .body("Respuesta inesperada del SRI");
            }

            if (!sriService.esPersonaNatural(datos)) {

                return ResponseEntity.badRequest()
                        .body("No es una persona natural");
            }

            return ResponseEntity.ok(Map.of(
                    "existe", true,
                    "personaNatural", true,
                    "datos", datos
            ));

        } catch (RestClientException e) {

            return ResponseEntity.status(503)
                    .body("Servicio SRI no disponible");
        }
    }
}