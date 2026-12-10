package br.udesc.ceavi.ppr.rangoja.config;

import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;

/**
 * SINGLETON (inicialização ansiosa) — configurações globais da plataforma RangoJá (RF03).
 *
 * <p>Thread-safe: a instância é criada pela JVM na inicialização da classe (campo static final),
 * o que é garantido como seguro entre threads, e os campos são volatile para que uma alteração
 * feita por uma thread seja vista imediatamente pelas outras.</p>
 *
 * <p>Somente o ponto de composição ({@code Main}) chama {@link #getInstance()}. O restante do
 * sistema recebe a configuração como {@link ParametrosPlataforma} pelo construtor.</p>
 */
public final class ConfiguracaoPlataforma implements ParametrosPlataforma {

    private static final ConfiguracaoPlataforma INSTANCIA = new ConfiguracaoPlataforma();

    private volatile BigDecimal taxaServicoPercentual = new BigDecimal("5");
    private volatile BigDecimal raioMaximoEntregaKm = new BigDecimal("8");
    private volatile BigDecimal taxaEntregaBase = Dinheiro.de("4.00");
    private volatile BigDecimal taxaEntregaPorKm = Dinheiro.de("1.50");
    private volatile BigDecimal taxaAtendimentoTelefone = Dinheiro.de("2.50");

    private ConfiguracaoPlataforma() {
        // construtor privado: ninguém fora da classe cria outra instância
    }

    public static ConfiguracaoPlataforma getInstance() {
        return INSTANCIA;
    }

    @Override
    public BigDecimal getTaxaServicoPercentual() {
        return taxaServicoPercentual;
    }

    @Override
    public BigDecimal getRaioMaximoEntregaKm() {
        return raioMaximoEntregaKm;
    }

    @Override
    public BigDecimal getTaxaEntregaBase() {
        return taxaEntregaBase;
    }

    @Override
    public BigDecimal getTaxaEntregaPorKm() {
        return taxaEntregaPorKm;
    }

    @Override
    public BigDecimal getTaxaAtendimentoTelefone() {
        return taxaAtendimentoTelefone;
    }

    public void setTaxaServicoPercentual(BigDecimal percentual) {
        exigirEntre(percentual, BigDecimal.ZERO, new BigDecimal("30"), "taxa de serviço (%)");
        this.taxaServicoPercentual = percentual;
    }

    public void setRaioMaximoEntregaKm(BigDecimal km) {
        exigirEntre(km, BigDecimal.ONE, new BigDecimal("50"), "raio máximo de entrega (km)");
        this.raioMaximoEntregaKm = km;
    }

    public void setTaxaEntregaBase(BigDecimal valor) {
        exigirNaoNegativo(valor, "taxa de entrega base");
        this.taxaEntregaBase = Dinheiro.arredondar(valor);
    }

    public void setTaxaEntregaPorKm(BigDecimal valor) {
        exigirNaoNegativo(valor, "taxa de entrega por km");
        this.taxaEntregaPorKm = Dinheiro.arredondar(valor);
    }

    public void setTaxaAtendimentoTelefone(BigDecimal valor) {
        exigirNaoNegativo(valor, "taxa de atendimento por telefone");
        this.taxaAtendimentoTelefone = Dinheiro.arredondar(valor);
    }

    private static void exigirNaoNegativo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("Valor inválido para " + campo + ": " + valor);
        }
    }

    private static void exigirEntre(BigDecimal valor, BigDecimal min, BigDecimal max, String campo) {
        if (valor == null || valor.compareTo(min) < 0 || valor.compareTo(max) > 0) {
            throw new IllegalArgumentException(
                    campo + " deve estar entre " + min + " e " + max + ", recebido: " + valor);
        }
    }

    @Override
    public String toString() {
        return "Taxa de serviço: " + taxaServicoPercentual + "% | Raio máximo: " + raioMaximoEntregaKm
                + " km | Entrega: " + Dinheiro.formatar(taxaEntregaBase) + " + "
                + Dinheiro.formatar(taxaEntregaPorKm) + "/km | Atendimento telefone: "
                + Dinheiro.formatar(taxaAtendimentoTelefone);
    }
}
