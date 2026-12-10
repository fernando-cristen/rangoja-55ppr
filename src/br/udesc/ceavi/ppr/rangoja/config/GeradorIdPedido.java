package br.udesc.ceavi.ppr.rangoja.config;

import java.util.concurrent.atomic.AtomicLong;

/**
 * SINGLETON (inicialização preguiçosa com getInstance() synchronized) — gera os
 * identificadores únicos de pedido no formato PED-000001, PED-000002... (RF03).
 *
 * <p>Precisa ser único na aplicação: duas instâncias gerariam números repetidos.
 * É seguro para threads em dois níveis: {@link #getInstance()} é synchronized (só uma instância
 * é criada mesmo com acessos simultâneos) e o contador é um {@link AtomicLong}
 * (duas threads nunca recebem o mesmo número).</p>
 */
public final class GeradorIdPedido implements GeradorIdentificador {

    private static final String PREFIXO = "PED-";
    private static GeradorIdPedido instancia;

    private final AtomicLong contador = new AtomicLong(0);

    private GeradorIdPedido() {
        // construtor privado
    }

    public static synchronized GeradorIdPedido getInstance() {
        if (instancia == null) {
            instancia = new GeradorIdPedido();
        }
        return instancia;
    }

    @Override
    public String proximoId() {
        return String.format("%s%06d", PREFIXO, contador.incrementAndGet());
    }

    /** Quantos identificadores já foram emitidos. */
    public long totalEmitidos() {
        return contador.get();
    }
}
