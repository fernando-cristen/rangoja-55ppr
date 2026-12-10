package br.udesc.ceavi.ppr.rangoja.pedido;

import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;

import java.math.BigDecimal;

/** Pedido feito pelo aplicativo: tem entrega e taxa de serviço. Produto concreto do Factory Method. */
public class PedidoAplicativo extends PedidoComEntrega {

    public PedidoAplicativo(String id, Cliente cliente, Restaurante restaurante,
                            BigDecimal taxaServicoPercentual, DadosEntrega dadosEntrega,
                            BigDecimal taxaEntrega) {
        super(id, cliente, restaurante, taxaServicoPercentual, dadosEntrega, taxaEntrega);
    }

    @Override
    public String getCanal() {
        return "Aplicativo";
    }
}
