# PINCE — Plataforma Integrada de Controle de Estoque

Trabalho Final Integrado de Programação II, Engenharia de Software I e Banco de Dados II — Ciência da Computação, UNOESC São Miguel do Oeste.

## Resumo

O PINCE é uma aplicação web para acompanhar os materiais de um almoxarifado. Reúne produtos, fornecedores, lotes, entradas, saídas e pedidos de compra em uma mesma base. Cada movimentação identifica o responsável e o setor envolvido. Relatórios ajudam a localizar materiais, acompanhar o consumo e identificar produtos que precisam de reposição.

O projeto utiliza Java 21, Spring Boot e PostgreSQL. As regras de estoque combinam validação em Java e operações transacionais no banco. Esta documentação apresenta o sistema implementado, os artefatos das três disciplinas e os pontos que ainda dependem da equipe para concluir a entrega.

**Palavras-chave:** almoxarifado; controle de estoque; programação orientada a objetos; banco de dados relacional.

## 1. Introdução e modelo de negócio

Um almoxarifado precisa saber o que tem disponível, onde cada material está e como o saldo mudou. O PINCE organiza esse fluxo desde o cadastro do produto até a compra e a distribuição para os setores.

O **operador** mantém produtos, fornecedores e lotes e registra movimentações. O **gestor** acompanha pedidos, recebimentos e relatórios. O **administrador** gerencia usuários e dados de apoio e também pode executar as operações dos demais perfis. Todos os usuários ativos consultam disponibilidade e histórico.

O processo começa pelo cadastro de produtos e fornecedores. Uma entrada direta ou o recebimento de um pedido aumenta o estoque; uma saída registra o consumo por setor. O sistema recusa retirada acima do saldo e de lote vencido. Compras podem ser recebidas em partes, preservando a quantidade ainda pendente. Consulte o [modelo de negócio](docs/projeto/modelo-negocio.md) para as regras e os limites do escopo.

## 2. Requisitos e desenvolvimento

| Área | Funcionalidades | Requisitos |
|---|---|---|
| Cadastros | Produtos, categorias, unidades, localizações, fornecedores, contatos, setores e usuários | RF01–RF10, RF12–RF13 |
| Estoque | Disponibilidade, localização, entrada, saída e histórico por lote | RF11, RF14–RF21, RF29–RF30, RF34–RF35 |
| Compras | Pedidos, itens, recebimento parcial, transições e auditoria | RF22–RF24, RF38–RF39 |
| Relatórios | Estoque mínimo, saídas, fornecimento, consumo e exportação CSV | RF25–RF28, RF36–RF37 |
| Acesso | Login, logout, troca de senha e permissões por perfil | RF31–RF33 |

O [catálogo de requisitos](docs/requisitos/requisitos.md) preserva os identificadores e critérios de aceite. Os requisitos de qualidade incluem persistência, integridade referencial, transações, acesso simultâneo, precisão decimal e recuperação por backup. As metas de desempenho ainda precisam de volume e tempo de resposta definidos pela equipe.

### Tecnologias e organização do Java

| Tecnologia | Uso no projeto |
|---|---|
| Java 21 | Regras de negócio e aplicação |
| Spring Boot e Spring Security | Inicialização, rotas, transações e controle de acesso |
| Thymeleaf, HTML e CSS | Interface web |
| JDBC e PostgreSQL | Consultas e persistência |
| Flyway | Aplicação ordenada das migrações de banco |
| JUnit e MockMvc | Testes de regras, serviços e rotas |
| PlantUML e Mermaid | Diagramas UML e modelo relacional |
| Maven | Compilação, testes e empacotamento |

Os controllers recebem as requisições; os serviços verificam permissões e coordenam as operações. O domínio concentra regras que independem da interface. A persistência utiliza JDBC; os serviços de estoque e compras ainda executam SQL diretamente, enquanto os cadastros e consultas possuem repositórios próprios.

**Encapsulamento:** [SaldoEstoque](src/main/java/br/edu/unoesc/pince/dominio/SaldoEstoque.java) mantém a quantidade privada e permite alterá-la por entrada ou retirada validada. [PedidoCompra](src/main/java/br/edu/unoesc/pince/dominio/PedidoCompra.java) controla confirmação, cancelamento e recebimento.

**Herança e polimorfismo:** a classe abstrata [Relatorio](src/main/java/br/edu/unoesc/pince/relatorio/Relatorio.java) define o contrato `preparar(filtro)`. Suas quatro especializações montam consultas distintas. O serviço utiliza esse contrato comum para apresentar e exportar os resultados.

Como recursos adicionais, o sistema oferece CSV, preferências de aparência, recebimento parcial, auditoria e proteção contra lançamento duplicado por chave de operação. O [planejamento Kanban](docs/planejamento/planejamento-kanban.md) descreve o processo proposto; seu uso pela equipe ainda precisa de registros reais.

