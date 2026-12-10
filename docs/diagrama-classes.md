# Diagrama de classes geral — Entrega 1

Visão geral do núcleo do RangoJá na E1 (RF01 a RF05). Os diagramas detalhados de cada padrão estão em [`padroes.md`](padroes.md).

```mermaid
classDiagram
    direction LR

    %% ---------- Composição ----------
    class Main {
        +main(String[])$
    }
    class RoteiroDemonstracao {
        +executar()
    }

    %% ---------- RF03 Singleton ----------
    class ParametrosPlataforma {
        <<interface>>
    }
    class GeradorIdentificador {
        <<interface>>
        +proximoId() String
    }
    class ConfiguracaoPlataforma {
        <<Singleton>>
        +getInstance()$ ConfiguracaoPlataforma
    }
    class GeradorIdPedido {
        <<Singleton>>
        +getInstance()$ GeradorIdPedido
    }

    %% ---------- RF01 Domínio e catálogo ----------
    class CatalogoRestaurantes {
        +cadastrarRestaurante(String, String) Restaurante
        +cadastrarItem(Restaurante, ...) ItemCardapio
        +buscarRestaurante(String) Optional
    }
    class Restaurante {
        -nome String
        -endereco String
        +adicionarItem(ItemCardapio)
        +possuiItem(ItemCardapio) boolean
    }
    class ItemCardapio {
        -nome String
        -descricao String
        -preco BigDecimal
        -tempoPreparoMinutos int
    }
    class Categoria {
        <<enumeration>>
        LANCHE
        PIZZA
        PRATO
        BEBIDA
        SOBREMESA
        CONFEITARIA
    }
    class Cliente {
        -nome String
        -telefone String
        -cpf String
    }

    %% ---------- RF02 / RF04 Pedidos (Factory Method) ----------
    class CriadorPedido {
        <<abstract>>
        +criarPedido(Cliente, Restaurante, DadosEntrega) Pedido
        #instanciarPedido(...)* Pedido
    }
    class CriadorPedidoComEntrega {
        <<abstract>>
    }
    class CriadorPedidoAplicativo
    class CriadorPedidoTelefone
    class CriadorPedidoBalcao
    class Pedido {
        <<abstract>>
        -id String
        +adicionarItem(ItemCardapio, int)
        +getSubtotal() BigDecimal
        +getTotal() BigDecimal
        +registrarPagamento(Comprovante)
    }
    class PedidoComEntrega {
        <<abstract>>
    }
    class PedidoAplicativo
    class PedidoTelefone
    class PedidoBalcao
    class ItemPedido {
        -quantidade int
        +getSubtotal() BigDecimal
    }
    class DadosEntrega {
        <<record>>
        endereco String
        distanciaKm BigDecimal
    }

    %% ---------- RF05 Pagamento (Abstract Factory) ----------
    class ServicoPagamento {
        +pagar(Pedido) Comprovante
    }
    class FabricaPagamento {
        <<interface>>
        +criarValidadorAntifraude() ValidadorAntifraude
        +criarProcessador() ProcessadorPagamento
        +criarGeradorComprovante() GeradorComprovante
    }
    class PagFacilFactory
    class BancoDoValeFactory
    class ValidadorAntifraude {
        <<interface>>
    }
    class ProcessadorPagamento {
        <<interface>>
    }
    class GeradorComprovante {
        <<interface>>
    }
    class Comprovante {
        <<record>>
    }

    %% ---------- Relações ----------
    Main ..> ConfiguracaoPlataforma : getInstance()
    Main ..> GeradorIdPedido : getInstance()
    Main ..> RoteiroDemonstracao : cria e injeta
    RoteiroDemonstracao --> CatalogoRestaurantes
    RoteiroDemonstracao --> CriadorPedido
    RoteiroDemonstracao ..> ServicoPagamento

    ParametrosPlataforma <|.. ConfiguracaoPlataforma
    GeradorIdentificador <|.. GeradorIdPedido

    CatalogoRestaurantes o-- "*" Restaurante
    Restaurante *-- "*" ItemCardapio
    ItemCardapio --> Categoria

    CriadorPedido --> GeradorIdentificador
    CriadorPedido --> ParametrosPlataforma
    CriadorPedido <|-- CriadorPedidoComEntrega
    CriadorPedidoComEntrega <|-- CriadorPedidoAplicativo
    CriadorPedidoComEntrega <|-- CriadorPedidoTelefone
    CriadorPedido <|-- CriadorPedidoBalcao
    CriadorPedido ..> Pedido : cria

    Pedido <|-- PedidoComEntrega
    PedidoComEntrega <|-- PedidoAplicativo
    PedidoComEntrega <|-- PedidoTelefone
    Pedido <|-- PedidoBalcao
    Pedido --> Cliente
    Pedido --> Restaurante
    Pedido *-- "1..*" ItemPedido
    ItemPedido --> ItemCardapio
    PedidoComEntrega --> DadosEntrega
    Pedido --> "0..1" Comprovante

    ServicoPagamento --> FabricaPagamento
    FabricaPagamento <|.. PagFacilFactory
    FabricaPagamento <|.. BancoDoValeFactory
    FabricaPagamento ..> ValidadorAntifraude : cria
    FabricaPagamento ..> ProcessadorPagamento : cria
    FabricaPagamento ..> GeradorComprovante : cria
    GeradorComprovante ..> Comprovante : gera
```
