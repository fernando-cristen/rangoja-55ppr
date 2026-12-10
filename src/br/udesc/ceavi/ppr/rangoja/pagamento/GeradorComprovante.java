package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

/** Produto abstrato: emite o comprovante de uma transação aprovada do mesmo provedor. */
public interface GeradorComprovante {

    Comprovante gerar(Pedido pedido, TransacaoPagamento transacao);
}
