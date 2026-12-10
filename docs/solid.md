# Princípios SOLID no RangoJá

Onde cada princípio aparece no código da Entrega 1. Caminho base: `src/br/udesc/ceavi/ppr/rangoja/` (`…/`).

## O — Aberto/Fechado (Open/Closed)

> O código deve estar aberto para extensão e fechado para modificação.

**Exemplo 1: canal de venda novo.** Para aceitar pedidos por um totem de autoatendimento, criamos `CriadorPedidoTotem extends CriadorPedido` e `PedidoTotem extends Pedido`. Nenhuma classe existente muda: `CriadorPedido.criarPedido(...)` continua igual e chama o novo `instanciarPedido(...)` por polimorfismo.

```java
// …/pedido/canal/CriadorPedido.java
public final Pedido criarPedido(Cliente cliente, Restaurante restaurante, DadosEntrega entrega) {
    validar(cliente, entrega);                                     // regra do canal (subclasse)
    return instanciarPedido(geradorId.proximoId(), cliente, restaurante, entrega); // método-fábrica
}
```

**Exemplo 2: provedor de pagamento novo.** Um provedor "PixCoop" é um pacote novo `…/pagamento/pixcoop/` com `PixCoopFactory implements FabricaPagamento` e seus três produtos. `ServicoPagamento` não muda, porque não tem nenhum `if (provedor == ...)`.

## D — Inversão de Dependência (Dependency Inversion)

> Módulos de alto nível não devem depender de módulos de baixo nível; ambos dependem de abstrações.

**Exemplo 1: pagamento.** `ServicoPagamento` (regra de alto nível: antifraude → cobrança → comprovante) depende só das interfaces `FabricaPagamento`, `ValidadorAntifraude`, `ProcessadorPagamento` e `GeradorComprovante`. As classes concretas de cada provedor são *package-private*: o serviço nem consegue enxergá-las.

```java
// …/pagamento/ServicoPagamento.java
public ServicoPagamento(FabricaPagamento fabrica) { ... }   // recebe a abstração
```

**Exemplo 2: Singletons injetados.** `CriadorPedido` depende de `GeradorIdentificador` e `ParametrosPlataforma` (interfaces), recebidas pelo construtor, e não de `GeradorIdPedido.getInstance()` / `ConfiguracaoPlataforma.getInstance()`. Só o `Main` conhece as classes concretas. É assim que evitamos a dependência escondida do Singleton (ver `padroes.md`).

## Outros princípios presentes

- **S — Responsabilidade Única.** Cada classe tem um motivo para mudar: `CatalogoRestaurantes` cadastra, `Pedido` calcula valores, `CriadorPedido*` aplica as regras de criação de cada canal, `ServicoPagamento` conduz o pagamento, `Dinheiro` arredonda e formata valores.
- **L — Substituição de Liskov.** Qualquer `Pedido` (aplicativo, balcão, telefone) pode ser pago pelo mesmo `ServicoPagamento.pagar(Pedido)`, e qualquer `FabricaPagamento` pode ser passada ao serviço, sem que o código cliente precise saber qual é.
- **I — Segregação de Interface.** `ParametrosPlataforma` expõe só leitura; os setters ficam na classe concreta `ConfiguracaoPlataforma`. Quem só precisa ler a configuração (os criadores) não recebe métodos de escrita.
