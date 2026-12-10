package br.udesc.ceavi.ppr.rangoja.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Restaurante, lanchonete ou confeitaria cadastrada na plataforma, com seu cardápio (RF01). */
public class Restaurante {

    private final String nome;
    private final String endereco;
    private final List<ItemCardapio> cardapio = new ArrayList<>();

    public Restaurante(String nome, String endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O restaurante precisa de um nome.");
        }
        this.nome = nome.trim();
        this.endereco = endereco == null ? "" : endereco.trim();
    }

    public void adicionarItem(ItemCardapio item) {
        if (buscarItem(item.getNome()).isPresent()) {
            throw new IllegalArgumentException(
                    "O cardápio de " + nome + " já tem um item chamado \"" + item.getNome() + "\".");
        }
        cardapio.add(item);
    }

    public Optional<ItemCardapio> buscarItem(String nomeItem) {
        return cardapio.stream().filter(i -> i.getNome().equalsIgnoreCase(nomeItem)).findFirst();
    }

    public boolean possuiItem(ItemCardapio item) {
        return cardapio.contains(item);
    }

    public List<ItemCardapio> getCardapio() {
        return Collections.unmodifiableList(cardapio);
    }

    public String getNome() {
        return nome;
    }

    public String getEndereco() {
        return endereco;
    }

    @Override
    public String toString() {
        return nome + " (" + endereco + ")";
    }
}
