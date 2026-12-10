package br.udesc.ceavi.ppr.rangoja.pagamento;

import java.math.BigDecimal;

/** Resultado da cobrança feita por um processador de pagamento. */
public record TransacaoPagamento(String provedor, String codigo, String pedidoId, BigDecimal valor,
                                 boolean aprovada, String mensagem) {
}
