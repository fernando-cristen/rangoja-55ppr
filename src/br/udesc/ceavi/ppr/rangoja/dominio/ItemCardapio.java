package br.udesc.ceavi.ppr.rangoja.dominio;

import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;
import java.util.Objects;

/** Item de cardápio de um restaurante (RF01). Imutável. */
public final class ItemCardapio {

    private final String nome;
    private final String descricao;
    private final BigDecimal preco;
    private final Categoria categoria;
    private final int tempoPreparoMinutos;

    public ItemCardapio(String nome, String descricao, BigDecimal preco, Categoria categoria,
                        int tempoPreparoMinutos) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O item precisa de um nome.");
        }
        if (preco == null || preco.signum() <= 0) {
            throw new IllegalArgumentException("O preço do item \"" + nome + "\" deve ser maior que zero.");
        }
        if (tempoPreparoMinutos <= 0) {
            throw new IllegalArgumentException("O tempo de preparo de \"" + nome + "\" deve ser positivo.");
        }
        this.nome = nome.trim();
        this.descricao = descricao == null ? "" : descricao.trim();
        this.preco = Dinheiro.arredondar(preco);
        this.categoria = Objects.requireNonNull(categoria, "categoria");
        this.tempoPreparoMinutos = tempoPreparoMinutos;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public int getTempoPreparoMinutos() {
        return tempoPreparoMinutos;
    }

    @Override
    public String toString() {
        return String.format("%-22s %-11s %10s  %2d min  %s", nome, categoria.getDescricao(),
                Dinheiro.formatar(preco), tempoPreparoMinutos, descricao);
    }
}
