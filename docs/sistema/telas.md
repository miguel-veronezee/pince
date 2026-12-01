# Catálogo de telas

As telas ficam em `src/main/resources/templates/`, agrupadas por funcionalidade. A página inicial permite buscar produtos por nome ou código de barras; consultas, disponibilidade e histórico mantêm seus filtros e paginação.

| Rota | HTML | Acesso |
|---|---|---|
| `/login` | [conta/login.html](../../src/main/resources/templates/conta/login.html) | Público |
| `/` | [inicio/index.html](../../src/main/resources/templates/inicio/index.html) | Autenticado |
| `/consultas` | [consulta/index.html](../../src/main/resources/templates/consulta/index.html) | Autenticado |
| `/disponibilidade` | [estoque/disponibilidade.html](../../src/main/resources/templates/estoque/disponibilidade.html) | Autenticado |
| `/historico` | [estoque/historico.html](../../src/main/resources/templates/estoque/historico.html) | Autenticado |
| `/estoque` | [estoque/movimentacao.html](../../src/main/resources/templates/estoque/movimentacao.html) | Operador ou administrador |
| `/custos-iniciais` | [estoque/custos-iniciais.html](../../src/main/resources/templates/estoque/custos-iniciais.html) | Administrador |
| `/cadastros` | [cadastro/index.html](../../src/main/resources/templates/cadastro/index.html) | Exibe somente tipos permitidos |
| `/cadastros/{nome}` | [cadastro/lista.html](../../src/main/resources/templates/cadastro/lista.html) | Perfil do tipo de cadastro |
| `/cadastros/{nome}/formulario` | [cadastro/formulario.html](../../src/main/resources/templates/cadastro/formulario.html) | Perfil do tipo de cadastro |
| `/vinculos` | [cadastro/vinculos.html](../../src/main/resources/templates/cadastro/vinculos.html) | Operador ou administrador |
| `/pedidos` | [compra/lista.html](../../src/main/resources/templates/compra/lista.html) | Gestor ou administrador |
| `/pedidos/{id}` | [compra/detalhe.html](../../src/main/resources/templates/compra/detalhe.html) | Gestor ou administrador |
| `/relatorios` | [relatorio/index.html](../../src/main/resources/templates/relatorio/index.html) | Gestor ou administrador |
| `/usuarios` | [administracao/usuarios.html](../../src/main/resources/templates/administracao/usuarios.html) | Administrador; bloqueado na demonstração |
| `/senha` | [conta/senha.html](../../src/main/resources/templates/conta/senha.html) | Própria conta; bloqueado na demonstração |
| `/configuracoes` | [configuracao/index.html](../../src/main/resources/templates/configuracao/index.html) | Preferências próprias; organização só administrador |
| Erros de negócio e parâmetros | [erros/erro.html](../../src/main/resources/templates/erros/erro.html) | Resposta da operação |
| Cabeçalho e navegação | [fragmentos/layout.html](../../src/main/resources/templates/fragmentos/layout.html) | Compartilhados |

`POST /logout` encerra a sessão. `/relatorios/csv` entrega um arquivo, sem template. Todos os perfis usam a mesma tela de login; as permissões dependem da conta salva no banco.

## Capturas e fluxo de uso

Capturas reais de 01/12/2026, em navegador Chromium com área de 1440×1000 pixels. A aplicação executou em 127.0.0.1:18086, perfil seguro, na base temporária pince_documentacao. Os dados são fictícios, provenientes de sql/06_dados_demonstracao.sql; não há informações da base compartilhada. As imagens mostram a área visível, podendo haver mais registros abaixo da rolagem.

Fonte das figuras: capturas da aplicação local realizadas nesta revisão.


### Figura 1 — Acesso ao sistema

![Acesso ao sistema](imagens/login.png)

O usuário entra com a conta fornecida pelo administrador. As operações seguintes dependem do perfil cadastrado.

### Figura 2 — Página inicial

![Página inicial](imagens/inicio.png)

A busca localiza produtos por nome ou código de barras. Os atalhos levam às consultas, movimentações, fornecedores, pedidos e relatórios.

### Figura 3 — Cadastro de produtos

![Cadastro de produtos](imagens/produtos.png)

A lista reúne identificação, estoque mínimo e referências de classificação. O formulário permite incluir ou editar; a exclusão é recusada quando há vínculos que precisam ser preservados.

### Figura 4 — Entrada e saída de materiais

![Entrada e saída de materiais](imagens/estoque.png)

O operador escolhe tipo, lote, setor e quantidade. O valor informado é usado nas entradas; a saída utiliza o custo médio do lote. O sistema revalida saldo e validade antes de gravar.

### Figura 5 — Histórico de movimentações

![Histórico de movimentações](imagens/historico.png)

Os filtros permitem acompanhar entradas e saídas por lote, produto, setor e período. Cada registro identifica quantidade, valor e responsável.

### Figura 6 — Pedidos de compra

![Pedidos de compra](imagens/pedidos.png)

A tela cria um pedido com seu primeiro item e lista o estado de cada compra. O detalhe permite acompanhar itens, recebimentos e auditoria. A massa fictícia inclui os cinco estados do pedido.

### Figura 7 — Estoque abaixo do mínimo

![Estoque abaixo do mínimo](imagens/relatorios.png)

O relatório identifica produtos que precisam de reposição. Na captura, Papel A4 branco tem saldo 1 e mínimo 5. A consulta pode ser filtrada e exportada para CSV.
