# Prompts para o Visual Paradigm Online (gerador de diagramas com IA)

Como usar: no Visual Paradigm Online, crie um diagrama novo e escolha o gerador com IA ("AI Diagram Generator" / "Generate with AI"). Selecione o tipo de diagrama indicado e cole o prompt inteiro. Depois revise os nomes, porque a IA às vezes resume ou troca termos.

---

## 1. Diagrama de casos de uso

**Tipo:** Use Case Diagram

```
Crie um diagrama de casos de uso UML em português para o sistema "PINCE" (Plataforma Integrada de Controle de Estoque de um almoxarifado). Coloque todos os casos de uso dentro de uma fronteira de sistema chamada "PINCE".

Atores e generalizações:
- Usuário (ator base).
- Operador e Gestor são especializações de Usuário (generalização apontando para Usuário).
- Administrador é especialização de Operador e também de Gestor (herda os casos dos dois).

Associações:
- Usuário: UC01 Autenticar usuário; UC06 Consultar estoque e localização; UC12 Consultar histórico; UC13 Encerrar sessão; UC14 Alterar própria senha; UC18 Configurar preferências pessoais.
- Operador: UC03 Manter produtos e vínculos; UC04 Manter fornecedores; UC07 Gerenciar lotes; UC08 Registrar entrada; UC09 Registrar saída.
- Gestor: UC10 Gerenciar pedidos; UC11 Consultar relatórios; UC16 Consultar auditoria de pedidos.
- Administrador: UC02 Manter cadastros de apoio; UC05 Gerenciar usuários; UC17 Definir custo inicial; UC20 Configurar organização.

Relacionamentos entre casos de uso:
- UC15 Exportar relatório <<extend>> UC11 Consultar relatórios (condição: o gestor solicita exportação em CSV).
- UC19 Receber pedido <<extend>> UC10 Gerenciar pedidos.
- UC19 Receber pedido <<include>> UC08 Registrar entrada.

Não associe UC15 e UC19 diretamente a atores; eles são alcançados pelos relacionamentos extend.
```

---

## 2. Diagramas de sequência

**Tipo:** Sequence Diagram (crie um diagrama para cada prompt)

### 2a. Registrar saída (UC09)

```
Crie um diagrama de sequência UML em português chamado "UC09 Registrar saída".
Participantes, da esquerda para a direita: ator "Operador", OperacaoController, EstoqueService, Acesso, SaldoEstoque, banco de dados "PostgreSQL".

Mensagens:
1. Operador -> OperacaoController: POST /estoque (tipo=S, lote, setor, quantidade, chave UUID)
2. OperacaoController -> EstoqueService: movimentar("S", lote, setor, quantidade, chave)
3. EstoqueService -> Acesso: exigir("OPERADOR")
4. Acesso -> PostgreSQL: buscar usuário ativo pelo login
5. PostgreSQL --> Acesso: perfil
6. Acesso --> EstoqueService: UsuarioAtual
7. EstoqueService -> EstoqueService: validar(lote, setor, quantidade, chave)
8. EstoqueService -> PostgreSQL: verificar se a chave da operação já existe
9. PostgreSQL --> EstoqueService: operação nova
10. EstoqueService -> PostgreSQL: buscar quantidade, custo médio e vencimento do lote
11. PostgreSQL --> EstoqueService: dados do lote
12. EstoqueService -> SaldoEstoque: <<create>> new SaldoEstoque(quantidade)
13. EstoqueService -> SaldoEstoque: retirar(quantidade)

Fragmento alt:
- [saldo insuficiente, lote vencido ou sem custo inicial]: SaldoEstoque --> EstoqueService: RegraNegocioException; EstoqueService --> OperacaoController: exceção (rollback); OperacaoController --> Operador: mensagem de erro.
- [regras atendidas]: EstoqueService -> PostgreSQL: CALL registrar_saida(lote, usuário, setor, quantidade, chave); PostgreSQL -> PostgreSQL: bloquear chave, produto e lote; revalidar saldo, custo e vencimento; atualizar saldos; inserir movimentação; PostgreSQL --> EstoqueService: ok; EstoqueService -> PostgreSQL: buscar id da movimentação pela chave; EstoqueService --> OperacaoController: id; OperacaoController --> Operador: redireciona para o histórico com mensagem de confirmação.

Adicione uma nota sobre EstoqueService e PostgreSQL: "@Transactional: commit no sucesso, rollback em exceção". Mostre barras de ativação.
```

### 2b. Receber pedido de compra (UC19)

