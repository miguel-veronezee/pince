# Catálogo de telas

HTML em `src/main/resources/templates/`, organizado por funcionalidade em 30/11/2026. As rotas continuam iguais. A página inicial permite buscar produtos por nome ou código de barras; consultas, disponibilidade e histórico mantêm seus filtros e paginação.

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

`POST /logout` encerra a sessão. `/relatorios/csv` entrega um arquivo, sem template. Os dois logins documentados (`adm` e `funcionario`) usam a mesma tela e controles de autenticação; as permissões dependem do perfil salvo no banco.

Este catálogo descreve arquivos e rotas. Capturas acadêmicas reais das telas continuam sendo um artefato separado da entrega.
