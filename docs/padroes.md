# Padrões de projeto — RangoJá

Caminho base do código: `src/br/udesc/ceavi/ppr/rangoja/` (abreviado como `…/` abaixo).

| # | Padrão | Categoria | Requisito | Entrega |
|---|---|---|---|---|
| 1 | Singleton | Criacional | RF03 | E1 |
| 2 | Factory Method | Criacional | RF04 | E1 |
| 3 | Abstract Factory | Criacional | RF05 | E1 |

---

## 1. Singleton — configuração global e gerador de identificadores (RF03)

### Problema

A plataforma tem dados que precisam existir **uma única vez**:

- **Configuração global** (taxa de serviço, raio máximo de entrega, taxas de entrega e de atendimento). Se cada parte do sistema tivesse sua própria cópia, uma alteração feita pelo administrador valeria em um lugar e não em outro.
- **Gerador de identificadores de pedido** (`PED-000001`, `PED-000002`...). Duas instâncias com contadores próprios gerariam ids **repetidos**, quebrando a unicidade, inclusive quando pedidos chegam ao mesmo tempo por canais diferentes (threads diferentes).

### Participantes

| Classe | Caminho | Papel |
|---|---|---|
| `ConfiguracaoPlataforma` | `…/config/ConfiguracaoPlataforma.java` | Singleton com **inicialização ansiosa** (`private static final INSTANCIA = new …`). Campos `volatile` e setters com validação. |
| `GeradorIdPedido` | `…/config/GeradorIdPedido.java` | Singleton com **inicialização preguiçosa** e `getInstance()` **synchronized**. Contador `AtomicLong`. |
| `ParametrosPlataforma` | `…/config/ParametrosPlataforma.java` | Interface somente leitura implementada pela configuração; é dela que os clientes dependem. |
| `GeradorIdentificador` | `…/config/GeradorIdentificador.java` | Interface implementada pelo gerador. |
| `Main` | `…/Main.java` | Ponto de composição: **único** lugar que chama `getInstance()`. |

Os dois Singletons seguem a forma clássica exigida: construtor `private`, campo `static` com a instância e método `getInstance()`. Usamos as duas variantes seguras para threads de propósito:

- **Ansiosa** (`ConfiguracaoPlataforma`): a JVM garante que a inicialização de classe acontece uma única vez e de forma segura entre threads. É simples e a configuração é sempre necessária, então não há ganho em adiar.
- **`synchronized`** (`GeradorIdPedido`): só uma thread por vez entra em `getInstance()`, então duas threads nunca criam duas instâncias. Além disso, `proximoId()` usa `AtomicLong.incrementAndGet()`, para que **dois pedidos simultâneos nunca recebam o mesmo número**. O roteiro de demonstração prova isso com 8 threads gerando 500 ids cada (4000 ids distintos, 1 instância).

### Diagrama

```mermaid
classDiagram
    class ParametrosPlataforma {
        <<interface>>
        +getTaxaServicoPercentual() BigDecimal
        +getRaioMaximoEntregaKm() BigDecimal
        +getTaxaEntregaBase() BigDecimal
        +getTaxaEntregaPorKm() BigDecimal
        +getTaxaAtendimentoTelefone() BigDecimal
    }
    class ConfiguracaoPlataforma {
        <<Singleton>>
        -INSTANCIA$ ConfiguracaoPlataforma
        -volatile taxaServicoPercentual BigDecimal
        -volatile raioMaximoEntregaKm BigDecimal
        -ConfiguracaoPlataforma()
        +getInstance()$ ConfiguracaoPlataforma
        +setTaxaServicoPercentual(BigDecimal)
        +setRaioMaximoEntregaKm(BigDecimal)
    }
    class GeradorIdentificador {
        <<interface>>
        +proximoId() String
    }
    class GeradorIdPedido {
        <<Singleton>>
        -instancia$ GeradorIdPedido
        -contador AtomicLong
        -GeradorIdPedido()
        +getInstance()$ GeradorIdPedido
        +proximoId() String
    }
    class Main {
        +main(String[])$
    }
    class CriadorPedido {
        <<abstract>>
        #CriadorPedido(GeradorIdentificador, ParametrosPlataforma)
    }
    ParametrosPlataforma <|.. ConfiguracaoPlataforma
    GeradorIdentificador <|.. GeradorIdPedido
    Main ..> ConfiguracaoPlataforma : getInstance()
    Main ..> GeradorIdPedido : getInstance()
    Main ..> CriadorPedido : injeta pelo construtor
    CriadorPedido --> ParametrosPlataforma
    CriadorPedido --> GeradorIdentificador
```

