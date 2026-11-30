# Estrutura e manutenção do projeto

Revisão de 30/11/2026. O projeto Maven permanece na raiz.

| Local | Responsabilidade |
|---|---|
| `src/main/java/br/edu/unoesc/pince/web/` | Rotas HTTP, parâmetros, modelos e seleção de telas |
| `consulta/` | Consultas gerais, resultados tipados e repositório JDBC |
| `cadastro/` | Tipos permitidos, validação e persistência dos cadastros |
| `estoque/`, `compra/`, `configuracao/`, `relatorio/` | Serviços organizados por funcionalidade |
| `dominio/` | Regras de saldo, pedido e validações sem dependência de HTML |
| `seguranca/` | Login, perfis, sessões, contas e provisionamento |
| `Pagina.java` | Contrato de paginação compartilhado |
| `src/main/resources/templates/` | HTML agrupados por funcionalidade; [catálogo de rotas e arquivos](../sistema/telas.md) |
| `src/main/resources/static/` | CSS e recursos públicos |
| `src/main/resources/db/migration/` | Migrações Flyway versionadas; não reescrever migrações já aplicadas |
| `src/test/` | Testes de domínio e integração em base separada |
| `docs/` | Documentação atual; `historico/` preserva materiais anteriores |
| `sql/` | Referências acadêmicas e scripts operacionais; não substituem Flyway |
| `scripts/` | Automação de operação e validação |

As pastas Java da tabela são relativas ao pacote `br.edu.unoesc.pince`. Os serviços de estoque e compras ainda usam JDBC diretamente; a separação em pacotes não implica uma camada de repositórios completa para todos os módulos.

## Encontrar uma funcionalidade

1. Busque sua URL em `web/` (`@GetMapping` / `@PostMapping`).
2. O retorno do controller identifica o HTML, por exemplo `compra/detalhe`.
3. Abra o serviço chamado pelo controller para regras e permissões.
4. Consulte as migrações para constraints, procedures, triggers e índices.

Exemplos na raiz do projeto:

```powershell
rg -n 'GetMapping|PostMapping' src/main/java/br/edu/unoesc/pince/web
rg -n 'th:fragment|th:replace' src/main/resources/templates
rg -n 'exigir\(' src/main/java/br/edu/unoesc/pince
mvn test
```

## Convenções

HTML usa UTF-8, indentação de dois espaços e fragmentos em `fragmentos/layout.html`. As URLs públicas foram preservadas. Novas telas devem usar título específico e o fragmento de navegação. Formulários de escrita usam POST com `th:action`, permitindo a inclusão de CSRF pelo Spring/Thymeleaf. Ocultar um link não substitui a autorização no serviço.

Java foi formatado com Google Java Format 1.28.0; HTML com Prettier 3.6.2. `.editorconfig` e `.prettierrc.json` registram as convenções. Evite alterações manuais nos SVG/PNG: regenere-os a partir de PlantUML conforme o [guia dos diagramas](../diagramas/modelos-software.md).
