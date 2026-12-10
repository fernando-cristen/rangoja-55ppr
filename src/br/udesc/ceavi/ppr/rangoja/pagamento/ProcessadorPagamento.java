package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

/** Produto abstrato: efetua a cobrança, exigindo uma análise antifraude aprovada do mesmo provedor. */
public interface ProcessadorPagamento {

    TransacaoPagamento processar(Pedido pedido, AnaliseAntifraude analise);
}