### Alternativa descartada

**Classe utilitária com tudo `static`** (`Configuracao.taxaServico`, `GeradorId.proximo()`). Também garante "um só", mas não implementa interface, não pode ser passada como parâmetro nem substituída em teste, e obriga todo cliente a se acoplar ao nome concreto da classe. Com o Singleton, a instância implementa `ParametrosPlataforma`/`GeradorIdentificador` e pode ser **injetada**, que é a base de como evitamos a dependência escondida (seção abaixo).

Também consideramos o *double-checked locking* com `volatile` e o *holder idiom*; ficamos com as duas formas mais simples pedidas no enunciado (ansiosa e `synchronized`), já que `getInstance()` é chamado só uma vez, no `Main`, e o custo do `synchronized` é irrelevante.

### Riscos do Singleton e como evitamos a dependência escondida

O Singleton é o padrão criacional mais criticado, e com razão. Os riscos que identificamos:

1. **Dependência escondida.** Se `Pedido` ou `CriadorPedido` chamassem `ConfiguracaoPlataforma.getInstance()` lá dentro, a assinatura dos construtores não mostraria que eles dependem da configuração. Quem lê ou usa a classe não percebe a dependência, e ela só aparece em tempo de execução.
2. **Estado global mutável.** Qualquer parte do código pode alterar a configuração e afetar todas as outras, o que dificulta entender "quem mudou o quê".
3. **Testes difíceis.** O estado do Singleton sobrevive entre testes (o contador de ids continua de onde parou) e não dá para trocá-lo por uma versão de teste se o código chama `getInstance()` diretamente.
4. **Acoplamento à classe concreta** e violação do princípio da responsabilidade única (a classe cuida da regra de negócio *e* de controlar quantas instâncias existem).
5. **Concorrência.** Uma implementação ingênua (`if (instancia == null) instancia = new …` sem sincronização) pode criar duas instâncias; um contador `long` comum pode gerar ids repetidos.
6. **Reflexão/serialização** podem burlar o construtor privado (não tratamos, pois as classes não são `Serializable` e o projeto não usa reflexão).

**Como mitigamos:**

- **Injeção pelo construtor a partir de um único ponto de composição.** Só `Main` chama `getInstance()`. Os criadores de pedido recebem `GeradorIdentificador` e `ParametrosPlataforma` pelo construtor (`…/pedido/canal/CriadorPedido.java`), e `RoteiroDemonstracao` recebe tudo pelo construtor. A dependência fica **visível na assinatura**.
- **Dependência de interfaces, não do Singleton.** Os clientes conhecem `ParametrosPlataforma` (somente leitura) e `GeradorIdentificador`. Em um teste, basta passar uma implementação simples (por exemplo, um gerador que sempre devolve `PED-TESTE`) sem tocar no Singleton.
- **Escrita restrita.** Como a interface injetada é só de leitura, os criadores e pedidos **não conseguem** alterar a configuração; só quem tem a referência concreta (o `Main`/roteiro, papel do "administrador") consegue. Os setters validam os valores (taxa de 0 a 30%, raio de 1 a 50 km).
- **Pedidos não guardam referência à configuração.** O criador copia a taxa de serviço e calcula a taxa de entrega no momento da criação. Assim, mudar a configuração depois afeta só os pedidos novos, e um pedido já criado não muda de valor "sozinho".
- **Thread safety explícita**: inicialização ansiosa, `getInstance()` `synchronized`, campos `volatile` e `AtomicLong`.

