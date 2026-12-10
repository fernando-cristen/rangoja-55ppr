package br.udesc.ceavi.ppr.rangoja.config;

import java.math.BigDecimal;

/**
 * Visão somente leitura das configurações globais da plataforma (RF03).
 * As classes de domínio dependem desta interface, e não do Singleton concreto,
 * para que a dependência fique explícita (injetada pelo construtor) e possa ser
 * substituída em testes por uma implementação simples.
 */
public interface ParametrosPlataforma {

    /** Percentual da taxa de serviço cobrada pela plataforma (ex.: 5 = 5%). */
    BigDecimal getTaxaServicoPercentual();

    /** Raio máximo de entrega a partir do restaurante, em km. */
    BigDecimal getRaioMaximoEntregaKm();

    /** Valor fixo de toda entrega. */
    BigDecimal getTaxaEntregaBase();

    /** Valor adicional da entrega por km rodado. */
    BigDecimal getTaxaEntregaPorKm();

    /** Taxa de atendimento cobrada nos pedidos feitos por telefone. */
    BigDecimal getTaxaAtendimentoTelefone();
}
