package com.consultas.vehiculos.controller;

import com.consultas.vehiculos.service.VehiculoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestController
@RequestMapping("/api/vehiculos")
@CrossOrigin(origins = "http://localhost:4200")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping("/existe/{placa}")
    public ResponseEntity<?> verificarPlaca(
            @PathVariable String placa) {

        try {

            return ResponseEntity.ok(
                    vehiculoService.existePlaca(
                            placa.toUpperCase()));

        } catch (RestClientException e) {

            return ResponseEntity.status(503)
                    .body("Servicio SRI no disponible");
        }
    }

    @GetMapping("/datos/{placa}")
    public ResponseEntity<?> obtenerDatos(
            @PathVariable String placa) {

        try {

            placa = placa.toUpperCase();

            if (!Boolean.TRUE.equals(
                    vehiculoService.existePlaca(placa))) {

                return ResponseEntity.status(404)
                        .body("La placa no existe");
            }

            Object datos =
                    vehiculoService.obtenerVehiculo(placa);

            if (datos == null) {
                return ResponseEntity.status(502)
                        .body("Respuesta vacia del SRI");
            }

            return ResponseEntity.ok(Map.of(
                    "existe", true,
                    "vehiculo", datos
            ));

        } catch (RestClientException e) {

            e.printStackTrace();

            return ResponseEntity.status(503)
                    .body("Error al consultar el vehiculo");
        }
    }

    @GetMapping("/matricula/{codigo}")
    public ResponseEntity<?> consultarMatricula(
            @PathVariable String codigo) {

        try {

            String respuesta =
                    vehiculoService.obtenerValoresMatricula(codigo);

            if (respuesta == null || respuesta.isBlank()) {

                return ResponseEntity.status(502).body(Map.of(
                        "codigoVehiculo", codigo,
                        "mensaje", "El SRI devolvio una respuesta vacia"
                ));
            }

            return ResponseEntity.ok(respuesta);

        } catch (RestClientException e) {

            return ResponseEntity.status(503)
                    .body("Error al consultar la matricula");
        }
    }
}