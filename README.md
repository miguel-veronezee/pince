# PINCE: Plataforma Integrada de Controle de Estoque

**Trabalho Final Integrado: Programação II · Engenharia de Software I · Banco de Dados II**

Ciência da Computação · UNOESC São Miguel do Oeste · 2026

| Integrante | Matrícula |
|---|---|
| André Gabriel Sikorski Boeno | 438957 |
| Ismael Stefanello Signor | 453522 |
| Matheus Guaresi Furlan | 448865 |
| Miguel Veroneze Rodrigues | 446131 |

> Controle de almoxarifado: produtos, lotes, entradas, saídas e compras, com o responsável e o setor registrados em cada movimentação.

Repositório: [miguel-veronezee/pince](https://github.com/miguel-veronezee/pince)

*Este README é a apresentação: cada seção numerada é um slide.*

---

## 1. Roteiro

| Parte | Slides |
|---|---|
| O problema e a ideia central | [3](#3-o-problema) a [6](#6-o-pince-em-números) |
| Modelo de negócio | [7](#7-modelo-de-negócio-perfis) a [10](#10-modelo-de-negócio-limites-do-escopo) |
| Planejamento e requisitos | [11](#11-planejamento-método-kanban) a [14](#14-requisitos-não-funcionais-e-onde-cada-um-é-garantido) |
| Aplicação em Java | [15](#15-tecnologias) a [35](#35-recursos-adicionais) |
| Sistema em uso (telas e demonstração) | [36](#36-tela-acesso-ao-sistema) a [44](#44-demonstração-pela-interface-22) |
| Banco de dados | [45](#45-banco-de-dados-modelo-relacional) a [59](#59-demonstração-o-banco-protege-sozinho) |
| Relatórios (SELECTs) | [60](#60-relatórios-visão-geral) a [63](#63-relatórios-3-4-e-5) |
| Modelagem UML | [64](#64-uml-casos-de-uso) a [71](#71-uml-classes) |
| Execução e documentação | [72](#72-como-executar) a [74](#74-documentação-complementar) |

---

## 2. Guia de leitura por disciplina

| Disciplina | Tema | Slides |
|---|---|---|
| Todas | Telas e demonstração | [36](#36-tela-acesso-ao-sistema) a [44](#44-demonstração-pela-interface-22) |
| Todas | Modelo de negócio | [7](#7-modelo-de-negócio-perfis) a [10](#10-modelo-de-negócio-limites-do-escopo) |
| Todas | UML e SELECTs | [64](#64-uml-casos-de-uso) a [71](#71-uml-classes), [60](#60-relatórios-visão-geral) a [63](#63-relatórios-3-4-e-5) |
| Programação II | Encapsulamento, herança, polimorfismo | [18](#18-programação-orientada-a-objetos-encapsulamento) a [21](#21-polimorfismo-no-código) |
| Programação II | Records, enums, streams, injeção de dependências | [22](#22-programação-orientada-a-objetos-records-e-imutabilidade) a [25](#25-injeção-de-dependências) |
| Programação II | Validação, `Decimal`, exceções, transações | [26](#26-validação-no-servidor) a [29](#29-transações-com-transactional) |
| Programação II | Segurança em Java e testes | [30](#30-segurança-em-java-autenticação) a [32](#32-testes-automatizados-junit-5) |
| Programação II | JavaDoc, persistência, extras | [33](#33-javadoc-e-convenções-java) a [35](#35-recursos-adicionais) |
| Engenharia de Software I | Kanban, Git, requisitos | [11](#11-planejamento-método-kanban) a [14](#14-requisitos-não-funcionais-e-onde-cada-um-é-garantido) |
| Banco de Dados II | Modelo e normalização | [45](#45-banco-de-dados-modelo-relacional) e [46](#46-banco-de-dados-normalização) |
| Banco de Dados II | Scripts, views, triggers, procedures | [47](#47-scripts-de-criação-migrações-flyway) a [56](#56-stored-procedures-registrarsaida-trechos) |
| Banco de Dados II | Privilégios, backup, demonstração | [57](#57-usuários-grupos-e-privilégios) a [59](#59-demonstração-o-banco-protege-sozinho) |

---

## 3. O problema

Sem um sistema de controle, um almoxarifado sofre com três falhas:

1. O **saldo registrado diverge do saldo físico**.
2. A **origem de uma retirada não é rastreável**: ninguém sabe quem levou, nem para qual setor.
3. A **reposição só é percebida quando o material acaba**.

---

## 4. O objetivo

Organizar o fluxo do almoxarifado, **do cadastro do produto à compra e à distribuição aos setores**, integrando as três disciplinas:

| Disciplina | Contribuição |
|---|---|
| **Programação II** | Orientação a objetos, persistência e documentação de código |
| **Engenharia de Software I** | Requisitos, modelagem UML e planejamento |
| **Banco de Dados II** | Modelo relacional, SQL avançado, segurança e backup |

O projeto evolui o trabalho de Banco de Dados I.

---

## 5. A ideia central: a regra protegida em três camadas

*"Nunca retirar mais do que existe, nunca duplicar um lançamento, nunca apagar o histórico."*

```mermaid
flowchart LR
    U["Usuário<br/>(navegador)"] --> J["<b>Java</b><br/>objetos que protegem<br/>o próprio estado<br/>Programação II"]
    J --> B["<b>PostgreSQL</b><br/>procedures, triggers,<br/>constraints, privilégios<br/>Banco de Dados II"]
    R["<b>Requisitos, UML, Kanban</b><br/>Engenharia de Software I"] -.define o que construir.-> J
    R -.define o que construir.-> B
```

Se uma camada for contornada, a seguinte ainda barra a operação. A demonstração mostra isso funcionando ([59](#59-demonstração-o-banco-protege-sozinho)).

---

## 6. O PINCE em números

| | |
|---|---|
| **24** tabelas em 3FN | **2** stored procedures |
| **4** triggers | **9** views |
| **6** migrações versionadas (Flyway) | **5** relatórios, com exportação CSV |
| **3** perfis na aplicação · **2** grupos de privilégio no banco | **5** tipos de diagrama UML |
| **53** testes automatizados (02/12/2026) | Java 21 · Spring Boot · PostgreSQL |

---

## 7. Modelo de negócio: perfis

| Perfil | O que faz |
|---|---|
| **Administrador** | Gerencia usuários, cadastros de apoio e custo inicial. Executa também as operações dos demais |
| **Operador** | Mantém produtos, fornecedores, vínculos e lotes. Registra entradas e saídas |
| **Gestor** | Gerencia pedidos de compra, recebimentos, auditoria e relatórios |
| **Todos os usuários ativos** | Consultam estoque e histórico e alteram a própria senha |

A permissão é checada nos **serviços Java**, não só escondida na tela.

---

## 8. Modelo de negócio: fluxo operacional

```mermaid
flowchart LR
    A["Cadastros<br/>produto · fornecedor · lote"] --> B["Entrada<br/>direta ou por compra"]
    B --> C(("Saldo"))
    C --> D["Saída para<br/>um setor"]
    D --> E["Histórico imutável<br/>responsável · setor · valor"]
    B --> E
    E --> F["Relatórios e CSV"]
    C -. abaixo do mínimo .-> G["Alerta de reposição"]
    G -. gestor decide .-> H["Pedido de compra"]
    H --> B
```

---

## 9. Modelo de negócio: regras principais

- Quantidades positivas, com até **3 casas decimais**. Valores monetários nunca são negativos.
- Saída exige **saldo suficiente, custo conhecido e lote não vencido**.
- Cada operação tem uma **chave UUID**: reenviar os mesmos dados não duplica, e dados diferentes são recusados.
- Itens do pedido só mudam em `ABERTO`. Pedido com recebimento não pode ser cancelado.
- **Movimentações e auditorias não podem ser alteradas nem excluídas.**
- O estoque mínimo sinaliza a reposição, mas **não** cria pedido sozinho.

---

## 10. Modelo de negócio: limites do escopo

**Fora do escopo:** venda, faturamento, devolução, transferência entre lotes e cancelamento do saldo pendente de um pedido parcialmente recebido.

**Não medido:** redução de custos ou de desperdícios.

---

## 11. Planejamento: método Kanban

Quadro físico único para as três disciplinas. Cada cartão tem requisito, responsável, critério de aceite, datas, revisor e evidência.

| Coluna | Critério para entrar | Limite |
|---|---|---|
| A fazer | Necessidade descrita e priorizada | Sem limite |
| Pronto | Objetivo, aceite, responsável e dependências definidos | 5 |
| Em andamento | Alguém está trabalhando | 3 |
| Em revisão | Outro integrante vai conferir | 2 |
| Concluído | Aceite verificado, com evidência | Sem limite |

No limite da coluna: concluir ou revisar antes de começar outra atividade. A cada ciclo, uma demonstração e uma melhoria escolhida.

Detalhes: [planejamento-kanban.md](docs/planejamento/planejamento-kanban.md).

---

## 12. Planejamento: versionamento e tempo de desenvolvimento

Repositório: [miguel-veronezee/pince](https://github.com/miguel-veronezee/pince) · 27 commits, de 12/11 a 02/12/2026, em 8 dias com atividade.

| Período | Entregas registradas no Git |
|---|---|
| 12–13/11 | Organização inicial do projeto |
| 23–25/11 | Login seguro, configurações, temas, relatórios sobre views, índices, backup e Docker |
| 27–30/11 | Diagramas UML, reestruturação visual, banco compartilhado (Supabase) |
| 01–02/12 | Ajustes no banco, correções e testes, tipo `Decimal`, requisitos, JavaDoc, documentação |

---

## 13. Requisitos funcionais

| Área | Funcionalidades | Requisitos |
|---|---|---|
| Cadastros | Produtos, categorias, unidades, localizações, fornecedores, setores, lotes e usuários | RF01–RF10, RF12–RF13 |
| Estoque | Disponibilidade, entrada, saída e histórico por lote | RF11, RF14–RF21, RF29–RF30, RF34–RF35, RF40 |
| Compras | Pedidos, recebimento parcial, estados e auditoria | RF22–RF24, RF38–RF39, RF41 |
| Relatórios | Estoque mínimo, saídas, fornecimento, consumo, CSV | RF25–RF28, RF36–RF37, RF42 |
| Acesso | Login, senha e permissões por perfil | RF31–RF33 |
| Configurações | Aparência e nome da organização | RF43–RF44 |

Cada RF tem regra e **critério de aceite**: [requisitos.md](docs/requisitos/requisitos.md).

---

## 14. Requisitos não funcionais: e onde cada um é garantido

| ID | Requisito | Garantia |
|---|---|---|
| RNF04 | Integridade referencial | Chaves estrangeiras |
| RNF07, RNF25 | Sem saldo negativo nem perda de atualização em concorrência | `FOR UPDATE` nas procedures |
| RNF12 | Terceira Forma Normal | Slide [46](#46-banco-de-dados-normalização) |
| RNF18 | Senhas somente como hash | BCrypt, custo 12 |
| RNF19, RNF20 | Acesso negado sem autorização e consultas parametrizadas | `Acesso.exigir`, `JdbcTemplate` com `?` |
| RNF21 | Auditoria preservada | Triggers de imutabilidade |
| RNF22 | Recuperação testada | Backup e restauração |
| RNF26 | Decimais sem perda de precisão | `Decimal` e `NUMERIC` |

Desempenho (RNF05): **não medido**.

---

## 15. Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 21 | Regras de negócio e aplicação |
| Spring Boot e Spring Security | Rotas, transações e controle de acesso |
| Thymeleaf, HTML, CSS, JavaScript | Interface web |
| JDBC e PostgreSQL | Consultas e persistência |
| Flyway | Migrações do banco (V1 a V6) |
| PlantUML e Mermaid | Diagramas |
| Maven e Docker | Build e imagem |

---

## 16. Arquitetura

<img src="docs/diagramas/png/componentes.png" alt="Arquitetura em componentes" width="760">

---

## 17. Arquitetura: pacotes

| Pacote (`br.edu.unoesc.pince`) | Responsabilidade |
|---|---|
| `web` | Controllers, formatação, tratamento de erros |
| `cadastro`, `estoque`, `compra`, `consulta`, `relatorio`, `configuracao` | Serviço e repositório de cada área |
| `dominio` | Regras independentes da interface: `SaldoEstoque`, `PedidoCompra`, `Decimal`, `Validacao` |
| `seguranca` | Autenticação, perfis e Spring Security |

Persistência com `JdbcTemplate`, **sem entidades JPA**: o SQL é visível e as regras de estoque ficam em procedures.

---

## 18. Programação orientada a objetos: encapsulamento

`SaldoEstoque` guarda a quantidade **privada e sem *setter***. O estado só muda por `adicionar` e `retirar`, que validam e **preservam o saldo se falharem**.

```java
public final class SaldoEstoque {
  private Decimal quantidade;

  public void retirar(Decimal saida) {
    Validacao.quantidade(saida, false);
    if (saida.compareTo(quantidade) > 0)
      throw new RegraNegocioException("Saldo insuficiente para a retirada.");
    quantidade = quantidade.subtract(saida);
  }
}
```

`PedidoCompra` faz o mesmo com o ciclo de vida: `confirmar`, `cancelar`, `atualizarRecebimento`.

---

## 19. Encapsulamento: na prática

**Experimente:** em **Estoque**, registre uma saída **maior que o saldo**.

| O que acontece | Por quê |
|---|---|
| Mensagem *Saldo insuficiente* | `retirar` recusa antes de alterar o atributo privado |
| Nada é gravado | A procedure revalida e a transação não conclui |

Testes: `saldoEncapsuladoNaoAceitaRetiradaInvalida`, `cicloDeVidaPedido`, `pedidoParcialNaoPodeCancelar` ([DominioTest](src/test/java/br/edu/unoesc/pince/DominioTest.java)).

---

## 20. Programação orientada a objetos: herança e polimorfismo

```mermaid
classDiagram
    class Relatorio {
        <<abstract>>
        +preparar(filtro) ConsultaRelatorio
    }
    Relatorio <|-- RelatorioEstoqueMinimo
    Relatorio <|-- RelatorioSaidasPeriodo
    Relatorio <|-- RelatorioProdutosFornecedores
    Relatorio <|-- RelatorioConsumoCategoria
    RelatorioService ..> Relatorio : usa só o contrato
```

`RelatorioService` pagina e exporta **sem saber qual relatório** recebeu. A tela lista os relatórios a partir do serviço.

---

## 21. Polimorfismo: no código

```java
public abstract class Relatorio {
  public abstract ConsultaRelatorio preparar(FiltroRelatorio filtro);
}

@Component
public final class RelatorioEstoqueMinimo extends Relatorio {
  @Override
  public ConsultaRelatorio preparar(FiltroRelatorio filtro) { /* SELECT específico */ }
}
```

```java
var r = encontrar(codigo);          // qualquer Relatorio
var consulta = r.preparar(filtro);  // cada subclasse monta o seu SQL
```

**Para criar um novo relatório:** uma subclasse com `@Component`. Serviço e tela não mudam.

Também usados: enums com comportamento (`TipoCadastro`, `PedidoCompra.Status`), *records* e injeção de dependências. Arquivos: [RelatorioService](src/main/java/br/edu/unoesc/pince/relatorio/RelatorioService.java), [RelatorioEstoqueMinimo](src/main/java/br/edu/unoesc/pince/relatorio/RelatorioEstoqueMinimo.java).

---

## 22. Programação orientada a objetos: records e imutabilidade

```java
public record Item(int produto, Decimal quantidade, Decimal preco, Decimal recebida) {
  public Item {                                  // construtor compacto: valida ao criar
    Validacao.identificador(produto, "Produto");
    Validacao.quantidade(quantidade, false);
    Validacao.dinheiro(preco);
    Validacao.quantidade(recebida, true);
    if (recebida.compareTo(quantidade) > 0)
      throw new RegraNegocioException("Recebimento maior que a quantidade pedida.");
  }
  public Decimal subtotal() { return quantidade.multiply(preco); }
}
```

- **Um item inválido não chega a existir**: a validação roda no construtor.
- Imutável: sem *setters*. O pedido guarda `List.copyOf(itens)`.
- Também são records: `Decimal` e `Acesso.UsuarioAtual`.

---

## 23. Enumerações com comportamento

`PedidoCompra.Status` define as 5 etapas do pedido. `TipoCadastro` é um **catálogo fechado**: cada constante carrega tabela, rótulo, perfil exigido e os campos com limites.

```java
CATEGORIA("categoria", "Categorias", true, true, "ADMINISTRADOR",
    t("nome", "Nome", 60),
    o("descricao", "Descrição", 255)),
UNIDADE("unidade_medida", "Unidades de medida", true, true, "ADMINISTRADOR",
    t("sigla", "Sigla", 10),
    t("nome", "Nome", 50)),
```

- Um único enum atende vários cadastros, sem uma classe por tabela.
- **Nenhum nome de tabela ou coluna vem do navegador**: a rota escolhe uma constante e o SQL usa só o texto dela.

---

## 24. Streams e expressões lambda

```java
public Decimal total() {
  return itens.stream().map(Item::subtotal).reduce(Decimal.ZERO, Decimal::add);
}

// recebimento: o pedido só é RECEBIDO se todos os itens foram recebidos por inteiro
status = itens.stream().allMatch(i -> i.recebida().compareTo(i.quantidade()) == 0)
    ? Status.RECEBIDO : Status.PARCIAL;
```

| Operação | Regra do pedido que expressa |
|---|---|
| `map` + `reduce` | Total do pedido |
| `allMatch` | Todos os itens recebidos: `RECEBIDO` |
| `anyMatch` | Algum item recebido: não pode cancelar |
| `noneMatch` | Nenhum item recebido: continua `PENDENTE` |

---

## 25. Injeção de dependências

O Spring cria os objetos e entrega as dependências pelo **construtor**. As classes não usam `new` para os serviços.

```java
@Service
public class EstoqueService {
  private final JdbcTemplate jdbc;
  private final Acesso acesso;

  public EstoqueService(DataSource ds, Acesso acesso) { /* ... */ }
}

public RelatorioService(List<Relatorio> relatorios, DataSource ds, Acesso acesso) { /* ... */ }
```

- Atributos `final`: a dependência não troca depois de criada.
- `List<Relatorio>` recebe **todas as subclasses** anotadas com `@Component`: é assim que o polimorfismo do slide [21](#21-polimorfismo-no-código) funciona.

---

## 26. Validação no servidor

A tela também valida, mas **o servidor nunca confia no HTML**.

```java
public static String texto(String valor, String campo, int limite) {
  String texto = valor == null ? "" : valor.trim();
  if (texto.isEmpty()) throw new RegraNegocioException(campo + " é obrigatório.");
  if (texto.length() > limite)
    throw new RegraNegocioException(campo + " deve ter no máximo " + limite + " caracteres.");
  return texto;
}
```

| Método de `Validacao` | O que garante |
|---|---|
| `texto`, `opcional` | Obrigatório, sem espaços nas pontas, dentro do limite |
| `identificador` | Id positivo |
| `quantidade`, `dinheiro` | Compatível com `numeric(14,3)` e `numeric(10,2)`, sem arredondar |
| `numero` | Aceita `1.234,56`, `10,5` e `R$` |
| `periodo` | Data inicial não posterior à final |

Testes: `validacaoCadastroNaoDependeDoHtml`, `cnpjAceitaExemploOficialERecusaDigitosErrados`, `filtroValidaPeriodo`.

---

## 27. O tipo Decimal: dinheiro sem erro de arredondamento

`double` erra contas simples (`0.1 + 0.2`). O `Decimal` do projeto é um **record** com um inteiro (`BigInteger`) e uma escala, e implementa `Comparable`.

```java
var valor = Decimal.valueOf("99999999999.995").add(Decimal.valueOf("0.010"));
valor.toString();             // "100000000000.005"   exato
valor.formatar(formatoBR);    // "100.000.000.000,01" arredonda só na apresentação
Decimal.valueOf("2.50").multiply(Decimal.valueOf("2.10")).toString();   // "5.2500"
```

- O valor **nunca passa por ponto flutuante**, nem na formatação.
- Casas a mais são **recusadas**, não cortadas em silêncio (`recusaEscalaSemArredondarSilenciosamente`).
- No banco, o par é `NUMERIC`.

---

## 28. Tratamento de exceções

A regra lança `RegraNegocioException` (não verificada) e **um único ponto** a transforma em mensagem para o usuário.

```java
@ControllerAdvice
public class TratamentoErros {
  @ExceptionHandler({RegraNegocioException.class, IllegalArgumentException.class})
  public String regra(RuntimeException ex, HttpServletRequest req, HttpServletResponse res, Model model) {
    return responder(ex.getMessage(), HttpStatus.BAD_REQUEST, req, res, model);
  }
}
```

| Falha | HTTP | Resultado |
|---|---|---|
| `RegraNegocioException` | 400 | Mensagem da regra |
| `DataAccessException` | 409 | Restrição do banco traduzida em texto legível |
| Parâmetro com formato inválido | 400 | "O campo ... possui valor inválido." |

O usuário volta ao formulário com os campos preenchidos. **Senha e token CSRF nunca voltam ao navegador.**

---

## 29. Transações com @Transactional

```java
@Transactional
public long movimentar(String tipo, Integer lote, Integer setor,
                       Decimal quantidade, Decimal valor, UUID chave) {
  var usuario = acesso.exigir("OPERADOR");        // 1. perfil
  validar(lote, setor, quantidade, chave);        // 2. dados
  /* 3. antecipa o erro com SaldoEstoque */
  jdbc.update("CALL registrar_saida(?,?,?,?,?)", /* ... */);   // 4. grava
}
```

- Qualquer exceção em qualquer passo faz o Spring **desfazer a transação inteira**.
- O Java antecipa os erros para dar uma mensagem clara, e a procedure revalida sob bloqueio.
- Teste: `procedureFazRollbackQuandoSetorInvalido`.

---

## 30. Segurança em Java: autenticação

```java
@Bean
PasswordEncoder passwordEncoder() {
  return new BCryptPasswordEncoder(12);          // somente o hash vai ao banco
}
```

- Usuários e senhas vêm do banco por consulta **parametrizada** (`WHERE login=?`).
- Um **filtro revalida a conta a cada requisição**: conta desativada ou senha trocada encerra a sessão na hora.
- Formulário com **proteção CSRF** e logout.

Testes: `loginCsrfELogout`, `usuarioDesativadoPerdeSessao`.

---

## 31. Segurança em Java: autorização por perfil

```java
public UsuarioAtual exigir(String... perfis) {
  var usuario = atual();                          // reconsulta a conta ativa no banco
  if (!usuario.perfil().equals("ADMINISTRADOR")
      && !Arrays.asList(perfis).contains(usuario.perfil()))
    throw new AccessDeniedException("Seu perfil não permite esta operação.");
  return usuario;
}
```

Uso no serviço de estoque:

```java
var usuario = acesso.exigir("OPERADOR");
```

- A checagem fica **no serviço**, não só na tela.
- O objeto devolvido vira o **responsável gravado** na movimentação.

Testes: `operadorNaoGerenciaUsuarios`, `contaDesativadaNaoOpera`.

---

## 32. Testes automatizados (JUnit 5)

```java
@Test
void saldoEncapsuladoNaoAceitaRetiradaInvalida() {
  var saldo = new SaldoEstoque(Decimal.valueOf("1.500"));
  saldo.retirar(Decimal.valueOf("0.250"));
  assertEquals(0, saldo.getQuantidade().compareTo(Decimal.valueOf("1.250")));
  assertThrows(RegraNegocioException.class, () -> saldo.retirar(Decimal.valueOf("2")));
  assertEquals(0, saldo.getQuantidade().compareTo(Decimal.valueOf("1.250")));   // saldo preservado
}
```

| Tipo | Classes | Característica |
|---|---|---|
| Domínio | `DominioTest`, `ProducaoConfigTest` | Rodam **sem banco**, em segundos |
| Integração | `FluxosIntegrationTest`, `ConfiguracaoIntegrationTest` e outras | `@SpringBootTest` com PostgreSQL descartável |

```powershell
.\mvnw.cmd '-Dtest=DominioTest,ProducaoConfigTest' test
```

---

## 33. JavaDoc e convenções Java

- Classes, construtores e métodos públicos documentados com `@param`, `@return` e `@throws`.
- `javadoc -Xdoclint:all -protected`: nenhum elemento público sem comentário.
- Pacotes em minúsculas, classes em `UpperCamelCase`, métodos em `lowerCamelCase`, constantes em `MAIUSCULAS`.

```java
/**
 * Libera um pedido aberto para recebimento.
 *
 * @throws RegraNegocioException se o pedido não estiver aberto ou não tiver itens
 */
public void confirmar() { /* ... */ }
```

```bash
./mvnw javadoc:javadoc    # target/reports/apidocs/index.html
```

---

## 34. Persistência e transações

O Java valida (para dar uma mensagem clara) e chama a procedure, que **revalida sob bloqueio** na mesma transação. O responsável vem da **sessão autenticada**, nunca do formulário.

```java
jdbc.update(
    "CALL registrar_saida(?,?,?,?,?)",
    lote, usuario.id(), setor, DecimalJdbc.parametro(quantidade), chave);
```

- **Flyway** cria e evolui o esquema (V1 a V6).
- **`Decimal`** (inteiro + escala) no Java e `NUMERIC` no banco: sem `double` para dinheiro e quantidades.

Arquivo: [EstoqueService](src/main/java/br/edu/unoesc/pince/estoque/EstoqueService.java).

---

## 35. Recursos adicionais

- **Exportação CSV**: UTF-8, até 10.000 linhas, protegida contra injeção de fórmula em planilha.
- **Preferências** por usuário: tema claro/escuro e densidade da tabela.
- **Recebimento parcial** de pedidos, preservando a quantidade pendente.
- **Auditoria** de status dos pedidos e do custo inicial dos lotes.
- **Idempotência** das movimentações por chave de operação.
- Perfil de **demonstração** e imagem **Docker**.

---

## 36. Tela: acesso ao sistema

<img src="docs/sistema/imagens/login.png" alt="Acesso ao sistema" width="760">

Tela única de login. As permissões dependem da conta.

---

## 37. Tela: página inicial

<img src="docs/sistema/imagens/inicio.png" alt="Página inicial" width="760">

Busca de produtos por nome ou código de barras, e atalhos.

---

## 38. Tela: cadastro de produtos

<img src="docs/sistema/imagens/produtos.png" alt="Cadastro de produtos" width="760">

Exclusão recusada quando há vínculos a preservar.

---

## 39. Tela: entrada e saída de materiais

<img src="docs/sistema/imagens/estoque.png" alt="Entrada e saída de materiais" width="760">

A saída usa o custo médio do lote. Saldo e validade são revalidados antes de gravar.

---

## 40. Tela: histórico de movimentações

<img src="docs/sistema/imagens/historico.png" alt="Histórico de movimentações" width="760">

Cada linha identifica **responsável, setor, quantidade e valor**. Filtros e paginação.

---

## 41. Tela: pedidos de compra

<img src="docs/sistema/imagens/pedidos.png" alt="Pedidos de compra" width="760">

Itens, confirmação, recebimento e auditoria de status.

---

## 42. Tela: relatórios

<img src="docs/sistema/imagens/relatorios.png" alt="Relatórios" width="760">

Filtros, paginação e exportação CSV. *Capturas com dados fictícios em base isolada.*

---

## 43. Demonstração pela interface (1/2)

| # | Faça | Resultado | Conceito |
|---|---|---|---|
| 1 | Início: buscar `Papel` | Produto com saldo e localização | Junções |
| 2 | Relatórios → **Estoque mínimo** | "Papel A4 branco" abaixo do mínimo | View `vw_relatorio_estoque_minimo` |
| 3 | Estoque: **saída maior que o saldo** | *Saldo insuficiente*, nada gravado | **Encapsulamento** |
| 4 | Estoque: **saída válida** | Saldo diminui, custo médio aplicado | Transação única |
| 5 | **Histórico** | Saída com responsável e setor | Rastreabilidade |

---

## 44. Demonstração pela interface (2/2)

| # | Faça | Resultado | Conceito |
|---|---|---|---|
| 6 | **Reenviar** o mesmo formulário | Nenhum lançamento novo | **Idempotência** (chave UUID) |
| 7 | Pedidos: confirmar e **receber parte** | Estado `PARCIAL`, saldo aumenta | Diagrama de estados |
| 8 | Detalhe do pedido | Estado anterior → novo, quem e quando | Tabela `auditoria_pedido` |
| 9 | Relatórios: **Saídas por período** e CSV | Tabela paginada e arquivo | **Polimorfismo** |

Preparar o ambiente com dados fictícios: slide [73](#73-como-executar-modo-demonstração-e-testes).

---

## 45. Banco de dados: modelo relacional

24 tabelas. Leitura: **apoio → produto → lote → movimentação** e **fornecedor → pedido → item**.

```mermaid
erDiagram

    ESTADO ||--o{ CIDADE : possui
    CIDADE ||--o{ BAIRRO : possui
    BAIRRO ||--o{ CEP : possui
    CEP ||--o{ ENDERECO_FORNECEDOR : localiza

    FORNECEDOR ||--o{ ENDERECO_FORNECEDOR : possui
    FORNECEDOR ||--o{ EMAIL_FORNECEDOR : possui
    FORNECEDOR ||--o{ TELEFONE_FORNECEDOR : possui

    CATEGORIA ||--o{ PRODUTO : classifica
    UNIDADE_MEDIDA ||--o{ PRODUTO : utiliza
    LOCALIZACAO ||--o{ PRODUTO : armazena

    PRODUTO ||--o{ PRODUTO_FORNECEDOR : possui
    FORNECEDOR ||--o{ PRODUTO_FORNECEDOR : fornece

    FORNECEDOR ||--o{ PEDIDO : recebe

    PEDIDO ||--o{ ITEMPEDIDO : contem
    PRODUTO ||--o{ ITEMPEDIDO : participa

    PRODUTO ||--o{ LOTE : possui
    LOCALIZACAO ||--o{ LOTE : armazena

    LOTE ||--o{ MOVIMENTACAO : gera

    USUARIO ||--o{ MOVIMENTACAO : registra

    SETOR ||--o{ MOVIMENTACAO : recebe

    ITEMPEDIDO |o--o{ MOVIMENTACAO : recebimento
    PEDIDO ||--o{ AUDITORIA_PEDIDO : historico
    USUARIO ||--o{ AUDITORIA_PEDIDO : responsavel
    LOTE ||--o| AUDITORIA_CUSTO_INICIAL : custo_inicial
    USUARIO ||--o{ AUDITORIA_CUSTO_INICIAL : define
    USUARIO ||--o| PREFERENCIA_USUARIO : personaliza

    CONFIGURACAO_SISTEMA {
        SMALLINT id PK
        VARCHAR nome_organizacao
    }

    SALDO_INICIAL_MIGRACAO {
        INT id_lote PK
        NUMERIC quantidade
        NUMERIC custo_medio
        TIMESTAMPTZ instante
    }
```

---

## 46. Banco de dados: normalização

- **1FN:** um valor por coluna. Telefones, e-mails e endereços do fornecedor em tabelas próprias.
- **2FN:** em `produto_fornecedor`, o preço depende de produto **e** fornecedor.
- **3FN:** produto referencia categoria, unidade e localização, e o endereço referencia CEP, bairro, cidade e estado. Mudar um nome exige **um único** UPDATE.
- **Redundância deliberada:** `produto.estoque_atual`, `lote.quantidade`, `lote.custo_medio` e `itempedido.quantidade_recebida` são atualizados pelas procedures **na mesma transação** da movimentação, que também conferem produto × soma dos lotes.
- `saldo_inicial_migracao` é uma fotografia anterior à migração, não o saldo atual.

---

## 47. Scripts de criação: migrações Flyway

Em instalação nova basta uma **base vazia**: o Flyway aplica tudo ao iniciar a aplicação.

| Script | Conteúdo |
|---|---|
| [`V1__estrutura_base`](src/main/resources/db/migration/V1__estrutura_base.sql) | Tabelas, chaves, constraints |
| [`V2__operacoes_estoque_e_auditoria`](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql) | `numeric(14,3)`, procedures, triggers, views de apoio |
| [`V3__auditoria_custo_inicial`](src/main/resources/db/migration/V3__auditoria_custo_inicial.sql) | Proteção do custo inicial |
| [`V4__configuracoes`](src/main/resources/db/migration/V4__configuracoes.sql) | Preferências e organização |
| [`V5__indices_consultas`](src/main/resources/db/migration/V5__indices_consultas.sql) | Índices |
| [`V6__views_relatorios`](src/main/resources/db/migration/V6__views_relatorios.sql) | Cinco views de relatório |
| [`sql/08_acessos.sql`](sql/08_acessos.sql) | Usuários, grupos e privilégios |

`sql/01` a `sql/05` são o esquema acadêmico anterior e **não** rodam sobre a base atual.

---

## 48. Scripts de criação: tabelas (V1)

Trecho de `movimentacao`. A V2 troca `int4` por `numeric(14,3)`.

```sql
CREATE TABLE movimentacao (
    id SERIAL NOT NULL,
    data_movimentacao timestamp NOT NULL,
    quantidade int4 NOT NULL,
    tipo char(1) NOT NULL CHECK(tipo in ('S', 'E')),
    id_lote int4 NOT NULL,
    id_usuario int4 NOT NULL,
    id_setor int4 NOT NULL,
    valor_unitario_movimentado numeric(10, 2) NOT NULL,
    CONSTRAINT movimentacao_pkey PRIMARY KEY (id)
);
```
---

## 49. Scripts de criação: constraints

PK, FK, `UNIQUE`, `CHECK` e `NOT NULL`: **o banco recusa dado inválido mesmo se a aplicação falhar**.

```sql
ALTER TABLE cidade ADD CONSTRAINT cidade_fkey_estado FOREIGN KEY (id_estado) REFERENCES estado (id);
ALTER TABLE produto ADD CONSTRAINT produto_saldos_check CHECK (estoque_atual >= 0 AND estoque_minimo >= 0);
ALTER TABLE lote ADD CONSTRAINT lote_quantidade_check CHECK (quantidade >= 0);
ALTER TABLE lote ADD CONSTRAINT lote_datas_check CHECK (data_de_vencimento >= data_fabricacao);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_quantidade_check CHECK (quantidade > 0);
ALTER TABLE pedido ADD CONSTRAINT pedido_status_check
  CHECK (status IN ('ABERTO','PENDENTE','PARCIAL','RECEBIDO','CANCELADO'));
```

`UNIQUE` em `fornecedor.cnpj`, `produto.codigo_barras` e `movimentacao.chave_operacao`.

---

## 50. Scripts de criação: índices (V5)

Pensados para as consultas dos relatórios. Os dois primeiros são **parciais**: indexam só as saídas.

```sql
CREATE INDEX idx_saida_data ON public.movimentacao(data_movimentacao, id) WHERE tipo = 'S';
CREATE INDEX idx_saida_setor_data ON public.movimentacao(id_setor, data_movimentacao) WHERE tipo = 'S';
CREATE INDEX idx_movimento_lote_data ON public.movimentacao(id_lote, data_movimentacao);
CREATE INDEX idx_produto_fornecedor_inverso ON public.produto_fornecedor(id_fornecedor, id_produto);
```

A V5 também confere `idx_lote_produto`, `idx_itempedido_pedido` e `idx_produto_categoria`, e **interrompe a migração** se a definição divergir.

---

## 51. Views dos relatórios

A V6 cria **uma view por relatório**, já com junções e nomes descritivos. A conta `pince_leitor` acessa só estas views.

| View | Relatório | Tabelas unidas |
|---|---|---|
| `vw_relatorio_estoque_minimo` | Estoque abaixo do mínimo | produto, categoria, unidade, localização |
| `vw_relatorio_saidas` | Saídas por período | movimentação, lote, produto, categoria, unidade, setor, usuário |
| `vw_relatorio_produtos_fornecedores` | Produtos e fornecedores | produto, categoria, produto_fornecedor, fornecedor, telefone |
| `vw_relatorio_consumo_categoria` | Consumo por categoria | agrega `vw_relatorio_saidas` |
| `vw_relatorio_pedidos` | Compras | pedido, fornecedor, itempedido |

Mais quatro views de apoio na V2.

---

## 52. Views: exemplo (relatório 1)

```sql
CREATE VIEW public.vw_relatorio_estoque_minimo AS
SELECT p.id AS id_produto,
       p.codigo_barras,
       p.nome AS produto,
       c.nome AS categoria,
       um.sigla AS unidade,
       concat_ws(' / ', l.galpao, l.corredor, l.prateleira, l.posicao) AS localizacao,
       p.estoque_atual,
       p.estoque_minimo,
       p.estoque_minimo - p.estoque_atual AS quantidade_faltante
FROM public.produto p
JOIN public.categoria c ON c.id = p.id_categoria
JOIN public.unidade_medida um ON um.id = p.id_unidade_medida
JOIN public.localizacao l ON l.id = p.id_localizacao
WHERE p.estoque_atual < p.estoque_minimo;
```

---

## 53. Triggers

**Por que no banco?** É o único ponto por onde *todo* acesso passa: `psql`, scripts ou outra aplicação.

| Trigger | Tabela e momento | Função |
|---|---|---|
| `movimento_imutavel` | `movimentacao`, antes de `UPDATE`/`DELETE` | Impede alterar ou excluir movimentações |
| `auditoria_imutavel` | `auditoria_pedido`, antes de `UPDATE`/`DELETE` | Impede alterar ou excluir a auditoria |
| `custo_inicial_imutavel` | `auditoria_custo_inicial`, antes de `UPDATE`/`DELETE` | Impede alterar ou excluir o custo auditado |
| `pedido_auditoria` | `pedido`, depois de `INSERT`/`UPDATE` do status | Exige responsável ativo, valida a transição e grava a auditoria |

---

## 54. Triggers: imutabilidade do histórico

```sql
CREATE FUNCTION proteger_historico() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN RAISE EXCEPTION 'Historico nao pode ser alterado ou excluido'; END $$;

CREATE TRIGGER movimento_imutavel BEFORE UPDATE OR DELETE ON movimentacao
  FOR EACH ROW EXECUTE FUNCTION proteger_historico();
CREATE TRIGGER auditoria_imutavel BEFORE UPDATE OR DELETE ON auditoria_pedido
  FOR EACH ROW EXECUTE FUNCTION proteger_historico();
```

Qualquer `UPDATE` ou `DELETE` falha com a mesma mensagem, **inclusive pelo `psql`**.

A função `auditar_pedido`, que valida a transição de estado e grava a auditoria, está na [V2](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql).
---

## 55. Stored procedures

`registrar_entrada` e `registrar_saida` executam a regra central do estoque, de forma **atômica**:

1. Tratam reenvio pela `chave_operacao`, sem duplicar.
2. Verificam usuário ativo e setor existente.
3. **Bloqueiam** produto e lote (`FOR UPDATE`): duas retiradas simultâneas **se enfileiram**.
4. Conferem o saldo do produto contra a soma dos lotes.
5. Atualizam lote e produto e inserem a movimentação, **na mesma transação**.

A entrada recalcula o **custo médio**. A saída recusa saldo insuficiente, lote vencido e lote sem custo inicial.

---

## 56. Stored procedures: registrar_saida (trechos)

```sql
CREATE PROCEDURE registrar_saida(p_lote integer, p_usuario integer, p_setor integer,
                                 p_quantidade numeric, p_chave uuid) LANGUAGE plpgsql AS $$
BEGIN
 -- 1. mesma chave? devolve o já gravado ou recusa se os dados diferem
 PERFORM pg_advisory_xact_lock(hashtextextended(p_chave::text,0));
 ...
 -- 2. bloqueia produto e lote
 PERFORM 1 FROM produto WHERE id=produto_id FOR UPDATE;
 SELECT quantidade,custo_medio,data_de_vencimento INTO saldo,custo,validade
   FROM lote WHERE id=p_lote FOR UPDATE;
 -- 3. regras de negócio
 IF saldo<p_quantidade THEN RAISE EXCEPTION 'Saldo insuficiente'; END IF;
 IF validade<current_date THEN RAISE EXCEPTION 'Lote vencido'; END IF;
 -- 4. grava tudo na mesma transação
 UPDATE lote SET quantidade=quantidade-p_quantidade WHERE id=p_lote;
 UPDATE produto SET estoque_atual=estoque_atual-p_quantidade WHERE id=produto_id;
 INSERT INTO movimentacao(...) VALUES(...);
END $$;
```

Completa em [V2](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql). Testes: `entradaSaidaEIdempotencia`, `saldoInsuficienteNaoGrava`, `procedureFazRollbackQuandoSetorInvalido`.
---

## 57. Usuários, grupos e privilégios

Princípio do **menor privilégio**.

| Papel | Tipo | Privilégios |
|---|---|---|
| `pince_execucao` | Grupo | Escrita nos cadastros, só `SELECT` e `INSERT` em movimentações e auditorias, `EXECUTE` nas procedures |
| `pince_relatorios` | Grupo | Somente `SELECT` nas views |
| `pince_app` | Usuário | Membro de `pince_execucao`, usado pela aplicação |
| `pince_leitor` | Usuário | Membro de `pince_relatorios`, para consulta de relatórios |

```sql
GRANT pince_execucao TO pince_app;
GRANT pince_relatorios TO pince_leitor;
REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT SELECT, INSERT ON public.movimentacao, public.auditoria_pedido TO pince_execucao;
```

`pince_app` **não cria tabelas nem apaga movimentações**. `pince_leitor` **não lê a tabela `usuario`**. Script completo: [sql/08_acessos.sql](sql/08_acessos.sql).
---

## 58. Backup e restauração

| Item | Configuração |
|---|---|
| Escopo | Schema `public`: tabelas, views, procedures, triggers, índices e histórico do Flyway |
| Tipo | Lógico, `pg_dump --format=custom --no-owner --no-acl` |
| Frequência | Diária às 20h e antes de cada migração |
| Integridade | `pg_restore --list` e SHA256 |
| Retenção | 7 diários e 4 semanais |
| RPO / RTO | 24 horas / 1 hora |
| Restauração | Sempre em base nova `pince_restore_*`, com ensaio mensal |

```bash
scripts/backup-supabase.sh
PINCE_RESTORE_DESCARTAR=1 scripts/restaurar-supabase.sh .local-backups/supabase/ARQUIVO.dump
```

Windows: `scripts/backup.ps1`, `restaurar-backup.ps1`, `agendar-backup.ps1`. [Ensaio de restauração](docs/banco-de-dados/backup-restore.md).

---

## 59. Demonstração: o banco protege sozinho

Mesmo **sem passar pela aplicação**, as regras continuam valendo:

```sql
-- 1) Alterar o histórico  →  trigger movimento_imutavel
UPDATE movimentacao SET quantidade = 1 WHERE id = (SELECT min(id) FROM movimentacao);
-- ERROR:  Historico nao pode ser alterado ou excluido

-- 2) Chamar a procedure direto  →  a regra de saldo vale
CALL registrar_saida(<id_lote>, <id_usuario>, <id_setor>, 999999, gen_random_uuid());
-- ERROR:  Saldo insuficiente

-- 3) Conectado como pince_leitor  →  tabelas fechadas, views abertas
SELECT * FROM usuario;                          -- ERROR:  permission denied
SELECT * FROM vw_relatorio_saidas LIMIT 5;      -- funciona
```

O passo 3 exige as contas de [`sql/08_acessos.sql`](sql/08_acessos.sql).

---

## 60. Relatórios: visão geral

Quatro relatórios na interface e um quinto como view, todos com junções e views.

| Relatório | Pergunta respondida |
|---|---|
| 1. Estoque mínimo | Quais produtos precisam de reposição? |
| 2. Saídas por período | Que materiais saíram, quando e para qual setor? |
| 3. Produtos e fornecedores | Quem fornece cada produto e a que preço? |
| 4. Consumo por categoria | Quanto cada categoria consumiu, sem somar unidades diferentes? |
| 5. Pedidos de compra | Qual o total e o percentual recebido de cada pedido? |

Todos os SELECTs: [sql/07_relatorios_atuais.sql](sql/07_relatorios_atuais.sql).

---

## 61. Relatório 1: estoque abaixo do mínimo

```sql
SELECT produto, categoria, unidade, localizacao,
       estoque_atual, estoque_minimo, quantidade_faltante
FROM public.vw_relatorio_estoque_minimo
ORDER BY quantidade_faltante DESC, categoria, produto;
```

A view faz as 4 junções e a consulta fica com **4 linhas**.

---

## 62. Relatório 2: saídas por período

A view reúne 7 tabelas. Período com início inclusivo e fim exclusivo.

```sql
SELECT to_char(data_movimentacao, 'DD/MM/YYYY HH24:MI') AS data,
       produto, numero_lote, setor, responsavel, quantidade, valor_total
FROM public.vw_relatorio_saidas
WHERE data_movimentacao >= date_trunc('month', current_date)
  AND data_movimentacao <  date_trunc('month', current_date) + interval '1 month'
ORDER BY data_movimentacao DESC, id_movimentacao DESC;
```

```sql
-- Total gasto por setor e centro de custo
SELECT setor, centro_custo, count(*) AS saidas, sum(valor_total) AS valor_total
FROM public.vw_relatorio_saidas
GROUP BY setor, centro_custo
ORDER BY valor_total DESC;
```

---

## 63. Relatórios 3, 4 e 5

```sql
-- 3. Produtos e fornecedores, com o menor preço destacado (função de janela)
SELECT produto, fornecedor, preco_unitario_aquisicao,
       preco_unitario_aquisicao = min(preco_unitario_aquisicao)
           OVER (PARTITION BY id_produto) AS menor_preco
FROM public.vw_relatorio_produtos_fornecedores;

-- 4. Consumo por categoria e unidade (unidades diferentes não são somadas)
SELECT categoria, unidade, movimentos, quantidade, valor_total
FROM public.vw_relatorio_consumo_categoria
ORDER BY valor_total DESC;

-- 5. Pedidos em andamento e percentual recebido
SELECT id_pedido, status, fornecedor, valor_total, percentual_recebido
FROM public.vw_relatorio_pedidos
WHERE status IN ('ABERTO', 'PENDENTE', 'PARCIAL');
```
---

## 64. UML: casos de uso

<img src="docs/diagramas/png/casos-de-uso.png" alt="Diagrama de casos de uso" width="760">

Operador e gestor herdam os casos comuns de usuário, e o administrador reúne os dois.

---

## 65. UML: sequência: registrar saída

<img src="docs/diagramas/png/sequencia-registrar-saida.png" alt="Sequência: registrar saída" width="760">

O Java valida para informar o erro e a procedure **revalida sob bloqueio**.

---

## 66. UML: sequência: receber pedido

<img src="docs/diagramas/png/sequencia-receber-pedido.png" alt="Sequência: receber pedido" width="760">

Reenvio com a mesma chave não duplica a entrada nem altera o status.

---

## 67. UML: sequência: relatório e CSV

<img src="docs/diagramas/png/sequencia-relatorio.png" alt="Sequência: relatório" width="760">

---

## 68. UML: atividades: registrar movimentação

<img src="docs/diagramas/png/atividades-registrar-movimentacao.png" alt="Atividades: registrar movimentação" width="760">

Raias: Operador, Sistema e Banco de dados.

---

## 69. UML: atividades: pedido de compra

<img src="docs/diagramas/png/atividades-pedido-compra.png" alt="Atividades: pedido de compra" width="760">

---

## 70. UML: estados do pedido de compra

<img src="docs/diagramas/png/estados-pedido-compra.png" alt="Estados do pedido de compra" width="760">

`ABERTO`, `PENDENTE`, `PARCIAL`, `RECEBIDO`, `CANCELADO`. Cada mudança é auditada pelo trigger `pedido_auditoria`.

---

## 71. UML: classes

<img src="docs/diagramas/png/classes.png" alt="Diagrama de classes" width="760">

Recorte das classes de domínio, serviços e relatórios. Fontes PlantUML: [docs/diagramas](docs/diagramas/modelos-software.md).

---

## 72. Como executar

1. JDK 21 e PostgreSQL, com uma base **vazia** chamada `pince` (o Flyway cria as tabelas).
2. Conexão em `application-local.properties` (ignorado pelo Git):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/pince
spring.datasource.username=<USUARIO>
spring.datasource.password=<SENHA>
spring.flyway.url=jdbc:postgresql://localhost:5432/pince
spring.flyway.user=<USUARIO>
spring.flyway.password=<SENHA>
```

3. Primeiro administrador e execução:

```powershell
$env:PINCE_ADMIN_LOGIN='admin'
$env:PINCE_ADMIN_SENHA='uma-senha-com-10-ou-mais-caracteres'
.\mvnw.cmd spring-boot:run          # Linux/macOS: ./mvnw spring-boot:run
```

Abra <http://localhost:8080>. Guia completo: [docs/guias/execucao.md](docs/guias/execucao.md).

---

## 73. Como executar: modo demonstração e testes

Modo **sem login, com dados fictícios**. Use uma base **separada**: este perfil grava dados reais.

```powershell
# Terminal 1: sobe a aplicação (o Flyway cria as tabelas)
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demonstracao"

# Terminal 2: com a aplicação no ar, carrega os dados fictícios
psql -X -h localhost -U postgres -d pince -v ON_ERROR_STOP=1 -f sql/06_dados_demonstracao.sql
```

A carga cria `PINCE-DEMO-1` a `5`, fornecedores, lotes, setores e pedidos nos cinco estados. Pode ser repetida sem duplicar.

```powershell
.\mvnw.cmd '-Dtest=DominioTest,ProducaoConfigTest' test   # sem banco
.\mvnw.cmd verify                                          # completa: exige base DESCARTÁVEL
```

---

## 74. Documentação complementar

| Assunto | Documento |
|---|---|
| Atendimento ao enunciado | [Conferência dos requisitos](docs/entrega/conferencia-requisitos.md) |
| Testes e limites | [Validação](docs/entrega/validacao-final.md) |
| Requisitos e rastreabilidade | [Requisitos](docs/requisitos/requisitos.md) |
| Execução e testes | [Guia de execução](docs/guias/execucao.md) |
| Código | [Estrutura do projeto](docs/guias/estrutura-projeto.md) |
| Interface | [Telas e capturas](docs/sistema/telas.md) |
| UML | [Diagramas e fontes](docs/diagramas/modelos-software.md) |
| Banco | [Modelo](docs/banco-de-dados/diagrama.md), [dicionário](docs/banco-de-dados/dicionario-atual.md), [evolução](docs/banco-de-dados/evolucao-banco.md) |
| Operação do banco | [Acessos](docs/banco-de-dados/evidencias-acessos.md), [backup](docs/banco-de-dados/backup-restore.md) |
| Processo | [Planejamento Kanban](docs/planejamento/planejamento-kanban.md) |

---

## 👥 Integrantes

| Foto | Integrante | Matrícula | GitHub |
| :---: |---|---|---|
| <img src="https://github.com/USUARIO_ANDRE.png" width="45"> | **André Gabriel Sikorski Boeno** | `438957` | [@USUARIO_ANDRE](https://github.com/andrebuenosc) |
| <img src="https://github.com/USUARIO_ISMAEL.png" width="45"> | **Ismael Stefanello Signor** | `453522` | [@USUARIO_ISMAEL]
(https://github.com/ssismae)|
| <img src="https://github.com/USUARIO_MATHEUS.png" width="45"> | **Matheus Guaresi Furlan** | `448865` | [@USUARIO_MATHEUS](https://github.com/MatheusGFurlan) |
| <img src="https://github.com/miguel-veronezee.png" width="45"> | **Miguel Veroneze Rodrigues** | `446131` | [@miguel-veronezee](https://github.com/miguel-veronezee)|