```
Crie um diagrama de sequência UML em português chamado "UC19 Receber pedido de compra".
Participantes: ator "Gestor", CompraController, CompraService, Acesso, PedidoCompra, banco de dados "PostgreSQL".

Mensagens:
1. Gestor -> CompraController: POST /pedidos/{id}/receber (item, lote, setor, quantidade, chave)
2. CompraController -> CompraService: receber(id, item, lote, setor, quantidade, chave)
3. CompraService -> Acesso: exigir("GESTOR")
4. Acesso --> CompraService: UsuarioAtual
5. CompraService -> PostgreSQL: definir autor da auditoria
6. CompraService -> PostgreSQL: bloquear chave da operação
7. CompraService -> PostgreSQL: SELECT pedido FOR UPDATE
8. CompraService -> PostgreSQL: buscar item do pedido
Fragmento alt:
- [pedido legado, status diferente de PENDENTE/PARCIAL, quantidade acima do pendente ou lote de outro produto]: CompraService --> CompraController: RegraNegocioException (rollback); CompraController --> Gestor: mensagem de erro.
- [válido]: CompraService -> PostgreSQL: CALL registrar_entrada(lote, usuário, setor, quantidade, preço, chave, item); PostgreSQL -> PostgreSQL: atualizar saldos, custo médio e quantidade recebida, inserir movimentação; CompraService -> PostgreSQL: buscar itens do pedido; CompraService -> PedidoCompra: <<create>> new PedidoCompra(status, itens); CompraService -> PedidoCompra: atualizarRecebimento(); PedidoCompra --> CompraService: status PARCIAL ou RECEBIDO; CompraService -> PostgreSQL: UPDATE status do pedido; PostgreSQL -> PostgreSQL: trigger pedido_auditoria registra a mudança; CompraService --> CompraController: ok; CompraController --> Gestor: confirmação.

Nota: "@Transactional: entrada de estoque e status gravados juntos".
```

### 2c. Consultar e exportar relatório (UC11 / UC15)

```
Crie um diagrama de sequência UML em português chamado "UC11 Consultar relatórios / UC15 Exportar".
Participantes: ator "Gestor", RelatorioController, FiltroRelatorio, RelatorioService, Relatorio (classe abstrata), banco de dados "PostgreSQL".

Mensagens:
1. Gestor -> RelatorioController: GET /relatorios (código, período, produto, setor, página)
2. RelatorioController -> FiltroRelatorio: <<create>> new FiltroRelatorio(início, fim, produto, setor) — valida período e identificadores
3. RelatorioController -> RelatorioService: gerar(código, filtro, página)
4. RelatorioService -> RelatorioService: encontrar(código) — exige perfil GESTOR
5. RelatorioService -> Relatorio: preparar(filtro)
6. Relatorio --> RelatorioService: ConsultaRelatorio (SQL + parâmetros)
7. RelatorioService -> PostgreSQL: contar registros
8. PostgreSQL --> RelatorioService: total
9. RelatorioService -> PostgreSQL: consulta paginada (LIMIT 20)
10. PostgreSQL --> RelatorioService: linhas
11. RelatorioService --> RelatorioController: Pagina
12. RelatorioController --> Gestor: tabela paginada

Fragmento opt [UC15 exportar CSV]:
13. Gestor -> RelatorioController: GET /relatorios/csv
14. RelatorioController -> RelatorioService: exportar(código, filtro)
15. RelatorioService -> Relatorio: preparar(filtro)
16. RelatorioService -> PostgreSQL: consulta com LIMIT 10001
Fragmento alt dentro do opt: [mais de 10.000 linhas] RelatorioService --> RelatorioController: RegraNegocioException; RelatorioController --> Gestor: pedir para restringir filtros. [senão] RelatorioService -> RelatorioService: gerar CSV (UTF-8, separador ;); RelatorioController --> Gestor: download relatorio.csv.

Nota em Relatorio: "polimorfismo: EstoqueMinimo, SaidasPeriodo, ProdutosFornecedores ou ConsumoCategoria".
```

---

## 3. Diagramas de atividades

**Tipo:** Activity Diagram (com partições/swimlanes)

### 3a. Registrar movimentação de estoque (UC08/UC09)

