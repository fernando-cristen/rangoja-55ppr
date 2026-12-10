package br.udesc.ceavi.ppr.rangoja;

import br.udesc.ceavi.ppr.rangoja.catalogo.CatalogoRestaurantes;
import br.udesc.ceavi.ppr.rangoja.config.ConfiguracaoPlataforma;
import br.udesc.ceavi.ppr.rangoja.config.GeradorIdPedido;
import br.udesc.ceavi.ppr.rangoja.dominio.Categoria;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemCardapio;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pagamento.AnaliseAntifraude;
import br.udesc.ceavi.ppr.rangoja.pagamento.Comprovante;
import br.udesc.ceavi.ppr.rangoja.pagamento.FabricaPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.PagamentoRecusadoException;
import br.udesc.ceavi.ppr.rangoja.pagamento.ServicoPagamento;
import br.udesc.ceavi.ppr.rangoja.pagamento.TransacaoPagamento;
import br.udesc.ceavi.ppr.rangoja.pedido.DadosEntrega;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;
import br.udesc.ceavi.ppr.rangoja.pedido.canal.CriadorPedido;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Roteiro de demonstração da Entrega 1: exercita RF01 a RF05 e os padrões Singleton,
 * Factory Method e Abstract Factory. Todas as dependências chegam pelo construtor.
 *
 * <p>Cada seção mostra no título o padrão e onde ver o código. {@code pausaEntreSecoes} é executado
 * entre uma seção e outra (no modo passo a passo, espera o Enter), útil na apresentação.</p>
 */
public class RoteiroDemonstracao {

    private final ConfiguracaoPlataforma configuracao;
    private final GeradorIdPedido geradorId;
    private final CatalogoRestaurantes catalogo;
    private final CriadorPedido criadorAplicativo;
    private final CriadorPedido criadorBalcao;
    private final CriadorPedido criadorTelefone;
    private final List<FabricaPagamento> provedores;
    private final Runnable pausaEntreSecoes;
    private int secoesExibidas;

    public RoteiroDemonstracao(ConfiguracaoPlataforma configuracao, GeradorIdPedido geradorId,
                               CatalogoRestaurantes catalogo, CriadorPedido criadorAplicativo,
                               CriadorPedido criadorBalcao, CriadorPedido criadorTelefone,
                               List<FabricaPagamento> provedores, Runnable pausaEntreSecoes) {
        this.configuracao = configuracao;
        this.geradorId = geradorId;
        this.catalogo = catalogo;
        this.criadorAplicativo = criadorAplicativo;
        this.criadorBalcao = criadorBalcao;
        this.criadorTelefone = criadorTelefone;
        this.provedores = provedores;
        this.pausaEntreSecoes = pausaEntreSecoes;
    }

    public void executar() {
        titulo("RangoJá — Entrega 1 (padrões criacionais)", "Main.java (ponto de composição)");
        System.out.println("Configuração inicial: " + configuracao);

        cadastrarRestaurantes();
        List<Pedido> pedidos = criarPedidosPorCanal();
        demonstrarRegrasDosCanais();
        pagarPedidos(pedidos);
        demonstrarFamiliasIncompativeis(pedidos.get(0));
        demonstrarConfiguracaoGlobal();
        demonstrarSingletonsEntreThreads();

        titulo("Fim da demonstração", null);
    }

