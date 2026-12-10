package br.udesc.ceavi.ppr.rangoja.pedido;

import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.ItemCardapio;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pagamento.Comprovante;
import br.udesc.ceavi.ppr.rangoja.util.Dinheiro;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Pedido (RF02). É o "Produto" do Factory Method: cada canal de venda tem a sua subclasse
 * ({@link PedidoAplicativo}, {@link PedidoBalcao}, {@link PedidoTelefone}) com as próprias regras
 * de taxa e entrega, e quem cria cada uma é o criador do canal correspondente.
 *
 * <p>O percentual da taxa de serviço é copiado da configuração no momento da criação: alterar a
 * configuração depois só afeta os pedidos novos.</p>
 */
public abstract class Pedido {

    private final String id;
    private final Cliente cliente;
    private final Restaurante restaurante;
    private final BigDecimal taxaServicoPercentual;
    private final List<ItemPedido> itens = new ArrayList<>();
    private Comprovante comprovante;

    protected Pedido(String id, Cliente cliente, Restaurante restaurante, BigDecimal taxaServicoPercentual) {
        this.id = Objects.requireNonNull(id, "id");
        this.cliente = Objects.requireNonNull(cliente, "cliente");
        this.restaurante = Objects.requireNonNull(restaurante, "restaurante");
        this.taxaServicoPercentual = Objects.requireNonNull(taxaServicoPercentual, "taxaServicoPercentual");
    }

    /** Nome do canal de venda, para exibição. */
    public abstract String getCanal();

    /** Valor da entrega; zero quando o canal não tem entrega. */
    public abstract BigDecimal getTaxaEntrega();

    /** Taxas específicas do canal (ex.: atendimento por telefone). Por padrão, nenhuma. */
    public BigDecimal getTaxaAtendimento() {
        return Dinheiro.ZERO;
    }

    public abstract boolean possuiEntrega();

    /** Dados de entrega, quando o canal tiver entrega. */
    public Optional<DadosEntrega> getDadosEntrega() {
        return Optional.empty();
    }

    public void adicionarItem(ItemCardapio item, int quantidade) {
        exigirAberto();
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser positiva.");
        }
        if (!restaurante.possuiItem(item)) {
            throw new IllegalArgumentException(
                    "\"" + item.getNome() + "\" não pertence ao cardápio de " + restaurante.getNome() + ".");
        }
        itens.stream()
                .filter(linha -> linha.getItem().equals(item))
                .findFirst()
                .ifPresentOrElse(linha -> linha.somarQuantidade(quantidade),
                        () -> itens.add(new ItemPedido(item, quantidade)));
    }

    public BigDecimal getSubtotal() {
        return itens.stream().map(ItemPedido::getSubtotal).reduce(Dinheiro.ZERO, BigDecimal::add);
    }

    public BigDecimal getTaxaServico() {
        return Dinheiro.percentual(getSubtotal(), taxaServicoPercentual);
    }

    public BigDecimal getTotal() {
        return getSubtotal().add(getTaxaServico()).add(getTaxaEntrega()).add(getTaxaAtendimento());
    }

    /** O preparo acontece em paralelo na cozinha: o tempo estimado é o do item mais demorado. */
    public int getTempoPreparoEstimadoMinutos() {
        return itens.stream().mapToInt(i -> i.getItem().getTempoPreparoMinutos()).max().orElse(0);
    }

    public void registrarPagamento(Comprovante comprovante) {
        exigirAberto();
        if (!comprovante.pedidoId().equals(id)) {
            throw new IllegalArgumentException("Comprovante de outro pedido: " + comprovante.pedidoId());
        }
        this.comprovante = comprovante;
    }

    public boolean isPago() {
        return comprovante != null;
    }

    public Optional<Comprovante> getComprovante() {
        return Optional.ofNullable(comprovante);
    }

    private void exigirAberto() {
        if (isPago()) {
            throw new IllegalStateException("O pedido " + id + " já foi pago e não pode ser alterado.");
        }
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Restaurante getRestaurante() {
        return restaurante;
    }

    public BigDecimal getTaxaServicoPercentual() {
        return taxaServicoPercentual;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    /** Resumo do pedido em texto, para o console. */
    public String resumo() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Pedido %s | canal: %s | cliente: %s | restaurante: %s%n",
                id, getCanal(), cliente.getNome(), restaurante.getNome()));
        getDadosEntrega().ifPresentOrElse(
                e -> sb.append(String.format("  Entrega: %s (%s km)%n", e.endereco(), e.distanciaKm())),
                () -> sb.append("  Sem entrega (retirada/consumo no balcão)\n"));
        itens.forEach(i -> sb.append("  ").append(i).append('\n'));
        sb.append(linha("Subtotal", getSubtotal()));
        sb.append(linha("Taxa de serviço (" + taxaServicoPercentual + "%)", getTaxaServico()));
        if (possuiEntrega()) {
            sb.append(linha("Taxa de entrega", getTaxaEntrega()));
        }
        if (getTaxaAtendimento().signum() > 0) {
            sb.append(linha("Taxa de atendimento", getTaxaAtendimento()));
        }
        sb.append(linha("TOTAL", getTotal()));
        sb.append(String.format("  Preparo estimado: %d min | Situação: %s",
                getTempoPreparoEstimadoMinutos(), isPago() ? "PAGO" : "aguardando pagamento"));
        return sb.toString();
    }

    private static String linha(String rotulo, BigDecimal valor) {
        return String.format("  %-28s %10s%n", rotulo, Dinheiro.formatar(valor));
    }
}