```
Crie um diagrama de atividades UML em português chamado "Registrar movimentação de estoque", com três partições (swimlanes): Operador, Sistema, Banco de dados.

Fluxo:
- [Operador] nó inicial -> "Abrir tela de estoque".
- [Sistema] "Verificar perfil OPERADOR" -> "Gerar chave UUID da operação" -> "Exibir lotes e setores".
- [Operador] "Informar tipo, lote, setor, quantidade e valor (só entrada)" -> "Enviar formulário".
- [Sistema] decisão "Perfil e campos válidos?": não -> "Exibir mensagem de erro" -> nó final. Sim -> decisão "Chave já registrada?".
  - Não -> "Carregar saldo, custo e vencimento do lote" -> decisão "Custo inicial definido?": não -> "Exibir erro: administrador precisa definir o custo" -> nó final; sim -> decisão "Tipo?":
    - saída -> "SaldoEstoque.retirar(quantidade)" -> decisão "Saldo suficiente e lote no prazo?": não -> "Exibir erro de saldo ou lote vencido" -> nó final; sim -> merge.
    - entrada -> "SaldoEstoque.adicionar(quantidade)" -> merge.
  - Sim -> merge.
- [Sistema] "Chamar procedure registrar_entrada / registrar_saida".
- [Banco de dados] "Bloquear chave da operação" -> decisão "Chave já registrada?":
  - sim -> decisão "Mesmos dados?": não -> "Rollback" -> [Sistema] "Exibir erro: chave reutilizada" -> nó final; sim -> "Manter movimento existente (reenvio não duplica)" -> merge.
  - não -> "Bloquear produto e lote" -> "Revalidar saldo, custo e vencimento" -> fork em três ações paralelas: "Atualizar saldo do lote", "Atualizar estoque do produto", "Inserir movimentação" -> join -> merge.
- [Banco de dados] "Commit".
- [Sistema] "Obter ID da movimentação".
- [Operador] "Ver confirmação no histórico" -> nó final.
```

### 3b. Gerenciar e receber pedido de compra (UC10/UC19)

```
Crie um diagrama de atividades UML em português chamado "Gerenciar e receber pedido de compra", com duas partições (swimlanes): Gestor e Sistema.

Fluxo:
- [Gestor] nó inicial -> "Escolher fornecedor e primeiro item (produto, quantidade, preço)".
- [Sistema] decisão "Produto vinculado ao fornecedor e valores válidos?": não -> "Exibir mensagem de erro" -> nó final; sim -> "Criar pedido ABERTO com o item" -> "Trigger registra auditoria".
- [Gestor] laço com decisão "Editar itens?": sim -> "Incluir, alterar ou excluir item" -> [Sistema] "Validar item e manter ao menos um" -> volta para a decisão. Não -> continua.
- [Gestor] "Solicitar confirmação ou cancelamento".
- [Sistema] decisão "Ação solicitada?": cancelar -> "Status CANCELADO" -> "Trigger registra auditoria" -> nó final. Confirmar -> "Status PENDENTE" -> "Trigger registra auditoria".
- [Gestor] laço com decisão "Pedido PENDENTE ou PARCIAL?": sim -> "Informar item, lote, setor e quantidade recebida" -> [Sistema] decisão "Quantidade dentro do pendente e lote do produto?":
  - sim -> "Registrar entrada de estoque" -> "Somar quantidade recebida do item" -> "PedidoCompra.atualizarRecebimento()" -> decisão "Todos os itens completos?": sim -> "Status RECEBIDO"; não -> "Status PARCIAL" -> merge.
  - não -> "Rollback e mensagem de erro" -> merge.
  - volta para a decisão do laço.
  Não -> [Gestor] "Consultar auditoria do pedido" -> nó final.
```

---

## 4. Diagrama de estados

**Tipo:** State Machine Diagram

```
Crie um diagrama de máquina de estados UML em português para a classe "PedidoCompra".

Estados: ABERTO, PENDENTE, PARCIAL, RECEBIDO, CANCELADO, além de estado inicial e estado final.
ABERTO tem atividade interna "entry / auditoria (trigger)" e a observação "itens editáveis".

Transições (evento [guarda]):
- inicial -> ABERTO: criar(fornecedor, primeiro item)
- ABERTO -> PENDENTE: confirmar() [possui itens]
- ABERTO -> CANCELADO: cancelar()
- PENDENTE -> CANCELADO: cancelar() [nenhum item recebido]
- PENDENTE -> PARCIAL: receber() [algum item incompleto]
- PENDENTE -> RECEBIDO: receber() [todos os itens completos]
- PENDENTE -> PENDENTE (autotransição): atualizarRecebimento() [nada recebido]
- PARCIAL -> PARCIAL (autotransição): receber() [ainda há pendência]
- PARCIAL -> RECEBIDO: receber() [todos os itens completos]
- RECEBIDO -> final
- CANCELADO -> final

Notas: em PARCIAL, "Cada recebimento grava entrada de estoque, quantidade recebida e status na mesma transação; PARCIAL -> PARCIAL não gera nova auditoria". Em CANCELADO, "Pedidos legados são somente consulta".
```

