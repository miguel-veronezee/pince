> Planejamento preservado da origem. Para execução atual, use [o guia da aplicação](../guias/execucao.md); para comportamento implementado, [os diagramas](../diagramas/modelos-software.md). O Maven fica na raiz, sem pasta programacao/.

# PINCE: complementação de requisitos

**Versão 0.2: 15/10/2026.** O [catálogo](requisitos.md) reúne os RF/RNF. Esta especificação acrescenta critérios verificáveis sem renumerar a base existente. Os critérios de aceite abaixo são preservados do planejamento. A situação atual deve ser consultada na [conferência da entrega](../entrega/conferencia-requisitos.md).

## Requisitos funcionais adicionados

| ID | Aceite inicial | Caso de uso | Prioridade |
|---|---|---|---|
| RF31 | Conta ativa e credencial correta permitem acesso; credencial inválida ou conta inativa não permitem; sair invalida a sessão | UC01, UC13 | Alta |
| RF32 | Senha atual correta permite trocar a própria senha; após a troca somente a nova autentica | UC14 | Média |
| RF33 | Administrador altera perfil e desativa conta; conta desativada não opera e seu histórico permanece | UC05 | Alta |
| RF34 | Recusar quantidade zero/negativa, valor negativo e retirada maior que saldo disponível | UC08, UC09 | Alta |
| RF35 | Entrada soma e saída subtrai uma vez nos saldos de produto e lote; falha não deixa registro parcial | UC08, UC09 | Alta |
| RF36 | Filtros limitam resultados; intervalo inválido pede correção; resultado vazio é informado | UC11, UC12 | Média |
| RF37 | CSV contém dados autorizados e filtrados do relatório, com cabeçalho e valores legíveis | UC15 | Média |
| RF38 | Mudança de status gera registro com autor, instante e antes/depois; gestor consulta o histórico | UC10, UC16 | Média |
| RF39 | Transição incompatível com o ciclo de vida validado é recusada sem mudar o pedido | UC10 | Média |

RF37 é a proposta de recurso adicional para Programação II; confirmar aceitação acadêmica. RF38 foi implementado com auditoria em V2. Os campos obrigatórios de movimentação seguem o banco: lote, usuário, setor, quantidade, tipo, valor e data/hora. Entradas exigem setor; saídas usam o custo médio do lote; lotes legados sem custo precisam de definição auditada pelo administrador.

## Requisitos não funcionais adicionados

| ID | Evidência esperada |
|---|---|
| RNF18 | Base e registros da aplicação não contêm senha em texto simples; função específica para senhas, salt e parâmetros documentados; biblioteca Java verifica o hash. |
| RNF19 | Tentativa direta de operar sem permissão, após logout ou desativação é recusada. |
| RNF20 | Revisão confirma consultas parametrizadas e credenciais externas; entradas não são concatenadas em SQL. |
| RNF21 | Histórico crítico preserva autor e instante; perfil comum não edita nem exclui auditoria. |
| RNF22 | Restaurar backup em base separada, conferir registros e relacionamentos e registrar duração; acordar metas de recuperação. |
| RNF23 | Revisão identifica interface, negócio e persistência separados, sem impor framework. |
| RNF24 | Outro integrante configura e executa pelo README, escolhendo corretamente criação ou migração. |
| RNF25 | Retiradas concorrentes e falha intermediária preservam saldo e histórico consistentes. |
| RNF26 | Cálculos decimais mantêm o resultado esperado com BigDecimal em Java e NUMERIC em PostgreSQL. |

RNF anteriores que descrevem comportamentos funcionais, como RNF01, RNF03 e RNF11, permanecem por rastreabilidade, refinados em RF31, RF18 e RF36. Não são entregas duplicadas.

RNF05 precisa de meta de resposta e volume de dados acordados. RNF22 precisa de frequência, retenção e metas de recuperação. São pendências explícitas, não critérios aprovados. A implementação utiliza Spring Boot, Thymeleaf e BCrypt com custo 12.

## Requisitos técnicos e de entrega

Estes itens atendem às disciplinas, mas não são ações de usuário nem, necessariamente, atributos de qualidade do produto.

| ID | Exigência | Evidência / ligação com produto |
|---|---|---|
| RT01 | Java com persistência PostgreSQL | Fluxos persistem e podem ser consultados após reiniciar |
| RT02 | Encapsulamento, herança e polimorfismo | Domínio encapsulado e subclasses de Relatorio usadas por tipo comum; UC11 |
| RT03 | JavaDoc e convenções Java | Contratos e regras documentados; classes, métodos e atributos com nomes coerentes |
| RT04 | Cinco tipos de modelos UML | Casos de uso, sequência, atividades, estados e classes coerentes com RF e implementação |
| RT05 | Planejamento ágil aplicado | Quadro real, planejamento de ciclos, revisão e retrospectiva com decisões registradas |
| RT06 | Git e GitHub | Commits, cartões e revisões vinculados às entregas das três disciplinas |
| RT07 | Modelo lógico e normalização | Dicionário corresponde ao SQL; dependências e saldos armazenados justificados |
| RT08 | Relatórios com junções e views | Evolução das quatro consultas existentes; RF25-RF28 |
| RT09 | Scripts, índices e constraints | Criação/atualização reproduzíveis, verificadas com dados válidos e inválidos |
| RT10 | Usuários, grupos e privilégios SQL | Acesso permitido/negado demonstrado; papéis SQL distintos de perfis da aplicação |
| RT11 | Pelo menos dois triggers | Propostas: proteger integridade de movimento e auditar status de pedido; RF34/RF38 |
| RT12 | Duas stored procedures de negócio | Entrada e saída atômicas, chamadas por Java; RF35 |
| RT13 | Política e configuração de backup/restore | Procedimento e restauração testada; RNF22 |
| RT14 | README organizado | Preparação, execução, scripts, modelos, limitações e participantes |
| RT15 | Apresentação individual nas três disciplinas | Explicação das contribuições e da integração |
| RT16 | Autoavaliação e avaliação dos colegas | Registros individuais para Programação II |

Recurso adicional de Programação II: RF37. Triggers e procedures devem ter responsabilidades diferentes: procedures atualizam saldos; triggers validam/auditam, sem repetir a atualização.

## Evolução

Priorizar acesso, consulta e UC09, apoiados pelos cadastros existentes. Depois entrada, compras, relatórios e exportação. Refinar modelos em cada ciclo e registrar mudanças com RF/RNF/RT afetados, motivo e novo aceite. Views, triggers, procedures e controle de acesso estão implementados. A conferência atual distingue evidências de recuperação local e pendências operacionais externas.
