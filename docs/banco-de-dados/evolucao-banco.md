# Evolução do banco da aplicação

A fonte executável do esquema atual é `src/main/resources/db/migration`. Em sql/, os arquivos 01–05 preservam a versão acadêmica inicial; 06–08 oferecem dados fictícios, consultas atuais e políticas de acesso.

| Migração | Conteúdo |
|---|---|
| V1 | Estrutura inicial, chaves e validações |
| V2 | Quantidades decimais, custo médio, recebimento por item, UUID de operação, auditoria de pedidos, procedures e views |
| V3 | Auditoria imutável da definição do custo inicial |
| V4 | Preferências por usuário e configuração global do sistema |
| V5 | Índices das consultas de relatório e conferência dos índices legados |
| V6 | Cinco views de relatório com junções (`vw_relatorio_*`) para o papel de leitura |

As procedures bloqueiam a chave da operação e as linhas envolvidas. Reenvios idênticos não duplicam movimentos; reuso da chave com dados diferentes é recusado. Produto e lote são atualizados na mesma transação. Saídas usam custo médio arredondado a duas casas e recusam lote vencido ou saldo insuficiente.

Recebimentos vinculam movimento e item; CompraService atualiza o status na mesma transação. O trigger registra o responsável pela transição. Pedidos legados ficam somente para consulta; lotes históricos sem custo exigem definição pelo administrador. A tabela saldo_inicial_migracao preserva uma fotografia sem FK declarada.

## Bases existentes

Faça backup, restaure uma cópia e compare seu esquema com V1. O baseline versão 1 assume essa compatibilidade e não corrige esquemas arbitrários. Reconcilie dados incompatíveis antes da atualização. Não altere migrações já aplicadas; acrescente nova versão.

O antigo sql/06_migracao_integridade.sql não está na origem. Não use as antigas instruções que dependem dele, nem os scripts acadêmicos para atualizar a aplicação.

O [diagrama atual](diagrama.md) acompanha V1–V6. VPP/PDF/HTML importados são históricos; seus formatos não foram atualizados nesta revisão.