---

## 2. Factory Method — criação de pedidos por canal de venda (RF04)

### Problema

Um pedido pode chegar pelo **aplicativo**, pelo **balcão** ou pelo **telefone**, e cada canal tem regras próprias:

| Canal | Entrega | Validação | Taxas |
|---|---|---|---|
| Aplicativo | sim | endereço obrigatório e dentro do raio máximo | serviço + entrega |
| Balcão | **não** | não pode ter endereço | serviço |
| Telefone | sim | endereço dentro do raio **e** telefone do cliente | serviço + entrega + **atendimento** |

Sem o padrão, o código que cria pedidos teria um `switch (canal)` que cresce a cada canal novo (iFood, totem, WhatsApp...) e mistura regras de todos os canais em um só lugar. Ao mesmo tempo, todos os canais compartilham o mesmo roteiro de criação: validar, gerar o id único e só então instanciar o pedido.

### Participantes

| Papel no padrão | Classe | Caminho |
|---|---|---|
| Criador abstrato | `CriadorPedido` | `…/pedido/canal/CriadorPedido.java` |
| Criador intermediário (regras de entrega compartilhadas) | `CriadorPedidoComEntrega` | `…/pedido/canal/CriadorPedidoComEntrega.java` |
| Criadores concretos | `CriadorPedidoAplicativo`, `CriadorPedidoBalcao`, `CriadorPedidoTelefone` | `…/pedido/canal/` |
| Produto | `Pedido` (abstrato) | `…/pedido/Pedido.java` |
| Produto intermediário | `PedidoComEntrega` | `…/pedido/PedidoComEntrega.java` |
| Produtos concretos | `PedidoAplicativo`, `PedidoBalcao`, `PedidoTelefone` | `…/pedido/` |

`CriadorPedido.criarPedido(...)` é `final` e define o algoritmo comum: valida (`validar`, específico do canal), gera o id e chama o **método-fábrica** `instanciarPedido(...)`, que cada canal implementa devolvendo o seu `Pedido`. A validação acontece **antes** de gerar o id, então uma solicitação recusada não "queima" números da sequência.

### Diagrama

```mermaid
classDiagram
    class CriadorPedido {
        <<abstract>>
        -geradorId GeradorIdentificador
        #parametros ParametrosPlataforma
        +criarPedido(Cliente, Restaurante, DadosEntrega) Pedido
        +criarPedido(Cliente, Restaurante) Pedido
        +getCanal()* String
        #validar(Cliente, DadosEntrega)*
        #instanciarPedido(String, Cliente, Restaurante, DadosEntrega)* Pedido
    }
    class CriadorPedidoComEntrega {
        <<abstract>>
        #validar(Cliente, DadosEntrega)
        #calcularTaxaEntrega(DadosEntrega) BigDecimal
    }
    class CriadorPedidoAplicativo {
        #instanciarPedido(...) Pedido
    }
    class CriadorPedidoTelefone {
        #validar(Cliente, DadosEntrega)
        #instanciarPedido(...) Pedido
    }
    class CriadorPedidoBalcao {
        #validar(Cliente, DadosEntrega)
        #instanciarPedido(...) Pedido
    }
    class Pedido {
        <<abstract>>
        +adicionarItem(ItemCardapio, int)
        +getSubtotal() BigDecimal
        +getTaxaServico() BigDecimal
        +getTaxaEntrega()* BigDecimal
        +getTaxaAtendimento() BigDecimal
        +getTotal() BigDecimal
        +getCanal()* String
    }
    class PedidoComEntrega {
        <<abstract>>
        -dadosEntrega DadosEntrega
        -taxaEntrega BigDecimal
    }
    class PedidoAplicativo
    class PedidoTelefone {
        -taxaAtendimento BigDecimal
    }
    class PedidoBalcao

    CriadorPedido <|-- CriadorPedidoComEntrega
    CriadorPedidoComEntrega <|-- CriadorPedidoAplicativo
    CriadorPedidoComEntrega <|-- CriadorPedidoTelefone
    CriadorPedido <|-- CriadorPedidoBalcao
    Pedido <|-- PedidoComEntrega
    PedidoComEntrega <|-- PedidoAplicativo
    PedidoComEntrega <|-- PedidoTelefone
    Pedido <|-- PedidoBalcao
    CriadorPedido ..> Pedido : cria
    CriadorPedidoAplicativo ..> PedidoAplicativo : cria
    CriadorPedidoTelefone ..> PedidoTelefone : cria
    CriadorPedidoBalcao ..> PedidoBalcao : cria
```

