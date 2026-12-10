package br.udesc.ceavi.ppr.rangoja;

import br.udesc.ceavi.ppr.rangoja.catalogo.CatalogoRestaurantes;
import br.udesc.ceavi.ppr.rangoja.config.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.config.GeradorIdPedido;
import br.udesc.ceavi.ppr.rangoja.pagamento.FabricaPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.bancodovale.BancoDoValeFactory;
import br.udesc.ceavi.ppr.rangoja.pagamento.pagfacil.PagFacilFactory;
import br.udesc.ceavi.ppr.rangoja.pedido.canal.CriadorPedidoAplicativo;
import br.udesc.ceavi.ppr.rangoja.pedido.canal.CriadorPedidoBalcao;
import br.udesc.ceavi.ppr.rangoja.pedido.canal.CriadorPedidoTelefone;

import java.util.List;
import java.util.Scanner;

/**
 * Ponto de entrada e ÚNICO ponto de composição da aplicação.
 *
 * <p>É o único lugar que chama {@code getInstance()} dos Singletons. Daqui as instâncias são
 * entregues, pelos construtores, a quem precisa delas. Nenhuma outra classe acessa os Singletons
 * diretamente, o que evita a "dependência escondida" (ver docs/padroes.md).</p>
 */
public class Main {

    public static void main(String[] args) {
        ConfiguracaoPlataforma configuracao = ConfiguracaoPlataforma.getInstance();
        GeradorIdPedido geradorId = GeradorIdPedido.getInstance();

        CatalogoRestaurantes catalogo = new CatalogoRestaurantes();

        CriadorPedidoAplicativo criadorAplicativo = new CriadorPedidoAplicativo(geradorId, configuracao);
        CriadorPedidoBalcao criadorBalcao = new CriadorPedidoBalcao(geradorId, configuracao);
        CriadorPedidoTelefone criadorTelefone = new CriadorPedidoTelefone(geradorId, configuracao);

        List<FabricaPagamento> provedores = List.of(new PagFacilFactory(), new BancoDoValeFactory());

        Scanner entrada = new Scanner(System.in);
        System.out.println("RangoJá — Entrega 1");
        System.out.println("  1. Demonstração completa");
        System.out.println("  2. Demonstração passo a passo (Enter para avançar cada seção)");
        System.out.print("Escolha [1]: ");
        boolean passoAPasso = entrada.hasNextLine() && entrada.nextLine().trim().equals("2");

        Runnable pausa = passoAPasso
                ? () -> {
                    System.out.print("\n[Enter para continuar] ");
                    if (entrada.hasNextLine()) {
                        entrada.nextLine();
                    }
                }
                : () -> { };

        new RoteiroDemonstracao(configuracao, geradorId, catalogo,
                criadorAplicativo, criadorBalcao, criadorTelefone, provedores, pausa).executar();
    }
}