    // ---------------------------------------------------------------- RF01
    private void cadastrarRestaurantes() {
        titulo("RF01 — Cadastro de restaurantes e itens de cardápio", "catalogo/CatalogoRestaurantes, dominio/");

        Restaurante lancheria = catalogo.cadastrarRestaurante("Lancheria do Vale", "Rua Dr. Getúlio Vargas, 120 — Ibirama");
        catalogo.cadastrarItem(lancheria, "X-Salada", "Pão, hambúrguer 150 g, queijo, alface e tomate",
                new BigDecimal("24.90"), Categoria.LANCHE, 15);
        catalogo.cadastrarItem(lancheria, "X-Bacon", "Pão, hambúrguer 150 g, queijo e bacon",
                new BigDecimal("28.50"), Categoria.LANCHE, 18);
        catalogo.cadastrarItem(lancheria, "Batata frita", "Porção de 300 g",
                new BigDecimal("18.00"), Categoria.LANCHE, 12);
        catalogo.cadastrarItem(lancheria, "Refrigerante lata", "350 ml",
                new BigDecimal("6.50"), Categoria.BEBIDA, 1);

        Restaurante cantina = catalogo.cadastrarRestaurante("Cantina Bella Ibirama", "Av. Três de Maio, 45 — Ibirama");
        catalogo.cadastrarItem(cantina, "Pizza calabresa", "Grande, 8 fatias",
                new BigDecimal("59.90"), Categoria.PIZZA, 30);
        catalogo.cadastrarItem(cantina, "Lasanha bolonhesa", "Serve 1 pessoa",
                new BigDecimal("38.00"), Categoria.PRATO, 25);
        catalogo.cadastrarItem(cantina, "Suco de laranja", "500 ml, natural",
                new BigDecimal("9.00"), Categoria.BEBIDA, 5);

        Restaurante confeitaria = catalogo.cadastrarRestaurante("Doce Alto Vale", "Rua XV de Novembro, 300 — Presidente Getúlio");
        catalogo.cadastrarItem(confeitaria, "Cuca de banana", "Receita alemã tradicional, inteira",
                new BigDecimal("32.00"), Categoria.CONFEITARIA, 10);
        catalogo.cadastrarItem(confeitaria, "Torta de bolacha", "Fatia",
                new BigDecimal("14.00"), Categoria.SOBREMESA, 5);

        for (Restaurante r : catalogo.listarRestaurantes()) {
            System.out.println("\n" + r);
            r.getCardapio().forEach(item -> System.out.println("  " + item));
        }

        tentar("Cadastrar item com preço zero", () ->
                catalogo.cadastrarItem(lancheria, "Brinde", "", BigDecimal.ZERO, Categoria.LANCHE, 1));
        tentar("Cadastrar item repetido", () ->
                catalogo.cadastrarItem(lancheria, "X-Salada", "", new BigDecimal("1"), Categoria.LANCHE, 1));
    }

    // ---------------------------------------------------------- RF02 + RF04
    private List<Pedido> criarPedidosPorCanal() {
        titulo("RF02 + RF04 — Pedidos por canal de venda [FACTORY METHOD]", "pedido/canal/CriadorPedido.criarPedido -> instanciarPedido");
        Restaurante lancheria = restaurante("Lancheria do Vale");
        Restaurante cantina = restaurante("Cantina Bella Ibirama");
        Restaurante confeitaria = restaurante("Doce Alto Vale");

        Cliente ana = new Cliente("Ana Souza", "(47) 99911-2233", "123.456.789-09");
        Cliente bruno = new Cliente("Bruno Lima", "", "");
        Cliente dona = new Cliente("Dona Hilda Schmitt", "(47) 3357-1234", "");

        List<Pedido> pedidos = new ArrayList<>();

        Pedido peloApp = criadorAplicativo.criarPedido(ana, lancheria,
                new DadosEntrega("Rua das Palmeiras, 50 — Ibirama", new BigDecimal("3.2")));
        peloApp.adicionarItem(item(lancheria, "X-Bacon"), 2);
        peloApp.adicionarItem(item(lancheria, "Batata frita"), 1);
        peloApp.adicionarItem(item(lancheria, "Refrigerante lata"), 2);
        peloApp.adicionarItem(item(lancheria, "Refrigerante lata"), 1); // soma na mesma linha
        pedidos.add(peloApp);

        Pedido noBalcao = criadorBalcao.criarPedido(bruno, cantina);
        noBalcao.adicionarItem(item(cantina, "Lasanha bolonhesa"), 1);
        noBalcao.adicionarItem(item(cantina, "Suco de laranja"), 1);
        pedidos.add(noBalcao);

        Pedido porTelefone = criadorTelefone.criarPedido(dona, confeitaria,
                new DadosEntrega("Rua Blumenau, 980 — Ibirama", new BigDecimal("6.0")));
        porTelefone.adicionarItem(item(confeitaria, "Cuca de banana"), 2);
        porTelefone.adicionarItem(item(confeitaria, "Torta de bolacha"), 3);
        pedidos.add(porTelefone);

        pedidos.forEach(p -> System.out.println("\n" + p.resumo()));
        return pedidos;
    }

