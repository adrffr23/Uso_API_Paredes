package com.consultas.licencias.controller;

import com.consultas.licencias.service.AntService;
import org.jsoup.Jsoup;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestController
@RequestMapping("/api/licencias")
@CrossOrigin(origins = "http://localhost:4200")
public class LicenciaController {

    private final AntService antService;

    public LicenciaController(AntService antService) {
        this.antService = antService;
    }

    @GetMapping("/consulta/{cedula}")
    public ResponseEntity<?> consultar(
            @PathVariable String cedula) {

        if (!cedula.matches("\\d{10}")) {

            return ResponseEntity.badRequest()
                    .body("La cedula debe tener 10 digitos");
        }

        try {

            String html = antService.consultarAnt(cedula);

            if (html == null || html.isBlank()) {

                return ResponseEntity.status(502)
                        .body("Respuesta vacia de la ANT");
            }

            String texto = Jsoup.parse(html).text();

            return ResponseEntity.ok(Map.of(
                    "fuente", "ANT",
                    "contenido", texto
            ));

        } catch (RestClientException e) {

            return ResponseEntity.status(503)
                    .body("Servicio ANT no disponible");
        }
    }
}