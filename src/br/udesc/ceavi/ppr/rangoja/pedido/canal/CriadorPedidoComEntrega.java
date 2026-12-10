package br.udesc.ceavi.ppr.rangoja.pedido.canal;

import br.udesc.ceavi.ppr.rangoja.config.GeradorIdentificador;
import br.udesc.ceavi.ppr.rangoja.config.ParametrosPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.pedido.DadosEntrega;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;

/**
 * Regras compartilhadas pelos canais que entregam (aplicativo e telefone):
 * endereço obrigatório, distância dentro do raio máximo e cálculo da taxa de entrega.
 */
public abstract class CriadorPedidoComEntrega extends CriadorPedido {

    protected CriadorPedidoComEntrega(GeradorIdentificador geradorId, ParametrosPlataforma parametros) {
        super(geradorId, parametros);
    }

    @Override
    protected void validar(Cliente cliente, DadosEntrega entrega) {
        if (entrega == null) {
            throw new IllegalArgumentException("Pedidos pelo canal " + getCanal() + " exigem endereço de entrega.");
        }
        BigDecimal raio = parametros.getRaioMaximoEntregaKm();
        if (entrega.distanciaKm().compareTo(raio) > 0) {
            throw new IllegalArgumentException(String.format(
                    "Endereço fora da área de entrega: %s km (máximo %s km).", entrega.distanciaKm(), raio));
        }
    }

    /** Taxa de entrega = valor base + valor por km × distância. */
    protected BigDecimal calcularTaxaEntrega(DadosEntrega entrega) {
        return Dinheiro.arredondar(parametros.getTaxaEntregaBase()
                .add(parametros.getTaxaEntregaPorKm().multiply(entrega.distanciaKm())));
    }
}
