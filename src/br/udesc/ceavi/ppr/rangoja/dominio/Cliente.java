package br.udesc.ceavi.ppr.rangoja.dominio;

/** Cliente que faz pedidos. CPF e telefone são opcionais, mas alguns canais e provedores os exigem. */
public class Cliente {

    private final String nome;
    private final String telefone;
    private final String cpf;

    public Cliente(String nome, String telefone, String cpf) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O cliente precisa de um nome.");
        }
        this.nome = nome.trim();
        this.telefone = telefone == null ? "" : telefone.trim();
        this.cpf = cpf == null ? "" : cpf.trim();
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getCpf() {
        return cpf;
    }

    public boolean possuiTelefone() {
        return !telefone.isEmpty();
    }

    public boolean possuiCpf() {
        return !cpf.isEmpty();
    }

    @Override
    public String toString() {
        return nome;
    }
}
