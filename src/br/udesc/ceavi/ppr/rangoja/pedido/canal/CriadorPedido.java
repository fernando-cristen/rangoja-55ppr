package br.udesc.ceavi.ppr.rangoja.pedido.canal;

import br.udesc.ceavi.ppr.rangoja.config.GeradorIdentificador;
import br.udesc.ceavi.ppr.rangoja.config.ParametrosPlataforma;
import br.udesc.ceavi.ppr.rangoja.dominio.Cliente;
import br.udesc.ceavi.ppr.rangoja.dominio.Restaurante;
import br.udesc.ceavi.ppr.rangoja.pedido.DadosEntrega;
import br.udesc.ceavi.ppr.rangoja.pedido.Pedido;

import java.util.Objects;

/**
 * FACTORY METHOD — "Criador" abstrato dos pedidos (RF04).
 *
 * <p>{@link #criarPedido} é o algoritmo comum a todos os canais: valida a solicitação, gera o
 * identificador único e delega a instanciação ao método-fábrica {@link #instanciarPedido}, que
 * cada canal (aplicativo, balcão, telefone) implementa devolvendo o seu tipo de {@link Pedido}.</p>
 *
 * <p>O gerador de identificadores e os parâmetros da plataforma chegam pelo construtor
 * (dependências explícitas), em vez de o criador chamar os Singletons diretamente.</p>
 */
public abstract class CriadorPedido {

    private final GeradorIdentificador geradorId;
    protected final ParametrosPlataforma parametros;

    protected CriadorPedido(GeradorIdentificador geradorId, ParametrosPlataforma parametros) {
        this.geradorId = Objects.requireNonNull(geradorId, "geradorId");
        this.parametros = Objects.requireNonNull(parametros, "parametros");
    }

    /** Cria um pedido com entrega. Para canais sem entrega, {@code entrega} deve ser nula. */
    public final Pedido criarPedido(Cliente cliente, Restaurante restaurante, DadosEntrega entrega) {
        Objects.requireNonNull(cliente, "cliente");
        Objects.requireNonNull(restaurante, "restaurante");
        validar(cliente, entrega); // valida antes de gerar o id, para não "queimar" números
        return instanciarPedido(geradorId.proximoId(), cliente, restaurante, entrega);
    }

    /** Cria um pedido sem entrega. */
    public final Pedido criarPedido(Cliente cliente, Restaurante restaurante) {
        return criarPedido(cliente, restaurante, null);
    }

    /** Nome do canal atendido por este criador. */
    public abstract String getCanal();

    /** Regras do canal verificadas antes da criação; lança exceção se a solicitação for inválida. */
    protected abstract void validar(Cliente cliente, DadosEntrega entrega);

    /** O método-fábrica: cada canal decide qual {@link Pedido} concreto instanciar. */
    protected abstract Pedido instanciarPedido(String id, Cliente cliente, Restaurante restaurante,
                                               DadosEntrega entrega);
}
