package br.udesc.ceavi.ppr.rangoja.pagamento.pagfacil;

import br.udesc.ceavi.ppr.rangoja.pagamento.AnaliseAntifraude;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;
import java.util.UUID;

/** Antifraude do PagFácil: limita o valor por pedido (carteira digital sem verificação de documento). */
class AntifraudePagFacil implements ValidadorAntifraude {

    private static final BigDecimal LIMITE_POR_PEDIDO = Dinheiro.de("300.00");

    @Override
    public AnaliseAntifraude analisar(Pedido pedido) {
        String protocolo = "PF-AF-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        if (pedido.getTotal().compareTo(LIMITE_POR_PEDIDO) > 0) {
            return new AnaliseAntifraude(PagFacilFactory.PROVEDOR, protocolo, false,
                    "valor acima do limite de " + Dinheiro.formatar(LIMITE_POR_PEDIDO) + " por pedido");
        }
        return new AnaliseAntifraude(PagFacilFactory.PROVEDOR, protocolo, true, "risco baixo");
    }
}
