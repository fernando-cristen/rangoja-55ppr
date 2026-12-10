package br.udesc.ceavi.ppr.rangoja.pagamento.bancodovale;

import br.udesc.ceavi.ppr.rangoja.pagamento.CompatibilidadeProvedor;
import br.udesc.ceavi.ppr.rangoja.pagamento.Comprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.GeradorComprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.TransacaoPagamento;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Gerador de comprovante do Banco do Vale: layout bancário, com CPF do pagador mascarado. */
class ComprovanteBancoDoVale implements GeradorComprovante {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Override
    public Comprovante gerar(Pedido pedido, TransacaoPagamento transacao) {
        CompatibilidadeProvedor.exigirMesmoProvedor(BancoDoValeFactory.PROVEDOR, transacao.provedor(), "transação");
        LocalDateTime agora = LocalDateTime.now();
        String texto = String.join(System.lineSeparator(),
                "+---------------- BANCO DO VALE ----------------+",
                "  COMPROVANTE DE PIX",
                "  Pagador : " + pedido.getCliente().getNome() + " (CPF " + mascararCpf(pedido.getCliente().getCpf()) + ")",
                "  Recebedor: " + pedido.getRestaurante().getNome() + " via RangoJá",
                "  Pedido  : " + pedido.getId(),
                "  Valor   : " + Dinheiro.formatar(transacao.valor()),
                "  ID E2E  : " + transacao.codigo(),
                "  Data    : " + agora.format(FORMATO),
                "+-----------------------------------------------+");
        return new Comprovante(BancoDoValeFactory.PROVEDOR, pedido.getId(), transacao.codigo(),
                transacao.valor(), agora, texto);
    }

    private static String mascararCpf(String cpf) {
        String digitos = cpf.replaceAll("\\D", "");
        return digitos.length() == 11 ? "***." + digitos.substring(3, 6) + "." + digitos.substring(6, 9) + "-**" : "***";
    }
}
