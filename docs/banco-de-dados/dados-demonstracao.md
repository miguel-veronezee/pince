# Dados de demonstração

O script [06_dados_demonstracao.sql](../../sql/06_dados_demonstracao.sql) é destinado à aplicação atual, após as migrações V1 a V3. Ele não deve ser executado sobre o esquema acadêmico antigo.

## Executar

```powershell
psql -X -h localhost -U postgres -d pince -v ON_ERROR_STOP=1 -f sql/06_dados_demonstracao.sql
```

A carga usa um bloco transacional e bloqueio para impedir duas execuções simultâneas. A repetição identifica os produtos pelos códigos PINCE-DEMO-1 a PINCE-DEMO-5 e não duplica a carga. Uma falha desfaz todas as gravações do bloco.

São acrescentados cinco conjuntos relacionados de produtos, categorias, unidades, fornecedores, contatos, endereços, lotes, setores e pedidos. Os produtos possuem entradas e saídas registradas pelas procedures, custos iniciais auditados e pedidos nos cinco estados possíveis. Um produto fica abaixo do estoque mínimo para demonstrar o relatório. Os usuários fictícios não têm senhas utilizáveis; a conta técnica carga.demo identifica as operações de carga.

Os dados anteriores não são apagados. A fotografia saldo_inicial_migracao e o histórico do Flyway não recebem registros artificiais.

## Execução validada em 12/11/2026

Antes da execução no banco pince, foi criado um backup local em formato custom na pasta ignorada .local-backups. A geração desse backup não equivale a um teste de restauração.

| Tabela | Registros após a carga |
|---|---:|
| estado | 6 |
| cidade | 7 |
| bairro | 9 |
| cep | 9 |
| categoria | 8 |
| unidade_medida | 8 |
| localizacao | 9 |
| setor | 8 |
| fornecedor | 8 |
| telefone_fornecedor | 9 |
| email_fornecedor | 9 |
| endereco_fornecedor | 8 |
| usuario | 11 |
| produto | 10 |
| produto_fornecedor | 10 |
| lote | 10 |
| pedido | 7 |
| itempedido | 8 |
| movimentacao | 16 |
| auditoria_pedido | 11 |
| auditoria_custo_inicial | 5 |
| saldo_inicial_migracao | 5 |

As 22 tabelas de dados têm pelo menos cinco registros. A tabela técnica flyway_schema_history mantém três versões reais de migração; não é uma tabela de dados de exemplo.

## Verificações

- A carga foi executada duas vezes na base de testes, com rollback ao final; as contagens permaneceram iguais na repetição.
- [Validação SQL](../../src/test/resources/sql/verificar-carga.sql) confere quantidades mínimas, saldo de produto versus lotes, saldo de lote versus movimentos e os cinco estados de pedidos.
- O teste cargaSqlMantemIntegridadeESemDuplicar executa o script duas vezes e verifica a integridade e as contagens de todas as tabelas.
- O script foi aplicado e validado também na base pince, preservando os registros existentes.
