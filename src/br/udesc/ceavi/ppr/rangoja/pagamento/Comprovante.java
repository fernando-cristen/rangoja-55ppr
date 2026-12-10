package br.udesc.ceavi.ppr.rangoja.pagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Comprovante de pagamento emitido pelo provedor. {@code texto} traz o layout próprio do provedor. */
public record Comprovante(String provedor, String pedidoId, String codigoTransacao, BigDecimal valor,
                          LocalDateTime emitidoEm, String texto) {
}
