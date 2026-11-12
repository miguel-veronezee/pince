> Planejamento preservado da origem. Para execução atual, use [o guia da aplicação](../guias/execucao.md); para comportamento implementado, [os diagramas](../diagramas/modelos-software.md). O Maven fica na raiz, sem pasta programacao/.

# PINCE: roteiro de preparação com Java 21, Spring Boot e Eclipse

**Data:** 01/11/2026. **Objetivo:** revisar a estrutura do banco e orientar a criação do projeto pelo Spring Initializr, até sua importação e compilação no Eclipse.

O sistema será web, com páginas Thymeleaf no mesmo projeto Spring Boot. Inicialmente, será executado no próprio computador e acessado pelo navegador. Não é necessário publicar na internet para apresentar um sistema web.

**Este documento é um roteiro.** As mudanças no banco descritas abaixo são propostas: nenhum SQL foi alterado ou executado por esta revisão. A criação do projeto, a configuração da conexão e a implementação das funcionalidades também não foram realizadas.

## Como usar este roteiro

1. Ler o parecer do banco e registrar os ajustes antes de mapear entidades Java.
2. Preparar o JDK 21 e o Eclipse.
3. Gerar o projeto pelo Initializr com os valores indicados.
4. Organizar os arquivos, importar e conferir a compilação.
5. Usar o checklist final para identificar o que está pronto e o que pertence à próxima etapa.

## 1. Parecer sobre o banco

### 1.1. Resultado da revisão

**O banco é uma base adequada para iniciar o PINCE, com ajustes pontuais de tipos e integridade. Não é necessário refazer toda a modelagem.** A revisão considera os scripts presentes neste repositório, sem avaliar a cobertura de todas as funcionalidades futuras.

Arquivos de referência:

- [Criação das tabelas](../../sql/02_create_tables.sql).
- [Índices](../../sql/03_indexes.sql).
- [Dados de exemplo](../../sql/04_dados_exemplos.sql) e [consultas](../../sql/05_consultas.sql).
- [Evolução do banco](../banco-de-dados/evolucao-banco.md) e [requisitos integrados](../requisitos/requisitos-integrados.md).

O SQL atual é a referência para os tipos efetivamente declarados. Alguns materiais históricos podem mostrar estruturas anteriores. Não foi feita uma nova execução dos scripts em PostgreSQL nesta revisão.

### 1.2. O que já está adequado

- As chaves primárias `SERIAL` e as chaves estrangeiras `INT4` são compatíveis. `INT4` é outro nome para `INTEGER`.
- Os preços usam `NUMERIC(10,2)`, apropriado para valores exatos com duas casas decimais.
- Fabricação e vencimento usam `DATE`, pois representam datas sem horário.
- CEP, CNPJ, telefone e código de barras usam texto. Isso preserva zeros iniciais e permite caracteres quando aplicável.
- `usuario.ativo` usa `BOOLEAN`, e `usuario.senha` tem espaço para um hash codificado em `VARCHAR(255)`.
- Há restrições para impedir saldos negativos, quantidades de movimentação e item não positivas, preços negativos, datas invertidas e status desconhecidos.
- O login já tem unicidade e uma regra de normalização para minúsculas, sem espaços nas extremidades.
- `produto_fornecedor` tem uma chave composta válida. Não precisa receber um ID artificial apenas para ser usado com JPA; seu mapeamento exigirá uma chave composta Java.

O tamanho da coluna de senha não gera nem valida hashes. Os usuários de exemplo estão inativos e não fornecem credenciais utilizáveis.

### 1.3. Ajustes prioritários antes das entidades Java

| Objeto | Situação atual | Proposta e justificativa |
|---|---|---|
| Quantidades e saldos | `INTEGER`, sem frações | Usar `NUMERIC(14,3)` nos cinco campos indicados abaixo, pois o sistema deverá aceitar quantidades como 1,5 kg. |
| `cidade.nome` | `UNIQUE` global | Remover a unicidade isolada e usar `UNIQUE (id_estado, nome)`. Cidades em estados diferentes podem ter o mesmo nome. |
| `bairro.nome` | `UNIQUE` global | Remover a unicidade isolada e usar `UNIQUE (id_cidade, nome)`. Diferentes cidades podem ter um bairro Centro. |
| `estado.sigla` | Sem unicidade | Acrescentar `UNIQUE (sigla)` para impedir duas linhas para a mesma UF. |
| `fornecedor.cnpj` | Sem unicidade | Manter `VARCHAR(14)` e acrescentar `UNIQUE`, considerando uma linha de fornecedor por CNPJ. |

