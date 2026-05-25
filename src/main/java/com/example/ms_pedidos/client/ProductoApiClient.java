package com.example.ms_pedidos.client;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class ProductoApiClient {

    private final RestClient productosRestClient;

    public void descontarStock(Long productoId, int cantidad) {
        try {
            productosRestClient.patch()
                    .uri("/api/productos/{id}/stock/descontar", productoId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.BadRequest e) {
            String mensaje = extraerMensaje(e);
            throw new IllegalArgumentException(mensaje);
        } catch (HttpClientErrorException e) {
            throw new IllegalArgumentException("No se pudo actualizar el stock del producto.");
        }
    }

    public void aumentarStock(Long productoId, int cantidad) {
        try {
            productosRestClient.patch()
                    .uri("/api/productos/{id}/stock/aumentar", productoId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("cantidad", cantidad))
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException e) {
            throw new IllegalArgumentException("No se pudo restaurar el stock del producto.");
        }
    }

    private String extraerMensaje(HttpClientErrorException e) {
        try {
            if (e.getResponseBodyAsString().contains("error")) {
                return e.getResponseBodyAsString()
                        .replaceAll(".*\"error\"\\s*:\\s*\"([^\"]+)\".*", "$1");
            }
        } catch (Exception ignored) {
        }
        return "Stock insuficiente o producto no disponible.";
    }
}