---

## 5. Diagrama de classes

**Tipo:** Class Diagram

```
Crie um diagrama de classes UML em português para o sistema PINCE, com pacotes e visibilidade (- privado, + público, # protegido).

Pacote "dominio":
- SaldoEstoque <<final>>: - quantidade: BigDecimal; + SaldoEstoque(quantidade: BigDecimal); + getQuantidade(): BigDecimal; + adicionar(entrada: BigDecimal): void; + retirar(saida: BigDecimal): void; + abaixoDoMinimo(minimo: BigDecimal): boolean.
- PedidoCompra <<final>>: - status: Status; - itens: List<Item>; + PedidoCompra(status, itens); + getStatus(): Status; + total(): BigDecimal; + confirmar(): void; + cancelar(): void; + atualizarRecebimento(): void.
- PedidoCompra.Item <<record>>: + produto: int; + quantidade: BigDecimal; + preco: BigDecimal; + recebida: BigDecimal; + subtotal(): BigDecimal.
- PedidoCompra.Status <<enumeration>>: ABERTO, PENDENTE, PARCIAL, RECEBIDO, CANCELADO.
- Validacao <<utility>> com métodos estáticos: texto(), identificador(), quantidade(), dinheiro(), periodo().
- RegraNegocioException, que herda de RuntimeException.

Pacote "relatorio":
- Relatorio (classe abstrata): - codigo: String; - titulo: String; - colunas: List<String>; # Relatorio(codigo, titulo, colunas); + getCodigo(); + getTitulo(); + getColunas(); + preparar(filtro: FiltroRelatorio): ConsultaRelatorio {abstrato}.
- Quatro subclasses <<final>> que herdam de Relatorio e sobrescrevem preparar(filtro): RelatorioEstoqueMinimo, RelatorioSaidasPeriodo, RelatorioProdutosFornecedores, RelatorioConsumoCategoria.
- Relatorio.ConsultaRelatorio <<record>>: + sql: String; + parametros: List<Object>.
- FiltroRelatorio <<record>>: + inicio: LocalDate; + fim: LocalDate; + produto: Integer; + setor: Integer.
- ResultadoRelatorio <<record>>: + titulo; + colunas; + linhas.
- RelatorioService <<Service>>: - relatorios: List<Relatorio>; + tipos(); + encontrar(codigo): Relatorio; + gerar(codigo, filtro, numero): Pagina; + exportar(codigo, filtro): byte[].

Pacote "seguranca":
- Acesso <<Service>>: + atual(): UsuarioAtual; + exigir(perfis: String...): UsuarioAtual.
- Acesso.UsuarioAtual <<record>>: + id: int; + nome; + login; + perfil.

Pacote "estoque / compra":
- EstoqueService <<Service>>: + movimentar(tipo, lote, setor, quantidade, valor, chave): long; + definirCusto(lote, custo): void; + consultar(...): Pagina; + disponibilidade(...): Pagina.
- CompraService <<Service>>: + criar(fornecedor, produto, quantidade, preco): int; + salvarItem(...); + excluirItem(...); + transicionar(id, acao); + receber(id, item, lote, setor, quantidade, chave); + listar(pagina): Pagina; + auditoria(id).

Fora de pacote: Pagina<T> <<record>>: + registros: List<T>; + numero: long; + tamanho: int; + totalRegistros: long; + totalPaginas(); + temAnterior(); + temProxima().

Pacote "web": OperacaoController, CompraController, RelatorioController (estereótipo <<Controller>>).

Relacionamentos:
- Composição: PedidoCompra (1) ◆— (0..*) Item.
- Associação: PedidoCompra -> Status.
- Generalização: as 4 subclasses -> Relatorio; RegraNegocioException -> RuntimeException.
- Agregação: RelatorioService (1) ◇— (4) Relatorio.
- Dependências (tracejadas): RelatorioService ..> FiltroRelatorio, ResultadoRelatorio, Pagina; Relatorio ..> ConsultaRelatorio; EstoqueService ..> SaldoEstoque; CompraService ..> PedidoCompra; SaldoEstoque, PedidoCompra e FiltroRelatorio ..> Validacao; SaldoEstoque e PedidoCompra ..> RegraNegocioException (lança).
- Associações: EstoqueService, CompraService e RelatorioService -> Acesso; OperacaoController -> EstoqueService; CompraController -> CompraService e EstoqueService; RelatorioController -> RelatorioService.
```
