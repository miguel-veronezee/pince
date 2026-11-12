# Conclusões do projeto

O projeto integrou aplicação Java, persistência PostgreSQL e modelos de software para apoiar operações de almoxarifado. Foram implementados cadastros, controle de acesso, movimentações transacionais, compras com recebimento parcial, auditoria e consultas com exportação CSV.

As regras de saldo e de pedidos foram separadas em classes de domínio. A abstração Relatorio e suas quatro especializações demonstram herança e polimorfismo. Procedures executam as atualizações de estoque; triggers preservam histórico e registram alterações de status.

Os resultados automatizados disponíveis nesta revisão registram 25 testes aprovados, incluindo idempotência, recebimentos, permissões e retiradas concorrentes. Esses resultados sustentam os cenários testados, sem comprovar desempenho sob carga, adequação a uma operação real ou conformidade integral com os critérios acadêmicos.

Para concluir a entrega, ainda são necessários privilégios SQL, política e teste de restauração, uso efetivo das views nos relatórios, JavaDoc mais completo, revisão de legibilidade, dicionário atualizado, capturas das telas e evidências de planejamento e versionamento. A redação final deve seguir o modelo UNOESC ainda não disponibilizado nesta revisão.

Estas conclusões descrevem o estado técnico observado. Aprendizados individuais, divisão de atividades e resultados de uso devem ser acrescentados pelos integrantes com base no que efetivamente realizaram.
