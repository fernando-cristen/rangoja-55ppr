package br.udesc.ceavi.ppr.rangoja.pagamento;

import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

import java.util.Objects;

/**
 * Cliente da Abstract Factory: conduz o pagamento sem conhecer nenhum provedor concreto.
 * Basta trocar a {@link FabricaPagamento} recebida no construtor para trocar a família inteira
 * (antifraude, processador e comprovante), sem risco de misturar objetos de provedores diferentes.
 */
public class ServicoPagamento {

    private final FabricaPagamento fabrica;

    public ServicoPagamento(FabricaPagamento fabrica) {
        this.fabrica = Objects.requireNonNull(fabrica, "fabrica");
    }

    public Comprovante pagar(Pedido pedido) {
        if (pedido.isPago()) {
            throw new IllegalStateException("O pedido " + pedido.getId() + " já está pago.");
        }
        if (pedido.getItens().isEmpty()) {
            throw new IllegalStateException("O pedido " + pedido.getId() + " não tem itens.");
        }

        AnaliseAntifraude analise = fabrica.criarValidadorAntifraude().analisar(pedido);
        if (!analise.aprovada()) {
            throw new PagamentoRecusadoException(
                    fabrica.getNomeProvedor() + " (antifraude) recusou o pedido " + pedido.getId()
                            + ": " + analise.motivo());
        }

        TransacaoPagamento transacao = fabrica.criarProcessador().processar(pedido, analise);
        if (!transacao.aprovada()) {
            throw new PagamentoRecusadoException(
                    fabrica.getNomeProvedor() + " recusou a cobrança: " + transacao.mensagem());
        }

        Comprovante comprovante = fabrica.criarGeradorComprovante().gerar(pedido, transacao);
        pedido.registrarPagamento(comprovante);
        return comprovante;
    }

    public String getNomeProvedor() {
        return fabrica.getNomeProvedor();
    }
}
