# Revisão de estrutura, diagramas e segurança

Data: **30/11/2026**. Base: commit `8527132`. Alterações locais verificadas com `mvn clean verify`: **52 testes, zero falhas, zero erros, zero ignorados**. O JAR foi gerado em `target/pince-0.0.1-SNAPSHOT.jar`. Os testes de escrita usaram a base isolada `pince_validacao_20261102`; a base de trabalho foi consultada somente para conferir metadados das contas.

## Estrutura e telas

- 19 HTML agrupados por funcionalidade, com indentação consistente e fragmentos compartilhados.
- Controllers em `web`; serviço, repositório e resultados de consultas em `consulta`.
- Java formatado; regras de negócio e URLs existentes preservadas.
- Títulos específicos nas abas e busca de produto por nome/código de barras na página inicial.
- [Mapa do projeto](../guias/estrutura-projeto.md), [catálogo de telas](../sistema/telas.md) e verificador de links `scripts/verificar-documentacao.cjs`.

## Diagramas conferidos

| Artefato | Conferência e correções |
|---|---|
| Modelo relacional | Comparado às migrações e metadados da base de validação. Incluídas `preferencia_usuario`, sua relação opcional 1:1 com usuário, e `configuracao_sistema`, de chave fixa. V5 adiciona índices. |
| Casos de uso | Perfis conferidos com Acesso e serviços: administrador reúne permissões; operador mantém cadastros operacionais/estoque; gestor mantém compras/relatórios. Recebimento de compra chama a procedure de entrada com permissão de gestor; não concede acesso à entrada manual do operador. |
| Atividades | As atualizações de lote, produto e movimentação são sequenciais na mesma transação, não paralelas. Confirmação ocorre ao concluir o serviço transacional. |
| Sequência de saída | Separada validação de saldo (domínio) de custo e validade (serviço); procedure revalida sob bloqueio. |
| Sequência de compra | Conferidas ordem de bloqueios, recebimento parcial, vínculo item/produto/lote e atualização transacional. O desenho mostra o caminho de recebimento novo; reenvios equivalentes não duplicam estoque. |
| Sequência de relatório | Conferidos filtros, paginação de 20 linhas, polimorfismo e limite CSV de 10.000 registros. |
| Estados | Conferidos ABERTO, PENDENTE, PARCIAL, RECEBIDO e CANCELADO; pedidos legados só permitem consulta e PARCIAL → PARCIAL não cria auditoria de status adicional. |
| Classes | Corrigidos parâmetros de disponibilidade, edição e recebimento; PedidoCompra aceita zero itens no construtor, mas confirmar exige itens. O diagrama continua sendo um recorte dos contratos. |
| Documentação | Removidas referências à pasta inexistente `detalhados/`; SVG/PNG regenerados a partir das fontes PlantUML. |

O [dicionário atual](../banco-de-dados/dicionario-atual.md) registra colunas, tipos, nulabilidade, padrões, constraints e índices das 24 tabelas de negócio/suporte. `flyway_schema_history` é infraestrutura e foi excluída. Os modelos não pretendem desenhar cada ramificação de erro de todos os métodos.

## Dois logins e controle de acesso

`adm` e `funcionario` utilizam a mesma autenticação. A consulta local confirmou ambos ativos, respectivamente ADMINISTRADOR e OPERADOR, com hashes BCrypt de custo 12. Também existe **`miguelzinho` ativo como ADMINISTRADOR**, com BCrypt de custo 12. Essa terceira conta foi preservada e registrada no [guia de execução](../guias/execucao.md). Não foram exibidos hashes, testadas as senhas reais ou alteradas contas.

A revisão estática focada com Codex Security, incluindo uma revisão independente, não confirmou vulnerabilidade explorável nos controles examinados do commit base. Identificador do scan: `72058fdb-e163-4f85-94bf-0542d0bbf934`. Isso não certifica segurança integral da aplicação.

Controles conferidos: consultas parametrizadas na autenticação, BCrypt com salt individual/custo 12, CSRF nos POST, autorização em serviços, conta ativa, atualização de perfil por requisição, invalidação após mudança de hash, senha atual obrigatória para troca e bloqueio de produção combinada com demonstração. Senhas aceitas têm mínimo de 10 caracteres e limite de 72 bytes UTF-8. O formato do hash não prova a força nem o sigilo das senhas reais.

Testes novos verificam senha incorreta/conta inativa/CSRF ausente; renovação do identificador de sessão; rebaixamento de perfil com sessão aberta; troca de senha invalidando outra sessão; senha atual incorreta sem alteração do hash; POST administrativos e CSV recusados ao operador; renderização de todos os tipos de cadastro e detalhes de compra. Usam contas sintéticas e transações de teste. O teste de renovação simula um identificador de sessão válido recebido do cliente, como faria o contêiner HTTP.

Limites: não houve teste de invasão, auditoria completa de dependências ou teste das senhas reais. Não há limitação de tentativas de login implementada no código; avaliar proteção contra força bruta e validar HTTPS/proxy na implantação antes de expor o serviço. O perfil demonstração é local, autentica automaticamente administrador e deve usar banco separado.

## Rastreabilidade e pendências

| Requisitos | Evidência desta revisão |
|---|---|
| RF01–RF10, RF13 | Cadastros preservados; telas de todos os tipos renderizadas com perfil administrador; acesso operacional verificado. Não substitui homologação manual completa de cada CRUD. |
| RF11–RF24, RF29–RF30, RF34–RF35, RF38–RF39 | Suíte de estoque/compras preservada: saldos, idempotência, falhas, concorrência, transições e auditoria. |
| RF25–RF28, RF36–RF37 | Consultas, filtros, relatórios e CSV preservados; exportação exige perfil autorizado. |
| RF31–RF33, RNF01–RNF02, RNF18–RNF20 | Revisão de autenticação/perfis, metadados das contas e testes adicionais descritos acima. |
| RNF13–RNF14, RNF23–RNF24, RT03–RT04, RT14 | Organização, formatação, guias, diagramas e links revisados. JavaDoc de todos os contratos públicos ainda é parcial. |
| RT07 | Modelo relacional atualizado e dicionário técnico atual gerado, com descrições complementares. |

Continuam pendentes evidências que esta reestruturação não produz: modelo UNOESC/ABNT e referências acadêmicas, capturas acadêmicas das telas, JavaDoc completo, planejamento real da equipe, apresentações/avaliações individuais, metas de desempenho e homologação, segunda cópia externa de backup e implantação HTTPS. Consulte a [conferência completa](conferencia-requisitos.md). Não se declara atendimento integral do enunciado ou segurança de produção apenas porque a suíte passou.
