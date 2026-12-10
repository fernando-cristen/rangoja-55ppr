package br.udesc.ceavi.ppr.rangoja.catalogo;

import br.udesc.ceavi.ppr.rangoja.dominio.Categoria;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemCardapio;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Cadastro em memória de restaurantes e de seus itens de cardápio (RF01). */
public class CatalogoRestaurantes {

    private final List<Restaurante> restaurantes = new ArrayList<>();

    public Restaurante cadastrarRestaurante(String nome, String endereco) {
        if (buscarRestaurante(nome).isPresent()) {
            throw new IllegalArgumentException("Já existe um restaurante chamado \"" + nome + "\".");
        }
        Restaurante restaurante = new Restaurante(nome, endereco);
        restaurantes.add(restaurante);
        return restaurante;
    }

    public ItemCardapio cadastrarItem(Restaurante restaurante, String nome, String descricao,
                                      BigDecimal preco, Categoria categoria, int tempoPreparoMinutos) {
        ItemCardapio item = new ItemCardapio(nome, descricao, preco, categoria, tempoPreparoMinutos);
        restaurante.adicionarItem(item);
        return item;
    }

    public Optional<Restaurante> buscarRestaurante(String nome) {
        return restaurantes.stream().filter(r -> r.getNome().equalsIgnoreCase(nome)).findFirst();
    }

    public List<Restaurante> listarRestaurantes() {
        return Collections.unmodifiableList(restaurantes);
    }
}