    private void demonstrarRegrasDosCanais() {
        titulo("RF04 — Regras de cada canal [FACTORY METHOD]", "validar() em CriadorPedidoComEntrega, CriadorPedidoTelefone, CriadorPedidoBalcao");
        Restaurante lancheria = restaurante("Lancheria do Vale");
        Restaurante cantina = restaurante("Cantina Bella Ibirama");
        Cliente cliente = new Cliente("Carla Weber", "", "");
        DadosEntrega longe = new DadosEntrega("Interior de Lontras", new BigDecimal("14.5"));

        tentar("Aplicativo sem endereço de entrega", () -> criadorAplicativo.criarPedido(cliente, lancheria));
        tentar("Aplicativo fora do raio de entrega", () -> criadorAplicativo.criarPedido(cliente, lancheria, longe));
        tentar("Balcão com entrega", () -> criadorBalcao.criarPedido(cliente, lancheria,
                new DadosEntrega("Rua A, 1", BigDecimal.ONE)));
        tentar("Telefone sem telefone do cliente", () -> criadorTelefone.criarPedido(cliente, lancheria,
                new DadosEntrega("Rua A, 1", BigDecimal.ONE)));
        tentar("Item de outro restaurante no pedido", () -> {
            Pedido p = criadorBalcao.criarPedido(cliente, lancheria);
            p.adicionarItem(item(cantina, "Pizza calabresa"), 1);
        });
        System.out.println("Obs.: as recusas acontecem antes de gerar o id, então não \"queimam\" números."
                + " Só o último caso (válido até o item ser adicionado) consumiu um: PED-"
                + String.format("%06d", geradorId.totalEmitidos()) + ".");
    }

    // ---------------------------------------------------------------- RF05
    private void pagarPedidos(List<Pedido> pedidos) {
        titulo("RF05 — Pagamento por provedores [ABSTRACT FACTORY]", "pagamento/ServicoPagamento.pagar, pagamento/FabricaPagamento");
        FabricaPagamento pagFacil = provedores.get(0);
        FabricaPagamento bancoDoVale = provedores.get(1);

        pagarEExibir(new ServicoPagamento(pagFacil), pedidos.get(0));
        pagarEExibir(new ServicoPagamento(bancoDoVale), pedidos.get(0)); // já pago
        pagarEExibir(new ServicoPagamento(bancoDoVale), pedidos.get(1)); // Bruno não tem CPF
        pagarEExibir(new ServicoPagamento(pagFacil), pedidos.get(1));    // o mesmo pedido pelo outro provedor
        pagarEExibir(new ServicoPagamento(bancoDoVale), pedidos.get(2)); // Dona Hilda não tem CPF
        pagarEExibir(new ServicoPagamento(pagFacil), pedidos.get(2));

        // Pedido grande: o antifraude do PagFácil recusa, o do Banco do Vale aceita.
        Restaurante cantina = restaurante("Cantina Bella Ibirama");
        Cliente empresa = new Cliente("Marcos Hoffmann", "(47) 98888-7777", "987.654.321-00");
        Pedido festa = criadorAplicativo.criarPedido(empresa, cantina,
                new DadosEntrega("Rua Florianópolis, 77 — Ibirama", new BigDecimal("2.0")));
        festa.adicionarItem(item(cantina, "Pizza calabresa"), 6);
        System.out.println("\n" + festa.resumo());
        pagarEExibir(new ServicoPagamento(pagFacil), festa);
        pagarEExibir(new ServicoPagamento(bancoDoVale), festa);

        tentar("Alterar pedido já pago", () -> festa.adicionarItem(item(cantina, "Suco de laranja"), 1));
    }

    private void pagarEExibir(ServicoPagamento servico, Pedido pedido) {
        System.out.printf("%n>> Pagando %s (%s) com %s...%n", pedido.getId(),
                Dinheiro.formatar(pedido.getTotal()), servico.getNomeProvedor());
        try {
            Comprovante comprovante = servico.pagar(pedido);
            System.out.println(comprovante.texto());
        } catch (PagamentoRecusadoException | IllegalStateException e) {
            System.out.println("   RECUSADO: " + e.getMessage());
        }
    }

