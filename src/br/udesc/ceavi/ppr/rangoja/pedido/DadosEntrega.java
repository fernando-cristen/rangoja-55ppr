package br.udesc.ceavi.ppr.rangoja.pedido;

import java.math.BigDecimal;

/**
 * Endereço de entrega e distância até o restaurante, em km.
 * (Na E2 a distância passará a vir do serviço de rastreamento, via Adapter.)
 */
public record DadosEntrega(String endereco, BigDecimal distanciaKm) {

    public DadosEntrega {
        if (endereco == null || endereco.isBlank()) {
            throw new IllegalArgumentException("Endereço de entrega obrigatório.");
        }
        if (distanciaKm == null || distanciaKm.signum() < 0) {
            throw new IllegalArgumentException("Distância de entrega inválida: " + distanciaKm);
        }
    }
}
