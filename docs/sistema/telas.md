# Telas do sistema

Inventário baseado nos templates existentes. A página inicial possui capturas de desktop e celular abaixo. As figuras das demais telas ainda precisam ser consolidadas para o artigo; links para HTML não substituem essas evidências.

| Tela | Fonte | Evidência visual a produzir |
|---|---|---|
| Login | [login.html](../../src/main/resources/templates/login.html) | Formulário de autenticação |
| Início | [index.html](../../src/main/resources/templates/index.html) | Atalhos para estoque, cadastro, movimentação e fornecedores |
| Consultas | [consultas.html](../../src/main/resources/templates/consultas.html) | Consulta filtrada com resultados em /consultas |
| Cadastros | [cadastros.html](../../src/main/resources/templates/cadastros.html), [lista](../../src/main/resources/templates/cadastro-lista.html), [formulário](../../src/main/resources/templates/cadastro-formulario.html) | Listagem e inclusão/edição de produto |
| Vínculos | [vinculos.html](../../src/main/resources/templates/vinculos.html) | Produto associado a fornecedor |
| Movimentação | [estoque.html](../../src/main/resources/templates/estoque.html) | Entrada, saída e mensagem de saldo insuficiente |
| Disponibilidade | [disponibilidade.html](../../src/main/resources/templates/disponibilidade.html) | Saldo e localização por lote |
| Histórico | [historico.html](../../src/main/resources/templates/historico.html) | Movimentos filtrados |
| Custos iniciais | [custos.html](../../src/main/resources/templates/custos.html) | Definição de custo de lote histórico |
| Compras | [pedidos.html](../../src/main/resources/templates/pedidos.html), [detalhe](../../src/main/resources/templates/pedido.html) | Pedido, recebimento parcial e auditoria |
| Relatórios | [relatorios.html](../../src/main/resources/templates/relatorios.html) | Resultado de cada um dos quatro relatórios |
| Usuários e senha | [usuarios.html](../../src/main/resources/templates/usuarios.html), [senha](../../src/main/resources/templates/senha.html) | Administração de contas e troca de senha |
| Tratamento de erro | [erro.html](../../src/main/resources/templates/erro.html) | Mensagem de operação recusada |

Guardar futuras capturas em `docs/sistema/imagens/`, com dados fictícios, legenda e explicação da atividade demonstrada. Capturas devem representar o sistema funcionando, sem expor credenciais ou dados pessoais reais.

## Página inicial atual

Capturas reais de 12/11/2026. A página inicial reúne atalhos; filtros e tabelas permanecem na página Consultas.

![Página inicial em desktop](imagens/inicio-desktop.png)

[Visualização da página inicial em celular](imagens/inicio-mobile.png).

## Validação desta revisão

- 29 testes automatizados aprovados, incluindo carga SQL repetida, cadastro e movimentação sem login, autenticação preservada, concorrência e relatórios.
- 24 rotas HTTP responderam sem falhas, incluindo os quatro relatórios e suas exportações CSV.
- Busca de produto conferida no navegador com resultado filtrado.
- Layout inspecionado em 1366 × 900 e 390 × 844; no celular, largura do conteúdo igual à largura da janela.
- O teste identificou uma requisição de ícone ausente. O ícone foi acrescentado e a nova sessão do navegador terminou sem erros ou avisos no console.

Essas verificações cobrem os cenários executados, sem garantir ausência de erros em qualquer situação futura.