## 3. Telas do sistema

O [catálogo de telas](docs/sistema/telas.md) reúne rotas, permissões, arquivos HTML e evidências visuais. O fluxo principal passa por cadastro de produtos, movimentação de estoque, consulta de disponibilidade, compras e relatórios.

![Página inicial do PINCE](docs/sistema/imagens/inicio.png)

*Figura 1 — Página inicial. Fonte: captura da aplicação em 01/12/2026, com dados fictícios em base isolada.*

## 4. Banco de dados

### Modelo relacional e normalização

O [modelo relacional completo](docs/banco-de-dados/diagrama.md) apresenta tabelas, chaves e relações, com a justificativa de normalização. O recorte abaixo mostra o fluxo central; contatos, endereços, preferências e auditorias estão no modelo completo.

```mermaid
erDiagram
    CATEGORIA ||--o{ PRODUTO : classifica
    PRODUTO ||--o{ LOTE : possui
    LOTE ||--o{ MOVIMENTACAO : registra
    USUARIO ||--o{ MOVIMENTACAO : realiza
    SETOR ||--o{ MOVIMENTACAO : recebe
    FORNECEDOR ||--o{ PEDIDO : fornece
    PEDIDO ||--o{ ITEMPEDIDO : contem
    PRODUTO ||--o{ ITEMPEDIDO : compoe
    ITEMPEDIDO |o--o{ MOVIMENTACAO : recebimento
```

Produtos, fornecedores, categorias e unidades são separados para evitar repetição de informações. Os saldos de produto e lote são redundâncias deliberadas: as procedures os atualizam junto da movimentação, na mesma transação. O [dicionário de dados](docs/banco-de-dados/dicionario-atual.md) detalha campos, tipos, nulabilidade, restrições, índices e views.

### Scripts de criação e evolução

Em uma instalação nova, crie uma base vazia e deixe o Flyway aplicar as migrações. **Não execute os scripts acadêmicos 01–05 sobre a base da aplicação.** Eles documentam a versão inicial e não substituem o esquema atual.

| Artefato | Conteúdo |
|---|---|
| [Criação da base](sql/01_create_database.sql) | Comando de criação do banco acadêmico |
| [V1](src/main/resources/db/migration/V1__estrutura_base.sql) | Tabelas, chaves, constraints e comentários |
| [V2](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql) | Procedures, auditoria, triggers e quatro views |
| [V3](src/main/resources/db/migration/V3__auditoria_custo_inicial.sql) | Proteção do histórico de custo inicial |
| [V4](src/main/resources/db/migration/V4__configuracoes.sql) | Preferências e configuração da organização |
| [V5](src/main/resources/db/migration/V5__indices_consultas.sql) | Índices para consultas |
| [V6](src/main/resources/db/migration/V6__views_relatorios.sql) | Cinco views de relatórios com junções |
| [Dados fictícios](sql/06_dados_demonstracao.sql) | Massa para demonstração em base separada |
| [Políticas de acesso](sql/08_acessos.sql) | Usuários, grupos e concessões de privilégios |

As duas procedures são `registrar_entrada` e `registrar_saida`. Os quatro triggers protegem movimentações e auditorias contra alteração/exclusão e registram mudanças de estado dos pedidos. A política SQL separa o uso operacional (`pince_app`) da consulta de relatórios (`pince_leitor`), com grupos próprios. A migração usa uma conexão administrativa distinta. Veja [acessos](docs/banco-de-dados/evidencias-acessos.md) e [evolução do banco](docs/banco-de-dados/evolucao-banco.md).

### SELECTs e relatórios

| Relatório | Pergunta respondida | Disponibilidade |
|---|---|---|
| Estoque mínimo | Quais produtos precisam de reposição? | Tela, CSV e view |
| Saídas por período | Que materiais foram retirados, quando e para qual setor? | Tela, CSV e view |
| Produtos e fornecedores | Quem fornece cada produto e qual o preço cadastrado? | Tela, CSV e view |
| Consumo por categoria e unidade | Quanto cada categoria consumiu, sem somar unidades incompatíveis? | Tela, CSV e view |
| Pedidos de compra | Qual o total e o percentual recebido de cada pedido? | View SQL; a interface de compras mostra os pedidos |

Os [SELECTs atuais](sql/07_relatorios_atuais.sql) e a [descrição dos relatórios](docs/relatorios/relatorios.md) permitem conferir junções, filtros e agrupamentos. Há quatro tipos de relatório na interface e cinco views completas em V6. As quatro views de apoio de V2 completam o total de nove; a quantidade de views não corresponde à quantidade de telas.

### Backup e restauração

A [política de backup](docs/banco-de-dados/backup-restore.md) define cópia diária, retenção, responsáveis e metas de recuperação. Os [scripts operacionais](scripts/) geram dump, conferem integridade e restauram em base separada. Há registros de ensaios anteriores; a ativação do agendamento do banco compartilhado e a primeira segunda cópia externa ainda precisam de comprovação.

