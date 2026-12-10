package br.udesc.ceavi.ppr.rangoja.pedido.canal;

import br.udesc.ceavi.ppr.rangoja.config.GeradorIdentificador;
import br.udesc.ceavi.ppr.rangoja.config.ParametrosPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pedido.DadosEntrega;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.pedido.PedidoAplicativo;

/** Criador concreto do canal aplicativo: pedido com entrega dentro do raio e taxa de serviço. */
public class CriadorPedidoAplicativo extends CriadorPedidoComEntrega {

    public CriadorPedidoAplicativo(GeradorIdentificador geradorId, ParametrosPlataforma parametros) {
        super(geradorId, parametros);
    }

    @Override
    public String getCanal() {
        return "Aplicativo";
    }

    @Override
    protected Pedido instanciarPedido(String id, Cliente cliente, Restaurante restaurante, DadosEntrega entrega) {
        return new PedidoAplicativo(id, cliente, restaurante, parametros.getTaxaServicoPercentual(),
                entrega, calcularTaxaEntrega(entrega));
    }
}