Os campos de quantidade a alterar em conjunto são:

1. `produto.estoque_atual`.
2. `produto.estoque_minimo`.
3. `lote.quantidade`.
4. `movimentacao.quantidade`.
5. `itempedido.quantidade`.

`NUMERIC(14,3)` significa 14 dígitos no total, sendo três depois da vírgula e onze antes dela. Permite, por exemplo, `1.500`, `0.750` e `25.000`. Em literais SQL, o separador decimal é ponto. A futura interface pode apresentar vírgula conforme a localização brasileira.

Preservar os `CHECKs`: saldo e quantidade de lote podem ser zero; quantidade de movimento e de item deve ser maior que zero. Uma coluna decimal não define quais unidades aceitam frações: essa regra deverá ser tratada na implementação. Também será necessário validar a escala na entrada, pois o PostgreSQL pode arredondar valores com mais casas do que a coluna suporta. [Referência de tipos numéricos](https://www.postgresql.org/docs/current/datatype-numeric.html).

**Exemplo de definição proposta, não uma migração pronta:**

```sql
quantidade NUMERIC(14,3) NOT NULL CHECK (quantidade > 0)
```

Para CNPJ, armazenar o valor sem pontuação e normalizar letras para maiúsculas. Não transformar em número nem restringir a entrada somente a dígitos: o formato alfanumérico continua usando 14 posições. A validação futura deverá contemplar os formatos oficiais e os dígitos verificadores. `VARCHAR(14)` limita o máximo, mas não exige sozinho exatamente 14 caracteres. [Receita Federal: CNPJ alfanumérico](https://www.gov.br/receitafederal/pt-br/acesso-a-informacao/acoes-e-programas/programas-e-atividades/cnpj-alfanumerico).

Antes de acrescentar unicidade em uma base existente, procurar duplicações e normalizar os dados. Uma restrição `UNIQUE` comum não iguala automaticamente textos com diferenças de caixa ou espaços. Os exemplos de unicidade pressupõem uma convenção consistente de cadastro. [Restrições do PostgreSQL](https://www.postgresql.org/docs/current/ddl-constraints.html).

### 1.4. Melhorias recomendadas, mas que não impedem gerar o projeto

| Objeto | Recomendação | Observação |
|---|---|---|
| `fornecedor.descrição` | Renomear para `descricao` | Acentos são aceitos, mas a padronização simplifica SQL, Java e ferramentas. Atualizar também exemplos e documentação. |
| `localizacao` | Adicionar `UNIQUE (galpao, corredor, prateleira, posicao)` | Evita cadastrar duas vezes a mesma posição física. |
| `pedido.data_pedido` e `movimentacao.data_movimentacao` | Preferir `TIMESTAMPTZ` | São instantes de eventos; apresentar no fuso `America/Sao_Paulo`. |
| Datas do lote | Permitir `NULL` quando não aplicáveis ou desconhecidas | Evita inventar validade para produtos que não a possuem. O tipo continua sendo `DATE`. |
| `email_fornecedor.email` | Considerar ampliar de 100 para 254 caracteres | O limite atual pode rejeitar endereços longos; isso não substitui validação de formato. |
| `cep.codigo_cep` | Manter texto e acrescentar validação de oito dígitos | `CHAR(8)` sozinho não garante conteúdo válido. Não converter para inteiro. |

`TIMESTAMPTZ` representa um instante e não preserva o nome original do fuso. O fuso usado na apresentação é uma configuração separada. Se houver dados antigos sem fuso, a migração terá de interpretar corretamente seu horário original; não converter usando uma suposição silenciosa sobre o fuso da conexão. Os relatórios mensais também precisarão usar limites no fuso escolhido. [Datas e horários no PostgreSQL](https://www.postgresql.org/docs/current/datatype-datetime.html).

Se as datas do lote se tornarem opcionais, a restrição existente de vencimento maior ou igual à fabricação continuará comparando os valores quando ambos forem informados. O cadastro e os relatórios deverão tratar datas ausentes explicitamente.

### 1.5. Estruturas que exigem significado claro

**Localização no produto e no lote.** A proposta inicial é interpretar `produto.id_localizacao` como posição padrão e `lote.id_localizacao` como posição física efetiva. Isso é uma convenção proposta, não uma garantia do banco atual. A consulta de estoque mínimo hoje mostra a localização do produto. Não apresentar essa posição como localização efetiva de todos os lotes. O modelo atual pressupõe uma posição por lote; dividir o mesmo lote entre várias posições exigiria outra estrutura, fora desta preparação.

**Saldo no produto e no lote.** Manter os dois acompanha os requisitos atuais, mas cria redundância. Quando implementadas, as operações deverão manter o saldo do produto coerente com os lotes, na mesma transação. Os `CHECKs` apenas impedem valores inválidos em cada registro; não sincronizam as tabelas. A documentação já prevê procedures para atualizar saldos e triggers para validar/auditar, evitando atualizar duas vezes. A massa de exemplos ainda precisa de reconciliação antes da demonstração.

**Valores monetários.** Manter `NUMERIC(10,2)` como ponto de partida, com `BigDecimal` em Java. O limite positivo é `99.999.999,99`. Se futuramente o custo por unidade exigir quatro casas, revisar os três campos de preço de maneira consistente. Quantidade fracionada multiplicada por preço pode produzir mais de duas casas; o arredondamento dos totais será uma decisão explícita da implementação.

**Identificadores e nomes.** Manter os IDs `SERIAL`/`INTEGER` é suficiente para esta preparação. `BIGINT` e `IDENTITY` são alternativas, não correções obrigatórias. Também não é necessário renomear `itempedido` para usar JPA. `usuario.nivel_acesso` pode permanecer textual enquanto os perfis não forem fechados; a documentação atual os considera flexíveis.

**Número de lote.** Não acrescentar unicidade global automaticamente. Números podem se repetir entre produtos ou fabricantes. Uma chave de negócio dependerá da definição de lote adotada pelo grupo.

### 1.6. Revisão dos índices e dos scripts

- `idx_produto_codigo_barras` repete o índice criado pela restrição `UNIQUE` de `codigo_barras`; sua remoção é recomendada.
- `idx_produto_fornecedor_produto` é candidato à remoção porque `id_produto` é a primeira coluna da chave primária composta. Manter o índice de `id_fornecedor`, que não tem essa mesma cobertura.
- Se CNPJ receber `UNIQUE`, revisar também a remoção de `idx_fornecedor_cnpj`, que passará a ser redundante.
- Outros índices devem ser avaliados com as consultas e volumes reais. Não acrescentar ou remover todos os índices de uma vez por convenção.

O README e a documentação de evolução citam `sql/06_migracao_integridade.sql`, mas esse arquivo não está presente nesta cópia revisada. Não seguir essa instrução de migração até recuperar ou corrigir o procedimento.

O arquivo `01_create_database.sql` contém `DROP DATABASE IF EXISTS pince`: ele apaga uma base existente e não deve ser usado para atualizar dados que precisam ser preservados. Nenhum script SQL precisa ser executado para gerar e compilar o projeto deste roteiro.

### 1.7. Correspondência entre SQL e Java

| Tipo/campo SQL | Tipo Java recomendado | Uso |
|---|---|---|
| ID `SERIAL` / `INTEGER` | `Integer` | Permite ID nulo antes da persistência. |
| Quantidade proposta `NUMERIC(14,3)` | `BigDecimal` | Quantidades e saldos exatos com frações. |
| Preço `NUMERIC(10,2)` | `BigDecimal` | Dinheiro; evitar `float` e `double`. |
| `VARCHAR`, CEP, CNPJ e telefone | `String` | Identificadores textuais não são números para cálculos. |
| `DATE` | `LocalDate` | Fabricação e validade. |
| `TIMESTAMP` atual | `LocalDateTime` | Horário sem informação de fuso. |
| `TIMESTAMPTZ` proposto | `OffsetDateTime` | Instante com deslocamento; apresentação no fuso escolhido. |
| `BOOLEAN NOT NULL` | `boolean` | Estado ativo/inativo. |
| Status textual e tipo E/S | Enum Java com mapeamento explícito | Persistir os valores previstos no SQL, não a posição numérica do enum. |

As FKs poderão ser representadas como associações JPA nas entidades. A tabela mostra os tipos dos valores, não obriga criar um atributo inteiro para cada relacionamento. Quando houver entidade com chave composta, definir seu mapeamento próprio.

## 2. Preparar o ambiente Windows

### 2.1. Instalar e conferir o JDK 21

Instalar um **JDK 21** para a arquitetura do computador. Uma opção é o Eclipse Temurin, selecionando a versão 21 na distribuição oficial. O JDK inclui ferramentas como `javac`; um ambiente somente de execução não basta para desenvolver. [Instalação oficial do Temurin no Windows](https://adoptium.net/installation/windows).

No instalador, habilitar a configuração de `JAVA_HOME` e a inclusão do Java no `PATH`, quando essas opções estiverem disponíveis. Se o JDK 21 já estiver instalado, conferir a configuração antes de reinstalar.

Para configurar manualmente no Windows:

1. Pesquisar por **Editar as variáveis de ambiente da sua conta** no menu Iniciar.
2. Criar ou ajustar `JAVA_HOME` para a pasta real do JDK 21, sem acrescentar `bin` ao final.
3. Editar `Path` e incluir `%JAVA_HOME%\bin`.
4. Confirmar as janelas e abrir um novo PowerShell. Reiniciar o Eclipse se ele já estava aberto.

Exemplo ilustrativo de valor: `C:\Program Files\Eclipse Adoptium\jdk-21...`. Substituir pelo nome real da pasta; as reticências não fazem parte de um caminho válido. Não apagar outras entradas do `Path`.

Executar no novo terminal:

```powershell
java -version
javac -version
$env:JAVA_HOME
Get-Command java | Select-Object Source
Get-Command javac | Select-Object Source
```

Resultado esperado: Java e compilador indicam `21` ou `21.0.x`, `JAVA_HOME` aponta para o JDK 21 e os executáveis resolvidos são coerentes. Se não forem, verificar a precedência de outras instalações no `Path`.

### 2.2. Preparar o Eclipse

Usar uma edição com ferramentas Java e integração Maven, como **Eclipse IDE for Enterprise Java and Web Developers**, com suporte ao Java 21. [Downloads oficiais do Eclipse](https://www.eclipse.org/downloads/packages/).

Spring Tools é opcional nesta etapa: a geração será pelo navegador e a importação será como Maven. Não é necessário instalar um Tomcat externo para o projeto JAR proposto.

Para registrar o JDK no Eclipse:

1. Abrir **Window → Preferences → Java → Installed JREs**.
2. Clicar em **Add → Standard VM → Next**.
3. Em **JRE home**, selecionar a pasta raiz real do JDK 21.
4. Dar um nome identificável, por exemplo `JDK 21`, e concluir.
5. Em **Java → Installed JREs → Execution Environments**, selecionar `JavaSE-21` e associá-lo ao JDK 21.
6. Clicar em **Apply and Close**.

Apesar do nome do menu ser “Installed JREs”, selecionar a instalação do JDK. [Como adicionar uma definição de Java no Eclipse](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/tasks/task-add_new_jre.htm).

**Java do Eclipse e Java do projeto são configurações diferentes.** O Eclipse pode exigir uma versão mais nova para iniciar, conforme a versão instalada. Isso não obriga alterar o PINCE: manter o projeto, a execução da aplicação e o Maven configurados para JDK 21. Não substituir o Java de inicialização do Eclipse por uma versão que ele não suporte.

### 2.3. O que não precisa estar pronto ainda

- O PostgreSQL não precisa estar em execução para gerar o ZIP e compilar o projeto inicial.
- Não é necessário instalar Maven globalmente: o projeto terá Maven Wrapper.
- Não são necessários Node.js, React ou outro projeto de frontend para Thymeleaf.
- Não é necessário contratar hospedagem ou configurar domínio para usar o sistema localmente.

## 3. Criar o projeto no Spring Initializr

### 3.1. Preencher os campos

Abrir [Spring Initializr](https://start.spring.io/) no navegador e preencher:

| Campo | Valor | Significado |
|---|---|---|
| Project | **Maven** | Gerencia dependências e etapas de compilação pelo `pom.xml`. |
| Language | **Java** | Linguagem do projeto. |
| Spring Boot | **Versão estável mais recente compatível com Java 21** | Não selecionar `SNAPSHOT`, `M1`, `M2` ou `RC`. |
| Group | `br.edu.unoesc` | Identifica a organização nas coordenadas Maven. |
| Artifact | `pince` | Nome do artefato e base do nome do pacote gerado. |
| Name | `pince` | Nome do projeto. |
| Description | `Plataforma Integrada de Controle de Estoque` | Descrição do sistema. |
| Package name | `br.edu.unoesc.pince` | Pacote raiz das classes Java. |
| Packaging | **Jar** | Aplicação com servidor web incorporado. |
| Java | **21** | Versão obrigatória para o PINCE. |

Se houver campo de formato de configuração, escolher **Properties** para acompanhar este roteiro. Se aparecer “Maven Project” em vez de “Maven”, é a mesma escolha pretendida.

A lista de versões do serviço muda. Na consulta desta revisão, a documentação corrente do Spring Boot incluía Java 21 entre as versões compatíveis. Conferir os requisitos da versão estável escolhida e registrar a versão efetivamente gerada no `pom.xml`; não trocar versões manualmente só para acompanhar um tutorial antigo. [Requisitos oficiais do Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html).

### 3.2. Adicionar as dependências

Em **Add Dependencies**, pesquisar e selecionar:

| Dependência | Por que incluir |
|---|---|
| **Spring Web** | Receber requisições do navegador e usar Spring MVC com servidor web incorporado. |
| **Thymeleaf** | Gerar páginas HTML com dados fornecidos pelo Java. |
| **Spring Data JPA** | Preparar persistência e futuros repositórios de acesso às entidades. |
| **PostgreSQL Driver** | Disponibilizar o driver JDBC para conexão ao PostgreSQL. |
| **Validation** | Validar os dados dos futuros formulários e objetos de entrada. |
| **Spring Boot DevTools** | Facilitar o desenvolvimento com reinicialização após alterações compiladas. |

Selecionar o suporte web MVC/Servlet, não WebFlux. O guia oficial combina Spring Web, Thymeleaf e DevTools para páginas renderizadas no servidor. [Guia de conteúdo web com Spring MVC](https://spring.io/guides/gs/serving-web-content/).

Não selecionar Lombok, Spring Security, H2, Flyway ou Liquibase neste primeiro passo. Isso mantém o roteiro concentrado na criação. Segurança será necessária na etapa de autenticação; migrações serão definidas antes de automatizar alterações do esquema. Não substituir PostgreSQL por H2 para ocultar a falta de configuração da conexão.

Os nomes internos dos starters podem variar entre versões do Spring Boot. Deixar o Initializr gerar o conjunto compatível e o gerenciamento de versões; não copiar um `pom.xml` antigo por cima dele.

### 3.3. Revisar e gerar

Antes de baixar, conferir:

- [ ] Maven e Java selecionados.
- [ ] Java **21**.
- [ ] Spring Boot estável e compatível.
- [ ] Empacotamento JAR.
- [ ] Pacote `br.edu.unoesc.pince`.
- [ ] As seis dependências da tabela presentes.

Clicar em **Generate** e salvar o ZIP. O Initializr gera a estrutura inicial; ele não lê seus scripts SQL nem gera automaticamente entidades, formulários ou telas a partir das tabelas.

## 4. Extrair e organizar no repositório

1. Extrair o ZIP em uma pasta temporária pelo Explorador de Arquivos.
2. Localizar a pasta extraída que contém diretamente `pom.xml`, `mvnw.cmd` e `src`.
3. Na raiz do repositório PINCE, criar a pasta `programacao`.
4. Copiar o conteúdo daquela pasta para `programacao`, incluindo `.mvn` e os arquivos de configuração gerados.
5. Conferir que o resultado é `programacao/pom.xml`, sem a camada adicional `programacao/pince/pom.xml`.
6. Preservar as pastas `docs`, `sql` e o README da raiz.

O nome da pasta pode ser `programacao` enquanto o artefato Maven continua sendo `pince`. Não criar outro repositório Git dentro de `programacao`.

Estrutura esperada; alguns arquivos auxiliares e diretórios vazios podem variar com a versão do gerador:

```text
pince/
├── docs/
├── sql/
├── README.md
└── programacao/
    ├── .mvn/
    │   └── wrapper/
    │       └── maven-wrapper.properties
    ├── .gitignore
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/br/edu/unoesc/pince/
        │   │   └── PinceApplication.java
        │   └── resources/
        │       ├── application.properties
        │       ├── static/
        │       └── templates/
        └── test/
            └── java/br/edu/unoesc/pince/
                └── PinceApplicationTests.java
```

| Arquivo ou pasta | Função |
|---|---|
| `pom.xml` | Dependências, versão Java, versão Spring Boot e configuração Maven. |
| `PinceApplication.java` | Ponto de entrada gerado, com `main` e `@SpringBootApplication`. |
| `application.properties` | Configurações futuras da aplicação. A conexão ainda não está definida. |
| `templates/` | Páginas Thymeleaf a implementar. |
| `static/` | CSS, JavaScript e imagens estáticos. |
| `src/test/` | Código de testes. O teste inicial pode carregar o contexto Spring. |
| `mvnw.cmd` | Maven Wrapper para Windows. |
| `mvnw` | Maven Wrapper para ambientes Unix. |
| `.mvn/` | Configuração necessária ao Wrapper; não omitir na cópia. |
| `target/` | Saída gerada na compilação; não editar nem versionar. |

Manter o `.gitignore` gerado. Não copiar os scripts atuais automaticamente para `src/main/resources`: criação e migração do banco precisarão de um procedimento próprio, e o script 01 é destrutivo.

## 5. Importar e ajustar no Eclipse

### 5.1. Importação Maven

1. Abrir **File → Import**.
2. Selecionar **Maven → Existing Maven Projects** e clicar em **Next**.
3. Em **Root Directory**, escolher a pasta `programacao` criada acima.
4. Conferir se o assistente encontrou o `pom.xml` correto e marcá-lo.
5. Clicar em **Finish**.
6. Aguardar o download das dependências e a conclusão das tarefas na aba **Progress**.

O projeto pode aparecer como `pince` no explorador, mesmo estando na pasta `programacao`. Não usar **New Java Project** para recriar o projeto já gerado. Se não existir a categoria Maven na importação, verificar se a instalação do Eclipse inclui a integração Maven (m2e).

### 5.2. Conferir Java e dependências

1. Clicar com o botão direito no projeto → **Maven → Update Project**.
2. Selecionar o projeto e concluir. Usar a opção de forçar atualização somente se houver problema de resolução.
3. Abrir **Properties → Java Build Path → Libraries** e conferir `JRE System Library [JavaSE-21]`.
4. Se necessário, editar essa biblioteca e selecionar o ambiente `JavaSE-21` associado ao JDK 21.
5. Em **Properties → Java Compiler**, conferir nível **21**.
6. No `pom.xml`, localizar a propriedade:

```xml
<java.version>21</java.version>
```

Não duplicar a propriedade se ela já existir. A configuração Maven deve permanecer coerente com a IDE; mudanças manuais só na IDE podem ser substituídas ao atualizar o projeto.

Se houver configurações Maven em **Run → Run Configurations → Maven Build**, conferir também a aba **JRE** antes de utilizá-las. Ela deve apontar para o JDK 21. O Maven executado pelo terminal será verificado separadamente abaixo.

## 6. Verificar a criação do projeto

### 6.1. Conferir o diretório

Abrir um PowerShell na raiz do repositório e executar:

```powershell
Set-Location .\programacao
Test-Path .\pom.xml
Test-Path .\mvnw.cmd
Test-Path .\.mvn\wrapper\maven-wrapper.properties
```

Cada verificação deve retornar `True`. Se o terminal já estiver em `programacao`, não repetir `Set-Location .\programacao`.

### 6.2. Conferir o Java usado pelo Maven

```powershell
.\mvnw.cmd -v
```

O comando deve informar a versão do Maven e **Java version: 21...**, com o diretório do Java esperado. A primeira execução pode baixar o Maven e requer internet. O Wrapper permite usar a distribuição configurada no projeto sem depender de uma instalação global. [Maven Wrapper](https://maven.apache.org/tools/wrapper/).

Se `java -version` indica 21, mas o Wrapper mostra outra versão, conferir `JAVA_HOME`: não basta ajustar somente o `Path`.

### 6.3. Compilar sem iniciar a aplicação

```powershell
.\mvnw.cmd -DskipTests compile
```

Resultado esperado:

```text
BUILD SUCCESS
```

O Maven baixa as dependências e compila o código principal. A fase `compile` já não executa os testes; `-DskipTests` explicita a intenção desta verificação inicial. Não é uma orientação para ignorar testes depois que a aplicação estiver configurada.

**Compilar não é executar o sistema.** Esse resultado não valida conexão com PostgreSQL, tabelas, login, páginas ou operações de estoque. Não usar `test` ou `verify` como primeiro critério desta etapa: o teste de contexto gerado pode tentar inicializar a persistência e falhar enquanto o datasource não estiver configurado.

### 6.4. Por que ainda não abrir o sistema no navegador?

As dependências JPA e PostgreSQL preparam a persistência, mas não fornecem endereço do banco, usuário e senha. Tentar executar `PinceApplication` agora pode produzir erro de configuração de datasource.

Além disso, o Initializr não cria a página inicial do PINCE. Depois da conexão e da inicialização, ainda será necessário implementar uma rota e um template para ter a tela do sistema. Um servidor iniciado sem rota para `/` pode responder 404; isso é diferente de falhar ao conectar ao banco.

Na próxima etapa, a execução poderá ser feita por **Run As → Java Application** na classe principal, ou **Spring Boot App**, caso Spring Tools esteja instalado. O acesso local normalmente será por `http://localhost:8080`, depois que houver servidor iniciado e página implementada. Esses passos de execução não são critérios de conclusão deste roteiro.

## 7. Problemas frequentes

| Sintoma | O que verificar | Ação recomendada |
|---|---|---|
| `java` ou `javac` não reconhecido | JDK e `Path` | Conferir instalação, `%JAVA_HOME%\bin` e abrir novo terminal. |
| Java do terminal não é 21 | Caminho resolvido por `Get-Command java` | Ajustar a precedência das instalações no `Path`; não apagar entradas não relacionadas. |
| `JAVA_HOME is not defined correctly` | Valor de `JAVA_HOME` | Apontar para a raiz real do JDK, sem `bin`, aspas armazenadas ou caminho ilustrativo. |
| `release version 21 not supported` ou `invalid target release: 21` | Saída de `.\mvnw.cmd -v` | O Maven provavelmente usa JDK antigo; corrigir `JAVA_HOME` ou a JRE da execução Maven no Eclipse. |
| `JavaSE-21` ausente no Eclipse | Versão da IDE e cadastro do JDK | Usar Eclipse com suporte a 21 e registrar o JDK em Installed JREs. |
| Wrapper não encontrado | Diretório atual e ZIP extraído | Executar na pasta que contém `mvnw.cmd` e copiar também `.mvn`. |
| Nenhum `pom.xml` encontrado na importação | Root Directory | Escolher a pasta efetiva do projeto, verificando se houve extração em uma pasta adicional. |
| Dependências em vermelho | Aba Problems, conexão e tarefas Maven | Aguardar downloads, usar Maven → Update Project e verificar proxy/rede se necessário. Não desabilitar validação TLS. |
| Maven está em modo offline | Preferências/configuração Maven | Desativar o modo offline para o primeiro download de dependências. |
| `Failed to configure a DataSource` | Configuração da conexão | A conexão ainda pertence à próxima etapa. Não remover JPA nem adicionar H2 para mascarar esse erro. |
| `Connection refused` ao executar futuramente | Serviço PostgreSQL, host e porta | Conferir se a instância pretendida está em execução e acessível. |
| Falha de autenticação no PostgreSQL | Usuário, senha e banco selecionado | Corrigir a configuração local da conexão; não colocar credenciais no Git. |
| Teste `contextLoads` falha antes de configurar o banco | Contexto e datasource | Separar compilação inicial de testes de integração; preparar o ambiente de testes na etapa seguinte. |
| Navegador mostra 404 após servidor iniciar | Rota e template | Implementar a página inicial posteriormente; Initializr não gera telas do domínio. |

## 8. Checklist de conclusão

- [ ] O JDK 21 está instalado.
- [ ] `java -version` e `javac -version` indicam 21 no ambiente usado.
- [ ] `JAVA_HOME` aponta para a instalação correta.
- [ ] O Eclipse reconhece o JDK e o ambiente `JavaSE-21`.
- [ ] O ZIP foi gerado com Maven, JAR, Java 21 e versão estável do Spring Boot.
- [ ] Spring Web, Thymeleaf, JPA, PostgreSQL Driver, Validation e DevTools foram selecionados.
- [ ] Existe `programacao/pom.xml` e o Maven Wrapper está completo.
- [ ] O projeto foi importado como Maven, sem erros de dependências pendentes.
- [ ] O pacote raiz é `br.edu.unoesc.pince` e existe `PinceApplication`.
- [ ] `.\mvnw.cmd -v` informa Java 21.
- [ ] `.\mvnw.cmd -DskipTests compile` termina com `BUILD SUCCESS`.
- [ ] A equipe entende que banco conectado, páginas e autenticação ainda não foram implementados.

O resultado desta etapa é **um projeto inicial importado e compilando**, pronto para começar a implementação.

## 9. Próxima etapa e validação futura do banco

Depois da preparação, a sequência sugerida é:

1. Consolidar e testar os ajustes SQL em uma base separada, preservando dados existentes quando houver.
2. Atualizar o dicionário/modelos e resolver a referência ao script de migração ausente.
3. Configurar a conexão PostgreSQL com credenciais externas ao código e definir como o esquema será administrado. Não delegar alterações de um banco existente ao Hibernate sem um plano de migração.
4. Mapear entidades, incluindo tipos decimais, datas e a chave composta de produto/fornecedor.
5. Implementar o primeiro fluxo web com controller, template e persistência.
6. Preparar testes, autenticação e operações transacionais conforme os requisitos.

Esses itens indicam continuidade, sem implementar conexão, entidades, telas ou autenticação neste documento.

Quando os ajustes do banco forem aplicados, os cenários mínimos de verificação serão:

| Cenário | Resultado esperado |
|---|---|
| Quantidade `1.500` em item ou movimento | Aceita, mantendo a fração em todas as camadas. |
| Movimento ou item com quantidade zero/negativa | Recusado. |
| Saldo negativo | Recusado; saldo zero continua permitido. |
| Preço negativo | Recusado; preço zero segue permitido pelo SQL atual. |
| Mesmo nome de cidade em estados diferentes | Aceito. |
| Mesmo nome de bairro em cidades diferentes | Aceito. |
| Duplicação do nome no mesmo estado/cidade | Recusada conforme a normalização adotada. |
| CNPJ normalizado duplicado | Recusado. |
| UF ou posição física duplicada após novas restrições | Recusada. |
| FK apontando para registro inexistente | Recusada. |
| Vencimento anterior à fabricação, ambos informados | Recusado. |
| Datas ausentes, se adotada a proposta de nulabilidade | Aceitas e apresentadas sem inventar datas. |
| Instante gravado e apresentado em São Paulo | Representa o mesmo evento após conversão de fuso. |

Esses testes são futuros; não foram executados na elaboração deste roteiro. Consistência de saldos e retiradas concorrentes exigirá testes adicionais quando as operações transacionais existirem.

## 10. Referências oficiais

- [Spring Initializr](https://start.spring.io/): geração do projeto.
- [Spring Boot: requisitos de sistema](https://docs.spring.io/spring-boot/system-requirements.html): compatibilidade de versões.
- [Spring: conteúdo web com MVC e Thymeleaf](https://spring.io/guides/gs/serving-web-content/): fluxo de páginas no servidor.
- [Eclipse: pacotes para download](https://www.eclipse.org/downloads/packages/): instalação da IDE.
- [Eclipse: cadastro de Java](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/tasks/task-add_new_jre.htm): configuração do JDK.
- [Adoptium: instalação no Windows](https://adoptium.net/installation/windows): distribuição do JDK.
- [Apache Maven Wrapper](https://maven.apache.org/tools/wrapper/): execução do Maven do projeto.
- [PostgreSQL: tipos numéricos](https://www.postgresql.org/docs/current/datatype-numeric.html): precisão e escala.
- [PostgreSQL: datas e horários](https://www.postgresql.org/docs/current/datatype-datetime.html): diferenças entre tipos temporais.
- [PostgreSQL: constraints](https://www.postgresql.org/docs/current/ddl-constraints.html): integridade dos dados.
- [Receita Federal: CNPJ alfanumérico](https://www.gov.br/receitafederal/pt-br/acesso-a-informacao/acoes-e-programas/programas-e-atividades/cnpj-alfanumerico): formato do identificador.
