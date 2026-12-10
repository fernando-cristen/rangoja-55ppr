package br.udesc.ceavi.ppr.rangoja.dominio;

/** Categorias de itens de cardápio. */
public enum Categoria {
    LANCHE("Lanche"),
    PIZZA("Pizza"),
    PRATO("Prato"),
    BEBIDA("Bebida"),
    SOBREMESA("Sobremesa"),
    CONFEITARIA("Confeitaria");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
