package com.consultas.vehiculos.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Service
public class VehiculoService {

    private final RestTemplate restTemplate;

    private final String URL_BASE =
            "https://srienlinea.sri.gob.ec/" +
                    "sri-matriculacion-vehicular-recaudacion-servicio-internet/rest/";

    public VehiculoService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // API 1: Verificar existencia de placa
    public Boolean existePlaca(String placa) {

        String url = URL_BASE +
                "BaseVehiculo/existePorNumeroPlaca?numeroPlaca={placa}";

        Map<?, ?> respuesta = restTemplate.getForObject(
                url, Map.class, placa);

        if (respuesta == null) {
            throw new RestClientException(
                    "Respuesta vacia del SRI");
        }

        return "La placa existe".equalsIgnoreCase(
                String.valueOf(respuesta.get("mensaje")));
    }

    // API 2: Obtener informacion del vehiculo
    public Object obtenerVehiculo(String placa) {

        String url = URL_BASE +
                "BaseVehiculo/" +
                "obtenerPorNumeroPlacaOPorNumeroCampvOPorNumeroCpn" +
                "?numeroPlacaCampvCpn={placa}";

        System.out.println("Consultando datos del vehiculo: " + url);

        return restTemplate.getForObject(
                url, Object.class, placa);
    }

    // API 3: Obtener valores de matricula
    public String obtenerValoresMatricula(String codigoVehiculo) {

        String url = URL_BASE +
                "ConsultaRubros/obtenerPorCodigoVehiculo" +
                "?codigoVehiculo={codigo}";

        return restTemplate.getForObject(
                url, String.class, codigoVehiculo);
    }
}