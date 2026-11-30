# Documentação do PINCE

A apresentação da entrega fica no [README principal](../README.md). Os documentos de apoio estão organizados por finalidade.

Para localizar código e HTML, comece pelo [mapa do projeto](guias/estrutura-projeto.md) e pelo [catálogo de telas](sistema/telas.md). A revisão de 30/11/2026 está em [estrutura, diagramas e segurança](entrega/revisao-estrutura-seguranca.md); os metadados V1–V5 estão no [dicionário atual](banco-de-dados/dicionario-atual.md).

| Pasta | Conteúdo |
|---|---|
| [entrega](entrega/conferencia-requisitos.md) | Conferência item a item do enunciado e prioridades para conclusão |
| [projeto](projeto/modelo-negocio.md) | Modelo de negócio, [contexto/equipe](projeto/contexto-academico.md) e [conclusões](projeto/conclusoes.md) |
| [requisitos](requisitos/requisitos.md) | Catálogo RF/RNF, critérios de aceite e especificações anteriores |
| [guias](guias/execucao.md) | Instalação, Eclipse, execução e testes |
| [sistema](sistema/telas.md) | Inventário de telas e evidências visuais pendentes |
| [diagramas](diagramas/modelos-software.md) | Fontes UML, SVG e modelos da implementação |
| [banco-de-dados](banco-de-dados/diagrama.md) | Modelo relacional, [evolução](banco-de-dados/evolucao-banco.md) e [guia dos scripts acadêmicos](banco-de-dados/scripts-academicos.md) |
| [relatorios](relatorios/relatorios.md) | Especificação dos quatro relatórios |
| [planejamento](planejamento/planejamento-kanban.md) | Proposta Kanban e backlog; execução real ainda precisa de evidência |
| [historico](historico/README.md) | Materiais antigos preservados, sem representar o estado atual |

Scripts executáveis continuam em sql/ e em src/main/resources/db/migration/. Código Java, configuração e templates permanecem em src/. Os arquivos de build e o README da entrega ficam na raiz.

O banco local recebeu uma [carga de demonstração validada](banco-de-dados/dados-demonstracao.md), com pelo menos cinco registros em cada tabela de dados.
