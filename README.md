# PINCE: Plataforma Integrada de Controle de Estoque

Trabalho integrado de Programação II, Engenharia de Software I e Banco de Dados II: Ciência da Computação, UNOESC.

**Autores:** André Gabriel Sikorski Boeno, Ismael Stefanello Signor, Matheus Guaresi Furlan e Miguel Veroneze Rodrigues. [Identificação acadêmica](docs/projeto/contexto-academico.md).

> Entrega em consolidação. A [conferência dos critérios](docs/entrega/conferencia-requisitos.md) identifica evidências e pendências. O modelo de artigo da trilha ainda precisa ser disponibilizado para conferir a formatação UNOESC/ABNT.

## Resumo

O PINCE é uma aplicação web para controlar materiais de almoxarifado. O sistema reúne cadastros, lotes, entradas e saídas, pedidos de compra, auditoria e relatórios. A implementação utiliza Java 21, Spring Boot, Thymeleaf e PostgreSQL, com migrações Flyway e testes automatizados. Esta entrega descreve as funcionalidades existentes e as limitações ainda identificadas.

**Palavras-chave:** almoxarifado; controle de estoque; Java; PostgreSQL.

## 1. Introdução e modelo de negócio

O controle de materiais exige conhecer saldo, localização, origem, destino e responsáveis pelas movimentações. O projeto organiza essas informações e permite acompanhar compras e consumo por setor e categoria.

O administrador gerencia usuários e dados de apoio; o operador mantém produtos, fornecedores e movimentações; o gestor acompanha compras e relatórios. Consulte o [modelo de negócio](docs/projeto/modelo-negocio.md) e o [catálogo de requisitos](docs/requisitos/requisitos.md).

## 2. Desenvolvimento

A aplicação separa controllers, serviços, domínio e consultas JDBC. SaldoEstoque e PedidoCompra encapsulam regras de negócio. Uma classe abstrata de relatório e quatro especializações demonstram herança e polimorfismo. As movimentações usam transações e procedimentos armazenados para manter os saldos de produto e lote consistentes.

Foram desenvolvidos cadastros, autenticação, permissões, compras com recebimento parcial, auditoria e exportação CSV. O [planejamento Kanban](docs/planejamento/planejamento-kanban.md) contém uma proposta de processo; a evidência de sua aplicação pela equipe ainda precisa ser registrada.

### 2.1. Telas do sistema

O [catálogo de telas](docs/sistema/telas.md) relaciona as interfaces existentes e seus arquivos. **Faltam capturas reais das telas em execução**, com legendas e descrição dos fluxos, para completar esta seção do artigo.

### 2.2. Scripts de criação da base de dados

- [Criação do banco acadêmico](sql/01_create_database.sql), [tabelas](sql/02_create_tables.sql) e [índices](sql/03_indexes.sql).
- [V1: estrutura inicial da aplicação](src/main/resources/db/migration/V1__estrutura_base.sql).
- [V2: estoque, compras, views, procedures e auditoria](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql).
- [V3: auditoria de custo inicial](src/main/resources/db/migration/V3__auditoria_custo_inicial.sql).

Os scripts acadêmicos são referências anteriores; o esquema atual da aplicação é controlado pelo Flyway. Consulte a [evolução do banco](docs/banco-de-dados/evolucao-banco.md) antes de usar bases existentes.

### 2.3. Modelo relacional e normalização

O [diagrama relacional atual](docs/banco-de-dados/diagrama.md) descreve produtos, fornecedores, lotes, pedidos, movimentos e auditorias. A documentação explica a separação de dependências e os saldos materializados mantidos por transações.

### 2.4. Diagramas UML

- [Casos de uso e fonte PlantUML](docs/diagramas/modelos-software.md).
- [Sequência, atividades, estados e classes](docs/diagramas/implementacao.md).

O fluxo de atividades ainda requer revisão para notação UML de atividades; a conferência registra essa limitação.

### 2.5. SELECTs e relatórios

Os relatórios cobrem estoque mínimo, saídas por período, produtos por fornecedor e consumo por categoria/unidade. Há filtros, paginação e exportação CSV.

- [Descrição dos relatórios](docs/relatorios/relatorios.md).
- [Scripts SELECT acadêmicos](sql/05_consultas.sql).
- [Consultas usadas pela aplicação](src/main/java/br/edu/unoesc/pince/relatorio/).

As consultas Java usam junções, mas ainda não utilizam as views criadas em V2. Falta consolidar os scripts atuais com essas views para atender integralmente ao requisito de Banco de Dados II.

### 2.6. Dicionário de dados

O [dicionário PDF histórico](docs/historico/banco-de-dados/data_dicionary_pince.pdf) foi preservado. A atualização completa para o esquema V1-V3 ainda está pendente; o diagrama e os comentários SQL não substituem esse dicionário.

## 3. Resultados e validação

Na execução de 23/11/2026, **40 testes foram aprovados**, incluindo domínio, integração com PostgreSQL, permissões de administrador e funcionário, idempotência, compras, retiradas concorrentes, configurações por usuário e encerramento de sessão após troca de senha. O JAR foi gerado com sucesso. A migração V4 acrescenta preferências pessoais e identificação da organização; a aplicação visual dos temas ainda está pendente.

A [matriz de conferência](docs/entrega/conferencia-requisitos.md) avalia cada item do enunciado. As principais pendências são privilégios SQL, backup/restauração comprovada, uso das views nos relatórios, revisão de índices, JavaDoc, legibilidade, capturas, dicionário e evidências reais de planejamento e publicação no GitHub.

## 4. Conclusões

O projeto reúne uma base funcional para controle de estoque, com regras de negócio e persistência transacional. Os testes sustentam os cenários verificados, mas não comprovam homologação completa, desempenho em produção ou atendimento integral ao enunciado. As [conclusões detalhadas](docs/projeto/conclusoes.md) registram resultados e limites sem presumir ganhos não medidos.

## Referências e materiais

O enunciado utilizado foi fornecido pelo usuário nesta revisão. O modelo UNOESC e os dados bibliográficos das fontes acadêmicas ainda devem ser incorporados conforme a trilha e as orientações docentes. Esta lista de artefatos não substitui as referências bibliográficas exigidas.

## Executar e navegar no projeto

**Acesso local:** a execução padrão usa o perfil `seguro` e exige login em <http://localhost:8080>. A página **Mais opções → Configurações** permite salvar preferências da conta e, para administradores, o nome da organização. Para usar o modo local sem login, selecione explicitamente `--spring.profiles.active=demonstracao`; esse perfil não deve ser publicado.

Use JDK 21 e PostgreSQL. A preparação do banco, variáveis de conexão, primeiro administrador, execução e testes estão no [guia de execução](docs/guias/execucao.md).

| Pasta | Finalidade |
|---|---|
| [docs/](docs/README.md) | Documentação organizada por finalidade |
| [src/](src/) | Código, telas, migrações e testes |
| [sql/](sql/) | Scripts acadêmicos de referência |

O projeto Maven fica nesta raiz. Importe o pom.xml no Eclipse; não é necessária uma pasta programacao/.
