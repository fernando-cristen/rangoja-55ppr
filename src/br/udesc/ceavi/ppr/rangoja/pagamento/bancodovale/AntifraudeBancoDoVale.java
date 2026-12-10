package br.udesc.ceavi.ppr.rangoja.pagamento.bancodovale;

import br.udesc.ceavi.ppr.rangoja.pagamento.AnaliseAntifraude;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

/** Antifraude do Banco do Vale: exige CPF do pagador e limita o valor a R$ 1.000,00. */
class AntifraudeBancoDoVale implements ValidadorAntifraude {

    private static final BigDecimal LIMITE_POR_PEDIDO = Dinheiro.de("1000.00");
    private static final AtomicInteger SEQUENCIA = new AtomicInteger();

    @Override
    public AnaliseAntifraude analisar(Pedido pedido) {
        String protocolo = String.format("BDV/ANL/%05d", SEQUENCIA.incrementAndGet());
        if (!pedido.getCliente().possuiCpf()) {
            return new AnaliseAntifraude(BancoDoValeFactory.PROVEDOR, protocolo, false,
                    "CPF do pagador é obrigatório");
        }
        if (pedido.getTotal().compareTo(LIMITE_POR_PEDIDO) > 0) {
            return new AnaliseAntifraude(BancoDoValeFactory.PROVEDOR, protocolo, false,
                    "valor acima do limite de " + Dinheiro.formatar(LIMITE_POR_PEDIDO));
        }
        return new AnaliseAntifraude(BancoDoValeFactory.PROVEDOR, protocolo, true, "CPF verificado");
    }
}
