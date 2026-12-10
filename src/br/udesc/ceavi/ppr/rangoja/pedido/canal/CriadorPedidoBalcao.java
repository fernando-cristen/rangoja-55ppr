package br.udesc.ceavi.ppr.rangoja.pedido.canal;

import br.udesc.ceavi.ppr.rangoja.config.GeradorIdentificador;
import br.udesc.ceavi.ppr.rangoja.config.ParametrosPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pedido.DadosEntrega;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.pedido.PedidoBalcao;

/** Criador concreto do canal balcão: o pedido nunca tem entrega. */
public class CriadorPedidoBalcao extends CriadorPedido {

    public CriadorPedidoBalcao(GeradorIdentificador geradorId, ParametrosPlataforma parametros) {
        super(geradorId, parametros);
    }

    @Override
    public String getCanal() {
        return "Balcão";
    }

    @Override
    protected void validar(Cliente cliente, DadosEntrega entrega) {
        if (entrega != null) {
            throw new IllegalArgumentException("Pedidos de balcão não têm entrega.");
        }
    }

    @Override
    protected Pedido instanciarPedido(String id, Cliente cliente, Restaurante restaurante, DadosEntrega entrega) {
        return new PedidoBalcao(id, cliente, restaurante, parametros.getTaxaServicoPercentual());
    }
}
