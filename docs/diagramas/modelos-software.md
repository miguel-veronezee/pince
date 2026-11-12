# Modelos de software

Consulte os [diagramas da implementação](implementacao.md): arquitetura, sequência de saída, atividades, estados de compra, classes e relatórios.

![Casos de uso](casos-de-uso.svg)

[Fonte UML editável](casos-de-uso.puml). Administrador herda as operações de operador e gestor, além de gerenciar contas, apoio e custo inicial. Operador e gestor não herdam permissões entre si. Autenticação é precondição dos casos protegidos; exportar é opção da consulta de relatório.