### Alternativa descartada

**Simple Factory com `switch`** (`FabricaPedido.criar(CanalVenda canal, ...)` com um `case` por canal). Seria uma classe só, mas concentraria as validações e as taxas de todos os canais em um método que precisaria ser editado a cada canal novo (fere o princípio aberto/fechado e o requisito não funcional de evitar `switch` extenso). Com o Factory Method, um canal novo é **uma subclasse nova de `CriadorPedido` e uma de `Pedido`**, sem alterar as existentes.

Também descartamos **um único `Pedido` com um campo `canal` e `if`s nos cálculos** (`if (canal == TELEFONE) total += taxaAtendimento`): as regras de cada canal ficariam espalhadas por todos os métodos de `Pedido`.

---

## 3. Abstract Factory — provedores de pagamento (RF05)

### Problema

O pagamento envolve **três objetos que precisam ser do mesmo provedor**:

1. o **validador antifraude**, que analisa o pedido e emite um protocolo;
2. o **processador de pagamento**, que só cobra com um protocolo de antifraude do próprio provedor;
3. o **gerador de comprovante**, que só emite comprovante de uma transação do próprio provedor, no layout dele.

Misturar, por exemplo, o antifraude do PagFácil com o processador do Banco do Vale geraria uma cobrança sem análise válida. Precisamos garantir que o código cliente use sempre uma **família consistente** e possa trocar de provedor sem conhecer as classes concretas.

Os dois provedores implementados têm regras diferentes de verdade:

| Provedor | Antifraude | Processador | Comprovante |
|---|---|---|---|
| **PagFácil** (carteira digital) | recusa pedidos acima de R$ 300,00 | código `PF-XXXXXXXX` | uma linha, estilo notificação |
| **Banco do Vale** (Pix, cooperativa regional) | exige CPF e recusa acima de R$ 1.000,00 | identificador `E2E-BDV-AAAAMMDD-NNNN` | layout bancário com CPF mascarado |

### Participantes

| Papel no padrão | Classe | Caminho |
|---|---|---|
| Fábrica abstrata | `FabricaPagamento` | `…/pagamento/FabricaPagamento.java` |
| Fábricas concretas | `PagFacilFactory`, `BancoDoValeFactory` | `…/pagamento/pagfacil/`, `…/pagamento/bancodovale/` |
| Produtos abstratos | `ValidadorAntifraude`, `ProcessadorPagamento`, `GeradorComprovante` | `…/pagamento/` |
| Produtos concretos (PagFácil) | `AntifraudePagFacil`, `ProcessadorPagFacil`, `ComprovantePagFacil` | `…/pagamento/pagfacil/` |
| Produtos concretos (Banco do Vale) | `AntifraudeBancoDoVale`, `ProcessadorBancoDoVale`, `ComprovanteBancoDoVale` | `…/pagamento/bancodovale/` |
| Cliente | `ServicoPagamento` | `…/pagamento/ServicoPagamento.java` |
| Dados trocados entre produtos | `AnaliseAntifraude`, `TransacaoPagamento`, `Comprovante` (records) | `…/pagamento/` |

