package br.udesc.ceavi.ppr.rangoja.pagamento.pagfacil;

import br.udesc.ceavi.ppr.rangoja.pagamento.FabricaPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;

/** Fábrica concreta do provedor PagFácil (carteira digital / cartão). */
public class PagFacilFactory implements FabricaPagamento {

    static final String PROVEDOR = "PagFácil";

    @Override
    public String getNomeProvedor() {
        return PROVEDOR;
    }

    @Override
    public ValidadorAntifraude criarValidadorAntifraude() {
        return new AntifraudePagFacil();
    }

    @Override
    public ProcessadorPagamento criarProcessador() {
        return new ProcessadorPagFacil();
    }

    @Override
    public GeradorComprovante criarGeradorComprovante() {
        return new ComprovantePagFacil();
    }
}
