package br.udesc.ceavi.ppr.rangoja.pedido;

import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Pedido feito por telefone: tem entrega e, além da taxa de serviço, cobra uma taxa de
 * atendimento (o pedido é digitado por um atendente). Produto concreto do Factory Method.
 */
public class PedidoTelefone extends PedidoComEntrega {

    private final BigDecimal taxaAtendimento;

    public PedidoTelefone(String id, Cliente cliente, Restaurante restaurante,
                          BigDecimal taxaServicoPercentual, DadosEntrega dadosEntrega,
                          BigDecimal taxaEntrega, BigDecimal taxaAtendimento) {
        super(id, cliente, restaurante, taxaServicoPercentual, dadosEntrega, taxaEntrega);
        this.taxaAtendimento = Objects.requireNonNull(taxaAtendimento, "taxaAtendimento");
    }

    @Override
    public String getCanal() {
        return "Telefone";
    }

    @Override
    public BigDecimal getTaxaAtendimento() {
        return taxaAtendimento;
    }
}
