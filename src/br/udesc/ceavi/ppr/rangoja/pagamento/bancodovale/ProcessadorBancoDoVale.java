package br.udesc.ceavi.ppr.rangoja.pagamento.bancodovale;

import br.udesc.ceavi.ppr.rangoja.pagamento.AnaliseAntifraude;
import br.udesc.ceavi.ppr.rangoja.pagamento.CompatibilidadeProvedor;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.TransacaoPagamento;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/** Processador do Banco do Vale: gera um identificador de Pix (E2E) para a cobrança. */
class ProcessadorBancoDoVale implements ProcessadorPagamento {

    private static final AtomicInteger SEQUENCIA = new AtomicInteger();

    @Override
    public TransacaoPagamento processar(Pedido pedido, AnaliseAntifraude analise) {
        CompatibilidadeProvedor.exigirMesmoProvedor(BancoDoValeFactory.PROVEDOR, analise.provedor(), "análise antifraude");
        String codigo = String.format("E2E-BDV-%s-%04d",
                LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE), SEQUENCIA.incrementAndGet());
        return new TransacaoPagamento(BancoDoValeFactory.PROVEDOR, codigo, pedido.getId(), pedido.getTotal(),
                true, "Pix liquidado (análise " + analise.protocolo() + ")");
    }
}
