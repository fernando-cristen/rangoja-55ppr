package br.udesc.ceavi.ppr.rangoja.pedido.canal;

import br.udesc.ceavi.ppr.rangoja.config.GeradorIdentificador;
import br.udesc.ceavi.ppr.rangoja.config.ParametrosPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pedido.DadosEntrega;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.pedido.PedidoTelefone;

/**
 * Criador concreto do canal telefone: além das regras de entrega, exige telefone do cliente
 * (para retorno do atendente) e cobra a taxa de atendimento.
 */
public class CriadorPedidoTelefone extends CriadorPedidoComEntrega {

    public CriadorPedidoTelefone(GeradorIdentificador geradorId, ParametrosPlataforma parametros) {
        super(geradorId, parametros);
    }

    @Override
    public String getCanal() {
        return "Telefone";
    }

    @Override
    protected void validar(Cliente cliente, DadosEntrega entrega) {
        if (!cliente.possuiTelefone()) {
            throw new IllegalArgumentException("Pedidos por telefone exigem o telefone do cliente para retorno.");
        }
        super.validar(cliente, entrega);
    }

    @Override
    protected Pedido instanciarPedido(String id, Cliente cliente, Restaurante restaurante, DadosEntrega entrega) {
        return new PedidoTelefone(id, cliente, restaurante, parametros.getTaxaServicoPercentual(),
                entrega, calcularTaxaEntrega(entrega), parametros.getTaxaAtendimentoTelefone());
    }
}