Os produtos concretos são **package-private**: fora do pacote do provedor só é possível obtê-los pela fábrica. Cada produto verifica, com `CompatibilidadeProvedor`, se os dados recebidos vieram da própria família; o roteiro de demonstração mostra a mistura sendo recusada. O `ServicoPagamento` recebe **uma** fábrica pelo construtor e cria os três objetos a partir dela, então, usando o serviço, a mistura nunca acontece.

### Diagrama

```mermaid
classDiagram
    class FabricaPagamento {
        <<interface>>
        +getNomeProvedor() String
        +criarValidadorAntifraude() ValidadorAntifraude
        +criarProcessador() ProcessadorPagamento
        +criarGeradorComprovante() GeradorComprovante
    }
    class PagFacilFactory
    class BancoDoValeFactory
    class ValidadorAntifraude {
        <<interface>>
        +analisar(Pedido) AnaliseAntifraude
    }
    class ProcessadorPagamento {
        <<interface>>
        +processar(Pedido, AnaliseAntifraude) TransacaoPagamento
    }
    class GeradorComprovante {
        <<interface>>
        +gerar(Pedido, TransacaoPagamento) Comprovante
    }
    class AntifraudePagFacil
    class ProcessadorPagFacil
    class ComprovantePagFacil
    class AntifraudeBancoDoVale
    class ProcessadorBancoDoVale
    class ComprovanteBancoDoVale
    class ServicoPagamento {
        -fabrica FabricaPagamento
        +pagar(Pedido) Comprovante
    }

    FabricaPagamento <|.. PagFacilFactory
    FabricaPagamento <|.. BancoDoValeFactory
    ValidadorAntifraude <|.. AntifraudePagFacil
    ValidadorAntifraude <|.. AntifraudeBancoDoVale
    ProcessadorPagamento <|.. ProcessadorPagFacil
    ProcessadorPagamento <|.. ProcessadorBancoDoVale
    GeradorComprovante <|.. ComprovantePagFacil
    GeradorComprovante <|.. ComprovanteBancoDoVale
    PagFacilFactory ..> AntifraudePagFacil : cria
    PagFacilFactory ..> ProcessadorPagFacil : cria
    PagFacilFactory ..> ComprovantePagFacil : cria
    BancoDoValeFactory ..> AntifraudeBancoDoVale : cria
    BancoDoValeFactory ..> ProcessadorBancoDoVale : cria
    BancoDoValeFactory ..> ComprovanteBancoDoVale : cria
    ServicoPagamento --> FabricaPagamento
    ServicoPagamento ..> ValidadorAntifraude
    ServicoPagamento ..> ProcessadorPagamento
    ServicoPagamento ..> GeradorComprovante
```

### Alternativa descartada

**Três Factory Methods (ou três Simple Factories) independentes**, uma para cada tipo de objeto (`FabricaAntifraude.criar(provedor)`, `FabricaProcessador.criar(provedor)`, `FabricaComprovante.criar(provedor)`). Cada uma seria simples, mas nada impediria o cliente de pedir o antifraude de um provedor e o processador de outro: a consistência da família ficaria por conta de quem chama. A Abstract Factory agrupa a criação da família em **um único objeto**, e trocar de provedor é trocar uma única referência.

Também descartamos **um `if (provedor == ...)` dentro de `ServicoPagamento`**, que acoplaria o serviço a todos os provedores e exigiria alterá-lo a cada provedor novo. Hoje, um provedor novo é um pacote novo com uma fábrica e três produtos, sem mudar nenhuma classe existente.

---

## Diagrama de classes geral

Ver [`diagrama-classes.md`](diagrama-classes.md).
