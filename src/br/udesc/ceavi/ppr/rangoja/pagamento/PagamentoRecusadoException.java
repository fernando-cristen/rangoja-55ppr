package br.udesc.ceavi.ppr.rangoja.pagamento;

/** Lançada quando o antifraude ou o processador recusa o pagamento. */
public class PagamentoRecusadoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PagamentoRecusadoException(String mensagem) {
        super(mensagem);
    }
}
