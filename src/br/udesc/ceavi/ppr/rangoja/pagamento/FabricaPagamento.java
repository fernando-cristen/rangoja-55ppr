package br.udesc.ceavi.ppr.rangoja.pagamento;

/**
 * ABSTRACT FACTORY — fábrica abstrata de provedores de pagamento (RF05).
 *
 * <p>Cada provedor (PagFácil, Banco do Vale...) implementa esta interface e cria uma família de
 * objetos compatíveis entre si: o validador antifraude, o processador e o gerador de comprovante
 * de um provedor só aceitam os dados produzidos pela mesma família.</p>
 */
public interface FabricaPagamento {

    String getNomeProvedor();

    ValidadorAntifraude criarValidadorAntifraude();

    ProcessadorPagamento criarProcessador();

    GeradorComprovante criarGeradorComprovante();
}
