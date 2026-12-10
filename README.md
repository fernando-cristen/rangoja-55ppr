# RangoJá — Plataforma de Pedidos e Delivery

Projeto da disciplina **55PPR — Padrões de Projeto** (Engenharia de Software, UDESC CEAVI, Prof. Ivens Diego Müller).

Núcleo de domínio de uma plataforma de delivery para restaurantes, lanchonetes e confeitarias do Alto Vale do Itajaí. Aplicação de console em **Java 17+ puro**, sem frameworks nem bibliotecas externas, com dados em memória.

## Integrantes

| Nome | GitHub |
|---|---|
| Fernando Cristen | [@fernando-cristen](https://github.com/fernando-cristen) |

> Trabalho individual.

## Estado das entregas

| Entrega | Escopo | Padrões | Tag |
|---|---|---|---|
| **E1** | RF01 a RF05 | Singleton, Factory Method, Abstract Factory | `v1.0` |
| E2 | RF06 a RF09 | Builder, Adapter, Facade, Decorator | `v2.0` |
| E3 | RF10 a RF14 | Strategy, Template Method, Observer, Command | `v3.0` |

## Como compilar e executar

**IntelliJ IDEA (forma usada na disciplina)**

1. *File → Open* e selecione a pasta do projeto.
2. Garanta um SDK Java 17 ou superior em *File → Project Structure → Project*.
3. Se a pasta `src` não estiver marcada como fonte, clique com o botão direito nela → *Mark Directory as → Sources Root*.
4. Abra `src/br/udesc/ceavi/ppr/rangoja/Main.java` e clique em ▶ ao lado do `main`.

**Linha de comando**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out br.udesc.ceavi.ppr.rangoja.Main
```

No Windows (PowerShell):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -Dstdout.encoding=UTF-8 -cp out br.udesc.ceavi.ppr.rangoja.Main
```

A classe `Main` monta as dependências e executa um **roteiro de demonstração** (`RoteiroDemonstracao`) que passa por todos os requisitos e padrões da entrega, incluindo os casos de erro. Ao iniciar, escolha **1** para rodar tudo de uma vez ou **2** para avançar seção por seção com Enter. Cada seção mostra no título o padrão demonstrado e a classe onde ele está no código.

## Funcionalidades (E1)

| RF | O que faz | Onde |
|---|---|---|
| RF01 | Cadastro de restaurantes e itens de cardápio (nome, descrição, preço, categoria, tempo de preparo), com validação | `catalogo/CatalogoRestaurantes`, `dominio/` |
| RF02 | Pedidos com um ou mais itens; subtotal, taxas, total e tempo estimado de preparo | `pedido/Pedido`, `pedido/ItemPedido` |
| RF03 | Configuração global (taxa de serviço, raio máximo de entrega, taxas de entrega e de atendimento) e ids `PED-000001`, `PED-000002`... seguros entre threads | `config/` (**Singleton**) |
| RF04 | Pedidos por canal: **aplicativo** (entrega dentro do raio), **balcão** (sem entrega) e **telefone** (entrega + taxa de atendimento, exige telefone do cliente) | `pedido/canal/` (**Factory Method**) |
| RF05 | Pagamento pelos provedores **PagFácil** e **Banco do Vale**, cada um com antifraude, processador e comprovante próprios e compatíveis entre si | `pagamento/` (**Abstract Factory**) |

### Regras de negócio implementadas

- Taxa de serviço: percentual da configuração global (5% por padrão), copiado para o pedido no momento da criação.
- Taxa de entrega: R$ 4,00 + R$ 1,50 por km; endereços acima do raio máximo (8 km por padrão) são recusados.
- Telefone: taxa de atendimento de R$ 2,50 e telefone do cliente obrigatório.
- Balcão: nunca tem entrega.
- Um pedido só aceita itens do cardápio do próprio restaurante e não pode ser alterado depois de pago.
- PagFácil: antifraude recusa pedidos acima de R$ 300,00.
- Banco do Vale (Pix): antifraude exige CPF do pagador e recusa valores acima de R$ 1.000,00.

### Valores monetários

Todos os valores usam `BigDecimal` com 2 casas e arredondamento `HALF_EVEN` (classe `util/Dinheiro`), evitando os erros de precisão do `double`.

## Documentação

- [`docs/padroes.md`](docs/padroes.md): cada padrão com problema, participantes, diagrama, alternativa descartada, e a discussão sobre os riscos do Singleton.
- [`docs/diagrama-classes.md`](docs/diagrama-classes.md): diagrama de classes geral (Mermaid).
- [`docs/solid.md`](docs/solid.md): princípios SOLID materializados no código, com exemplos.

## Estrutura

```
src/br/udesc/ceavi/ppr/rangoja/
├── Main.java                  ponto de composição (único lugar que chama getInstance())
├── RoteiroDemonstracao.java   roteiro que exercita RF01–RF05
├── catalogo/                  RF01
├── config/                    RF03 — Singletons e suas interfaces
├── dominio/                   Restaurante, ItemCardapio, Categoria, Cliente
├── pedido/                    RF02 — Pedido e produtos do Factory Method
│   └── canal/                 RF04 — criadores do Factory Method
├── pagamento/                 RF05 — Abstract Factory e produtos abstratos
│   ├── pagfacil/              família PagFácil
│   └── bancodovale/           família Banco do Vale
└── util/                      Dinheiro (BigDecimal)
```

## Declaração de uso de IA

Este trabalho foi desenvolvido com apoio de uma ferramenta de IA generativa, usada para gerar o código, a documentação e os diagramas a partir do enunciado da disciplina. O integrante revisou, executou e é responsável por todo o conteúdo, e está apto a explicar qualquer parte do código.
