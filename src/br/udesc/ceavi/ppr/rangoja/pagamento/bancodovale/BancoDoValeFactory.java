package br.udesc.ceavi.ppr.rangoja.pagamento.bancodovale;

import br.udesc.ceavi.ppr.rangoja.pagamento.FabricaPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.ProcessadorPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.ValidadorAntifraude;

/** Fábrica concreta do provedor Banco do Vale (cooperativa regional, pagamento via Pix). */
public class BancoDoValeFactory implements FabricaPagamento {

    static final String PROVEDOR = "Banco do Vale";

    @Override
    public String getNomeProvedor() {
        return PROVEDOR;
    }

    @Override
    public ValidadorAntifraude criarValidadorAntifraude() {
        return new AntifraudeBancoDoVale();
    }

    @Override
    public ProcessadorPagamento criarProcessador() {
        return new ProcessadorBancoDoVale();
    }

    @Override
    public GeradorComprovante criarGeradorComprovante() {
        return new ComprovanteBancoDoVale();
    }
}
