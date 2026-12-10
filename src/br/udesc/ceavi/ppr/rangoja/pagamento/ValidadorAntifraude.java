package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

/** Produto abstrato: analisa o risco do pedido antes da cobrança. */
public interface ValidadorAntifraude {

    AnaliseAntifraude analisar(Pedido pedido);
}
