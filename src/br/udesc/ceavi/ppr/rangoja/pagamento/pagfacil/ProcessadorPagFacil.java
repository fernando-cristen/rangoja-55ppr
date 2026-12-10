package br.udesc.ceavi.ppr.rangoja.pagamento.pagfacil;

import br.udesc.ceavi.ppr.rangoja.pagamento.AnaliseAntifraude;
import br.udesc.ceavi.ppr.rangoja.pagamento.CompatibilidadeProvedor;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.TransacaoPagamento;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

import java.util.UUID;

/** Processador do PagFácil: só cobra pedidos analisados pelo antifraude do próprio PagFácil. */
class ProcessadorPagFacil implements ProcessadorPagamento {

    @Override
    public TransacaoPagamento processar(Pedido pedido, AnaliseAntifraude analise) {
        CompatibilidadeProvedor.exigirMesmoProvedor(PagFacilFactory.PROVEDOR, analise.provedor(), "análise antifraude");
        String codigo = "PF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new TransacaoPagamento(PagFacilFactory.PROVEDOR, codigo, pedido.getId(), pedido.getTotal(),
                true, "aprovada (protocolo antifraude " + analise.protocolo() + ")");
    }
}
