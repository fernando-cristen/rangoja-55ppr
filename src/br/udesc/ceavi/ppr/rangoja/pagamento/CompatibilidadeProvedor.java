package br.udesc.ceavi.ppr.rangoja.pagamento;

/**
 * Verificação usada pelos produtos de cada família: um objeto de um provedor não aceita
 * dados gerados por outro provedor. É isso que a Abstract Factory evita que aconteça.
 */
public final class CompatibilidadeProvedor {

    private CompatibilidadeProvedor() {
    }

    public static void exigirMesmoProvedor(String esperado, String recebido, String oQue) {
        if (!esperado.equals(recebido)) {
            throw new IllegalArgumentException(String.format(
                    "Família incompatível: %s de %s não pode ser usado(a) pelo provedor %s.",
                    oQue, recebido, esperado));
        }
    }
}
