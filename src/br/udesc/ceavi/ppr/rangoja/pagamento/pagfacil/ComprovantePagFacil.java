package br.udesc.ceavi.ppr.rangoja.pagamento.pagfacil;

import br.udesc.ceavi.ppr.rangoja.pagamento.CompatibilidadeProvedor;
import br.udesc.ceavi.ppr.rangoja.pagamento.Comprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.TransacaoPagamento;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Gerador de comprovante do PagFácil: layout curto, de uma linha, como uma notificação no celular. */
class ComprovantePagFacil implements GeradorComprovante {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    @Override
    public Comprovante gerar(Pedido pedido, TransacaoPagamento transacao) {
        CompatibilidadeProvedor.exigirMesmoProvedor(PagFacilFactory.PROVEDOR, transacao.provedor(), "transação");
        LocalDateTime agora = LocalDateTime.now();
        String texto = String.format("[PagFácil] %s pago a %s | pedido %s | transação %s | %s",
                Dinheiro.formatar(transacao.valor()), pedido.getRestaurante().getNome(), pedido.getId(),
                transacao.codigo(), agora.format(FORMATO));
        return new Comprovante(PagFacilFactory.PROVEDOR, pedido.getId(), transacao.codigo(),
                transacao.valor(), agora, texto);
    }
}
