# Validação do PINCE — etapas 4 a 10

Data: **25/11/2026**, fuso America/Sao_Paulo.
Branch: `melhoria/etapas-4-a-10`, a partir da revisão `5f7e76c`.
Ambiente local: Java 21 e PostgreSQL 18.3. Docker: Java 21 e PostgreSQL 18.

## Resultado automatizado

`./mvnw.cmd test`: **44 testes, zero falhas, zero erros, zero ignorados**.
Datasource: `pince_app`; Flyway: conexão separada do proprietário.
Base exclusiva dos testes: `pince_validacao_20261102`.

A suíte inclui regras de domínio, autenticação, CSRF, permissões, idempotência,
compras com recebimento parcial, concorrência, configurações por usuário,
troca de senha, equivalência de consultas/CSVs e bloqueio da combinação
`producao,demonstracao`. Não foram alteradas migrações V1–V4 já aplicadas.

Empacotamento Maven e build Docker concluíram com sucesso. A imagem executou
como `uid=999(pince)`, sem root. Logs locais, não versionados:
`output/etapas6-10-tests-final.log`, `output/etapas6-10-package.log` e
`output/docker-build.log`.

## Homologação na imagem de produção

O Docker recebeu uma cópia restaurada, em rede isolada, e a aplicação foi exposta
somente em `127.0.0.1:18085`. A base principal não recebeu massa de homologação.

| Cenário | Resultado observado |
|---|---|
| Login administrador restaurado | HTTP 200, acesso autenticado |
| Entrada de 2 e saída de 1 no lote 1 | Saldo 50 → 51; histórico 16 → 18 movimentos |
| Quatro relatórios e quatro CSVs | HTTP 200; conteúdo CSV confirmado |
| Cookies de sessão | Secure, HttpOnly e SameSite=Lax |
| POST sem CSRF | HTTP 403 |
| Funcionário | Consultas/configurações 200; usuários/pedidos/relatórios 403 |
| Gestor | Consultas/configurações/pedidos/relatórios 200; usuários 403 |
| POST administrativo com CSRF por funcionário/gestor | HTTP 403 |
| Reinício do contêiner | Saldo 51 e 18 movimentos preservados; nova autenticação exigida |
| Instalação principal após reinício | Login adm confirmado em localhost:8080 usando runtime restrito |

As duas contas de homologação foram criadas apenas na cópia Docker.
A senha de `adm` na base principal foi mantida conforme solicitação do usuário;
nenhuma senha ou dump foi incluído nos commits.

## Estado das etapas

| Etapa | Estado |
|---|---|
| 1–3 | Implementação anterior preservada |
| 4 | Interface, preferências e rolagem móvel verificadas; [evidência](validacao-etapas-4-5.md) |
| 5 | Views, SELECTs e V5 aplicados; equivalência verificada |
| 6 | Papéis, grants e conexões separadas implementados e testados |
| 7 | Backup manual, tarefa diária e restauração local verificados; segunda cópia adiada pelo usuário |
| 8 | 44 testes aprovados e homologação de três perfis na imagem |
| 9 | Código e contêiner prontos; conexão à hospedagem e deploy público adiados pelo usuário |
| 10 | Mudanças organizadas em commits na branch de entrega, excluindo guias pessoais e artefatos privados |

## Limitações restantes

Não há URL pública, teste de TLS público ou validação dos limites da hospedagem.
O navegador local permite validar o cookie Secure em localhost; isso não substitui
a conferência HTTPS após o deploy. Não houve teste de carga ou auditoria completa
de acessibilidade. A tarefa de backup depende de máquina ligada e usuário conectado;
segunda cópia e responsável substituto da equipe permanecem pendentes.

Artigo, dicionário, JavaDoc completo, diagramas acadêmicos, planejamento e avaliações
individuais continuam sujeitos à conferência própria do trabalho. Esta entrega não
declara atendimento integral ao enunciado nem conformidade ABNT.