    private void demonstrarFamiliasIncompativeis(Pedido pedido) {
        titulo("RF05 — Por que famílias? Misturar provedores é bloqueado [ABSTRACT FACTORY]", "pagamento/CompatibilidadeProvedor");
        FabricaPagamento pagFacil = provedores.get(0);
        FabricaPagamento bancoDoVale = provedores.get(1);
        tentar("Processador do Banco do Vale com análise do PagFácil", () -> {
            AnaliseAntifraude analisePagFacil = pagFacil.criarValidadorAntifraude().analisar(pedido);
            bancoDoVale.criarProcessador().processar(pedido, analisePagFacil);
        });
        tentar("Comprovante do PagFácil para transação do Banco do Vale", () -> {
            AnaliseAntifraude analise = new AnaliseAntifraude("Banco do Vale", "BDV/ANL/TESTE", true, "");
            TransacaoPagamento transacao = bancoDoVale.criarProcessador().processar(pedido, analise);
            pagFacil.criarGeradorComprovante().gerar(pedido, transacao);
        });
        System.out.println("Usando sempre a mesma FabricaPagamento (como faz o ServicoPagamento), isso nunca acontece.");
    }

    // ---------------------------------------------------------------- RF03
    private void demonstrarConfiguracaoGlobal() {
        titulo("RF03 — Configuração global [SINGLETON]", "config/ConfiguracaoPlataforma (inicialização ansiosa)");
        System.out.println("Antes : " + configuracao);
        configuracao.setTaxaServicoPercentual(new BigDecimal("8"));
        configuracao.setRaioMaximoEntregaKm(new BigDecimal("15"));
        System.out.println("Depois: " + configuracao);

        Cliente cliente = new Cliente("Carla Weber", "(47) 99700-1122", "");
        Restaurante lancheria = restaurante("Lancheria do Vale");
        Pedido agoraCabe = criadorAplicativo.criarPedido(cliente, lancheria,
                new DadosEntrega("Interior de Lontras", new BigDecimal("14.5")));
        agoraCabe.adicionarItem(item(lancheria, "X-Salada"), 1);
        System.out.println("\nCom o raio de 15 km, o endereço que antes era recusado agora é aceito, e a taxa é 8%:");
        System.out.println(agoraCabe.resumo());

        tentar("Taxa de serviço de 50%", () -> configuracao.setTaxaServicoPercentual(new BigDecimal("50")));
        System.out.println("Mesma instância? " + (configuracao == ConfiguracaoPlataforma.getInstance()));
    }

    private void demonstrarSingletonsEntreThreads() {
        titulo("RF03 — Gerador de identificadores com várias threads [SINGLETON]", "config/GeradorIdPedido (getInstance synchronized + AtomicLong)");
        Set<String> ids = ConcurrentHashMap.newKeySet();
        Set<GeradorIdPedido> instancias = ConcurrentHashMap.newKeySet();
        int threads = 8;
        int idsPorThread = 500;
        long antes = geradorId.totalEmitidos();

        List<Thread> trabalhadores = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < idsPorThread; i++) {
                    GeradorIdPedido gerador = GeradorIdPedido.getInstance();
                    instancias.add(gerador);
                    ids.add(gerador.proximoId());
                }
            });
            trabalhadores.add(thread);
            thread.start();
        }
        for (Thread thread : trabalhadores) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        System.out.printf("%d threads × %d ids = %d ids gerados, %d distintos, %d instância(s) do gerador.%n",
                threads, idsPorThread, geradorId.totalEmitidos() - antes, ids.size(), instancias.size());
        System.out.println("Próximo id: " + geradorId.proximoId());
    }

    // ------------------------------------------------------------- apoio
    private Restaurante restaurante(String nome) {
        return catalogo.buscarRestaurante(nome).orElseThrow();
    }

    private static ItemCardapio item(Restaurante restaurante, String nome) {
        return restaurante.buscarItem(nome).orElseThrow();
    }

    private static void tentar(String descricao, Runnable acao) {
        try {
            acao.run();
            System.out.println("[aceito]   " + descricao);
        } catch (RuntimeException e) {
            System.out.println("[recusado] " + descricao + " -> " + e.getMessage());
        }
    }

    private void titulo(String texto, String ondeVerNoCodigo) {
        if (secoesExibidas++ > 0) {
            pausaEntreSecoes.run();
        }
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println(" " + texto);
        if (ondeVerNoCodigo != null) {
            System.out.println(" Código: " + ondeVerNoCodigo);
        }
        System.out.println("=".repeat(78));
    }
}
