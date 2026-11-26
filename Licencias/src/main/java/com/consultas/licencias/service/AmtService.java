package com.consultas.licencias.service;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.LinkedHashMap;

@Service
public class AmtService {

    public Map<String, Object> procesarRespuesta(
            Map<String, Object> respuesta) {

        if (!"0".equals(
                String.valueOf(respuesta.get("lsCodError")))) {

            throw new IllegalArgumentException(
                    "Respuesta AMT invalida");
        }

        if (!(respuesta.get("lsTotales") instanceof Map)
                || !(respuesta.get("lsEstadoCta") instanceof Map)) {

            throw new IllegalArgumentException(
                    "Respuesta AMT incompleta");
        }

        Map<String, Object> resultado = new LinkedHashMap<>();

        resultado.put("fuente", "AMT_IMPORTADA");
        resultado.put("totales", respuesta.get("lsTotales"));
        resultado.put("estadoCuenta", respuesta.get("lsEstadoCta"));

        return resultado;
    }
}