## 5. Diagramas UML

| Modelo | Evidência |
|---|---|
| Casos de uso | [Atores e funcionalidades](docs/diagramas/casos-de-uso.svg) |
| Sequência | [Saída de estoque](docs/diagramas/sequencia-registrar-saida.svg), [recebimento](docs/diagramas/sequencia-receber-pedido.svg) e [relatório](docs/diagramas/sequencia-relatorio.svg) |
| Atividades | [Movimentação](docs/diagramas/atividades-registrar-movimentacao.svg) e [compra](docs/diagramas/atividades-pedido-compra.svg) |
| Estados | [Ciclo do pedido](docs/diagramas/estados-pedido-compra.svg) |
| Classes | [Domínio, serviços e relatórios](docs/diagramas/classes.svg) |

As [explicações e fontes editáveis](docs/diagramas/modelos-software.md) relacionam os diagramas com o código. Os desenhos apresentam os fluxos principais e um recorte das classes; não representam todos os caminhos de erro.

## 6. Resultados e avaliação dos requisitos

Na revisão de **01/12/2026**, `mvn verify` executou **53 testes, sem falhas, erros ou testes ignorados**, em PostgreSQL 18.3 temporário. O JAR foi gerado. A suíte verifica regras de domínio, persistência, recebimentos, concorrência, autenticação, permissões, relatórios e configuração. A [validação](docs/entrega/validacao-final.md) registra ambiente e limites.

A [conferência item a item](docs/entrega/conferencia-requisitos.md) mostra o atendimento ao enunciado. A implementação possui os principais recursos técnicos, mas a entrega acadêmica ainda exige completar a documentação JavaDoc, comprovar a metodologia de planejamento, conferir o formato acadêmico e realizar apresentação e avaliações individuais. Publicação em nuvem não aparece como requisito no enunciado fornecido.

## 7. Conclusões

O PINCE reúne em uma aplicação o cadastro de materiais, a movimentação de estoque e o acompanhamento de compras. A integração entre Java e PostgreSQL permite aplicar regras antes da gravação e preservar a consistência dentro da transação. A hierarquia de relatórios demonstra como diferentes consultas podem compartilhar o mesmo contrato sem misturar suas regras.

Os testes oferecem evidência para os cenários exercitados. Ainda não foram medidos ganhos de produtividade, desempenho com grande volume de dados ou resultados de uso em um almoxarifado real. O trabalho também depende dos registros de participação e planejamento da equipe e da conferência das orientações acadêmicas antes da entrega final.

## 8. Estrutura e execução

```text
pince/
├── README.md                     # apresentação do trabalho
├── pom.xml                       # projeto Maven
├── src/main/java/                # aplicação Java
├── src/main/resources/templates/ # telas
├── src/main/resources/db/migration/ # esquema atual, V1–V6
├── src/test/                     # testes automatizados
├── sql/                          # consultas e scripts complementares
├── scripts/                      # backup, restore e verificações
└── docs/                         # documentação de apoio
```

Use **JDK 21** e PostgreSQL. Importe o `pom.xml` desta raiz no Eclipse ou execute `.\mvnw.cmd spring-boot:run` no Windows (`./mvnw spring-boot:run` no Linux/macOS). A aplicação abre em <http://localhost:8080> com login obrigatório.

O [guia de execução](docs/guias/execucao.md) explica a conexão local ou ao banco compartilhado no Supabase, o primeiro administrador e os testes em base separada. Credenciais ficam em variáveis de ambiente ou em `application-local.properties`, ignorado pelo Git. O [mapa do projeto](docs/guias/estrutura-projeto.md) ajuda a localizar as classes. O [guia de publicação](docs/guias/publicacao.md) descreve uma implantação futura.

## Desenvolvedores

| Nome | Matrícula |
|---|---|
| André Gabriel Sikorski Boeno | 438957 |
| Ismael Stefanello Signor | 453522 |
| Matheus Guaresi Furlan | 448865 |
| Miguel Veroneze Rodrigues | 446131 |

O projeto evolui o trabalho de Banco de Dados I. As contribuições individuais devem ser descritas pelos próprios integrantes com base nas atividades realizadas.

## Referência de organização

A organização da entrega foi revista a partir do [exemplo Hotel Paraíso, de Roberson Junior Fernandes Alves](https://github.com/robersonjfa/bd2-exemplo-hotel), consultado em 01/12/2026 e indicado como referência pelo solicitante. Foram adotados o README como ponto de entrada e a separação dos artefatos por finalidade, mantendo a estrutura Maven do PINCE.

O exemplo orienta a organização do repositório. A conformidade com o modelo de artigo UNOESC e com as orientações ABNT da disciplina ainda requer conferência do material da trilha; as fontes bibliográficas utilizadas pela equipe devem ser incluídas na redação final.
