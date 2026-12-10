package br.udesc.ceavi.ppr.rangoja.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilitário para valores monetários. Todo valor em reais usa BigDecimal com 2 casas e
 * arredondamento HALF_EVEN (arredondamento bancário), evitando os erros de precisão do double.
 */
public final class Dinheiro {

    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private Dinheiro() {
    }

    public static BigDecimal de(String valor) {
        return arredondar(new BigDecimal(valor));
    }

    public static BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_EVEN);
    }

    /** Aplica um percentual (ex.: 5 para 5%) sobre um valor. */
    public static BigDecimal percentual(BigDecimal valor, BigDecimal percentual) {
        return arredondar(valor.multiply(percentual).divide(BigDecimal.valueOf(100)));
    }

    public static String formatar(BigDecimal valor) {
        return NumberFormat.getCurrencyInstance(PT_BR).format(valor);
    }
}
