package br.udesc.ceavi.ppr.rangoja.pedido;

import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;

/** Pedido feito no balcão do restaurante: não tem entrega. Produto concreto do Factory Method. */
public class PedidoBalcao extends Pedido {

    public PedidoBalcao(String id, Cliente cliente, Restaurante restaurante, BigDecimal taxaServicoPercentual) {
        super(id, cliente, restaurante, taxaServicoPercentual);
    }

    @Override
    public String getCanal() {
        return "Balcão";
    }

    @Override
    public BigDecimal getTaxaEntrega() {
        return Dinheiro.ZERO;
    }

    @Override
    public boolean possuiEntrega() {
        return false;
    }
}
