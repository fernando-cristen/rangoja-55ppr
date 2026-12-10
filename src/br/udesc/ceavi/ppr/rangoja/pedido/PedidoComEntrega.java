package br.udesc.ceavi.ppr.rangoja.pedido;

import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/** Base dos pedidos que são entregues no endereço do cliente (aplicativo e telefone). */
public abstract class PedidoComEntrega extends Pedido {

    private final DadosEntrega dadosEntrega;
    private final BigDecimal taxaEntrega;

    protected PedidoComEntrega(String id, Cliente cliente, Restaurante restaurante,
                               BigDecimal taxaServicoPercentual, DadosEntrega dadosEntrega,
                               BigDecimal taxaEntrega) {
        super(id, cliente, restaurante, taxaServicoPercentual);
        this.dadosEntrega = Objects.requireNonNull(dadosEntrega, "dadosEntrega");
        this.taxaEntrega = Objects.requireNonNull(taxaEntrega, "taxaEntrega");
    }

    @Override
    public BigDecimal getTaxaEntrega() {
        return taxaEntrega;
    }

    @Override
    public boolean possuiEntrega() {
        return true;
    }

    @Override
    public Optional<DadosEntrega> getDadosEntrega() {
        return Optional.of(dadosEntrega);
    }
}
