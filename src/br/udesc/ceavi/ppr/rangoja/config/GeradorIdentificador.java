package br.udesc.ceavi.ppr.rangoja.config;

/**
 * Abstração do gerador de identificadores de pedido (RF03).
 * Os criadores de pedido dependem desta interface, recebida pelo construtor.
 */
public interface GeradorIdentificador {

    /** Retorna o próximo identificador único, por exemplo PED-000001. */
    String proximoId();
}
