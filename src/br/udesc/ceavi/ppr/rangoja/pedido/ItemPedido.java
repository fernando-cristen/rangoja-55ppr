package br.udesc.ceavi.ppr.rangoja.pedido;

import br.udesc.ceavi.ppr.rangoja.dominio.ItemCardapio;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;

/** Linha de um pedido: um item do cardápio e a quantidade pedida (RF02). */
public class ItemPedido {

    private final ItemCardapio item;
    private int quantidade;

    ItemPedido(ItemCardapio item, int quantidade) {
        this.item = item;
        this.quantidade = quantidade;
    }

    void somarQuantidade(int adicional) {
        this.quantidade += adicional;
    }

    public ItemCardapio getItem() {
        return item;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getSubtotal() {
        return Dinheiro.arredondar(item.getPreco().multiply(BigDecimal.valueOf(quantidade)));
    }

    @Override
    public String toString() {
        return String.format("%2dx %-22s %10s", quantidade, item.getNome(), Dinheiro.formatar(getSubtotal()));
    }
}
