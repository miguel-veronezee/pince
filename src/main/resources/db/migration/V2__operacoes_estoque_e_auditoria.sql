-- Evolucao preservando registros e saldos existentes. Flyway executa em transacao.
ALTER TABLE produto ALTER COLUMN estoque_atual TYPE numeric(14,3), ALTER COLUMN estoque_minimo TYPE numeric(14,3);
ALTER TABLE lote ALTER COLUMN quantidade TYPE numeric(14,3);
ALTER TABLE movimentacao ALTER COLUMN quantidade TYPE numeric(14,3);
ALTER TABLE itempedido ALTER COLUMN quantidade TYPE numeric(14,3);
ALTER TABLE fornecedor RENAME COLUMN descrição TO descricao;
ALTER TABLE lote ALTER COLUMN data_fabricacao DROP NOT NULL, ALTER COLUMN data_de_vencimento DROP NOT NULL;
ALTER TABLE lote ADD COLUMN custo_medio numeric(14,6);
-- Custo inicial e estimado apenas quando existem entradas historicas documentadas.
UPDATE lote l SET custo_medio=(SELECT round(sum(m.quantidade*m.valor_unitario_movimentado)/sum(m.quantidade),6)
 FROM movimentacao m WHERE m.id_lote=l.id AND m.tipo='E');
UPDATE lote SET custo_medio=0 WHERE quantidade=0 AND custo_medio IS NULL;
ALTER TABLE lote ADD CONSTRAINT lote_custo_check CHECK(custo_medio>=0);
ALTER TABLE itempedido ADD COLUMN quantidade_recebida numeric(14,3) NOT NULL DEFAULT 0;
ALTER TABLE itempedido ADD CONSTRAINT item_recebido_check CHECK(quantidade_recebida>=0 AND quantidade_recebida<=quantidade);
-- Pedidos historicos mantem status; recebimento automatico exige reconciliacao explicita.
ALTER TABLE pedido ADD COLUMN legado boolean NOT NULL DEFAULT true;
ALTER TABLE pedido ALTER COLUMN legado SET DEFAULT false;
ALTER TABLE movimentacao ADD COLUMN chave_operacao uuid UNIQUE;
ALTER TABLE movimentacao ADD COLUMN id_item_pedido integer REFERENCES itempedido(id);
CREATE TABLE auditoria_pedido (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 id_pedido integer NOT NULL REFERENCES pedido(id), id_usuario integer NOT NULL REFERENCES usuario(id),
 instante timestamptz NOT NULL DEFAULT current_timestamp, estado_anterior varchar(20), estado_novo varchar(20) NOT NULL
);
CREATE INDEX auditoria_pedido_busca ON auditoria_pedido(id_pedido,instante);
CREATE TABLE saldo_inicial_migracao AS SELECT l.id AS id_lote,l.quantidade,l.custo_medio,current_timestamp AS instante FROM lote l;
ALTER TABLE saldo_inicial_migracao ADD PRIMARY KEY(id_lote);
ALTER TABLE cidade DROP CONSTRAINT IF EXISTS cidade_nome_key;
ALTER TABLE cidade ADD CONSTRAINT cidade_estado_nome_key UNIQUE(id_estado,nome);
ALTER TABLE bairro DROP CONSTRAINT IF EXISTS bairro_nome_key;
ALTER TABLE bairro ADD CONSTRAINT bairro_cidade_nome_key UNIQUE(id_cidade,nome);
ALTER TABLE estado ADD CONSTRAINT estado_sigla_key UNIQUE(sigla);
ALTER TABLE fornecedor ADD CONSTRAINT fornecedor_cnpj_key UNIQUE(cnpj);
ALTER TABLE localizacao ADD CONSTRAINT localizacao_posicao_key UNIQUE(galpao,corredor,prateleira,posicao);

CREATE FUNCTION proteger_historico() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN RAISE EXCEPTION 'Historico nao pode ser alterado ou excluido'; END $$;
CREATE TRIGGER movimento_imutavel BEFORE UPDATE OR DELETE ON movimentacao FOR EACH ROW EXECUTE FUNCTION proteger_historico();
CREATE TRIGGER auditoria_imutavel BEFORE UPDATE OR DELETE ON auditoria_pedido FOR EACH ROW EXECUTE FUNCTION proteger_historico();

CREATE FUNCTION auditar_pedido() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE autor integer;
BEGIN
 IF TG_OP='UPDATE' AND OLD.status=NEW.status THEN RETURN NEW; END IF;
 autor:=nullif(current_setting('pince.usuario_id',true),'')::integer;
 IF autor IS NULL OR NOT EXISTS(SELECT 1 FROM usuario WHERE id=autor AND ativo) THEN
  RAISE EXCEPTION 'Responsavel ativo obrigatorio para alterar pedido';
 END IF;
 IF TG_OP='UPDATE' AND NOT ((OLD.status='ABERTO' AND NEW.status IN ('PENDENTE','CANCELADO'))
  OR (OLD.status='PENDENTE' AND NEW.status IN ('PARCIAL','RECEBIDO','CANCELADO'))
  OR (OLD.status='PARCIAL' AND NEW.status='RECEBIDO')) THEN RAISE EXCEPTION 'Transicao de pedido invalida'; END IF;
 INSERT INTO auditoria_pedido(id_pedido,id_usuario,estado_anterior,estado_novo)
 VALUES(NEW.id,autor,CASE WHEN TG_OP='UPDATE' THEN OLD.status ELSE NULL END,NEW.status);
 RETURN NEW;
END $$;
CREATE TRIGGER pedido_auditoria AFTER INSERT OR UPDATE OF status ON pedido FOR EACH ROW EXECUTE FUNCTION auditar_pedido();

CREATE PROCEDURE registrar_entrada(p_lote integer,p_usuario integer,p_setor integer,p_quantidade numeric,p_valor numeric,p_chave uuid,p_item integer DEFAULT NULL)
LANGUAGE plpgsql AS $$
DECLARE produto_id integer; saldo numeric; custo numeric; anterior movimentacao%ROWTYPE; item itempedido%ROWTYPE; compra pedido%ROWTYPE;
BEGIN
 IF p_chave IS NULL OR p_quantidade IS NULL OR p_quantidade<=0 OR p_quantidade<>round(p_quantidade,3)
 OR p_valor IS NULL OR p_valor<0 OR p_valor<>round(p_valor,2) THEN RAISE EXCEPTION 'Quantidade, valor ou chave invalidos'; END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended(p_chave::text,0));
 SELECT * INTO anterior FROM movimentacao WHERE chave_operacao=p_chave;
 IF FOUND THEN
  IF anterior.tipo<>'E' OR anterior.id_lote IS DISTINCT FROM p_lote OR anterior.id_usuario IS DISTINCT FROM p_usuario
   OR anterior.id_setor IS DISTINCT FROM p_setor OR anterior.quantidade IS DISTINCT FROM p_quantidade
   OR anterior.valor_unitario_movimentado IS DISTINCT FROM p_valor OR anterior.id_item_pedido IS DISTINCT FROM p_item
  THEN RAISE EXCEPTION 'Chave reutilizada com dados diferentes'; END IF;
  RETURN;
 END IF;
 IF NOT EXISTS(SELECT 1 FROM usuario WHERE id=p_usuario AND ativo) THEN RAISE EXCEPTION 'Usuario inativo'; END IF;
 IF NOT EXISTS(SELECT 1 FROM setor WHERE id=p_setor) THEN RAISE EXCEPTION 'Setor inexistente'; END IF;
 IF p_item IS NOT NULL THEN
  SELECT * INTO item FROM itempedido WHERE id=p_item;
  IF NOT FOUND THEN RAISE EXCEPTION 'Item inexistente'; END IF;
  SELECT * INTO compra FROM pedido WHERE id=item.id_pedido FOR UPDATE;
  SELECT * INTO item FROM itempedido WHERE id=p_item FOR UPDATE;
  IF compra.legado OR compra.status NOT IN ('PENDENTE','PARCIAL') OR item.quantidade_recebida+p_quantidade>item.quantidade
   OR p_valor<>item.preco_unitario THEN RAISE EXCEPTION 'Recebimento incompativel com pedido'; END IF;
 END IF;
 SELECT id_produto INTO produto_id FROM lote WHERE id=p_lote;
 IF produto_id IS NULL THEN RAISE EXCEPTION 'Lote inexistente'; END IF;
 PERFORM 1 FROM produto WHERE id=produto_id FOR UPDATE;
 SELECT quantidade,custo_medio INTO saldo,custo FROM lote WHERE id=p_lote FOR UPDATE;
 IF p_item IS NOT NULL AND item.id_produto<>produto_id THEN RAISE EXCEPTION 'Produto do lote difere do item'; END IF;
 IF saldo>0 AND custo IS NULL THEN RAISE EXCEPTION 'Informe o custo inicial do lote antes de movimentar'; END IF;
 IF (SELECT estoque_atual FROM produto WHERE id=produto_id)<>(SELECT coalesce(sum(quantidade),0) FROM lote WHERE id_produto=produto_id)
 THEN RAISE EXCEPTION 'Saldo de produto e lotes divergente'; END IF;
 UPDATE lote SET quantidade=saldo+p_quantidade,custo_medio=round((saldo*coalesce(custo,0)+p_quantidade*p_valor)/(saldo+p_quantidade),6) WHERE id=p_lote;
 UPDATE produto SET estoque_atual=estoque_atual+p_quantidade WHERE id=produto_id;
 INSERT INTO movimentacao(data_movimentacao,quantidade,tipo,id_lote,id_usuario,id_setor,valor_unitario_movimentado,chave_operacao,id_item_pedido)
 VALUES(localtimestamp,p_quantidade,'E',p_lote,p_usuario,p_setor,p_valor,p_chave,p_item);
 IF p_item IS NOT NULL THEN UPDATE itempedido SET quantidade_recebida=quantidade_recebida+p_quantidade WHERE id=p_item; END IF;
END $$;

CREATE PROCEDURE registrar_saida(p_lote integer,p_usuario integer,p_setor integer,p_quantidade numeric,p_chave uuid)
LANGUAGE plpgsql AS $$
DECLARE produto_id integer; saldo numeric; custo numeric; validade date; anterior movimentacao%ROWTYPE;
BEGIN
 IF p_chave IS NULL OR p_quantidade IS NULL OR p_quantidade<=0 OR p_quantidade<>round(p_quantidade,3) THEN RAISE EXCEPTION 'Quantidade ou chave invalidas'; END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended(p_chave::text,0));
 SELECT * INTO anterior FROM movimentacao WHERE chave_operacao=p_chave;
 IF FOUND THEN
  IF anterior.tipo<>'S' OR anterior.id_lote IS DISTINCT FROM p_lote OR anterior.id_usuario IS DISTINCT FROM p_usuario
   OR anterior.id_setor IS DISTINCT FROM p_setor OR anterior.quantidade IS DISTINCT FROM p_quantidade
  THEN RAISE EXCEPTION 'Chave reutilizada com dados diferentes'; END IF;
  RETURN;
 END IF;
 IF NOT EXISTS(SELECT 1 FROM usuario WHERE id=p_usuario AND ativo) THEN RAISE EXCEPTION 'Usuario inativo'; END IF;
 IF NOT EXISTS(SELECT 1 FROM setor WHERE id=p_setor) THEN RAISE EXCEPTION 'Setor inexistente'; END IF;
 SELECT id_produto INTO produto_id FROM lote WHERE id=p_lote;
 IF produto_id IS NULL THEN RAISE EXCEPTION 'Lote inexistente'; END IF;
 PERFORM 1 FROM produto WHERE id=produto_id FOR UPDATE;
 SELECT quantidade,custo_medio,data_de_vencimento INTO saldo,custo,validade FROM lote WHERE id=p_lote FOR UPDATE;
 IF custo IS NULL THEN RAISE EXCEPTION 'Informe o custo inicial do lote antes de movimentar'; END IF;
 IF saldo<p_quantidade THEN RAISE EXCEPTION 'Saldo insuficiente'; END IF;
 IF validade<current_date THEN RAISE EXCEPTION 'Lote vencido'; END IF;
 IF (SELECT estoque_atual FROM produto WHERE id=produto_id)<>(SELECT coalesce(sum(quantidade),0) FROM lote WHERE id_produto=produto_id)
 THEN RAISE EXCEPTION 'Saldo de produto e lotes divergente'; END IF;
 UPDATE lote SET quantidade=quantidade-p_quantidade WHERE id=p_lote;
 UPDATE produto SET estoque_atual=estoque_atual-p_quantidade WHERE id=produto_id;
 INSERT INTO movimentacao(data_movimentacao,quantidade,tipo,id_lote,id_usuario,id_setor,valor_unitario_movimentado,chave_operacao)
 VALUES(localtimestamp,p_quantidade,'S',p_lote,p_usuario,p_setor,round(custo,2),p_chave);
END $$;

CREATE VIEW vw_estoque_minimo AS SELECT p.id,p.nome,p.estoque_atual,p.estoque_minimo FROM produto p WHERE estoque_atual<estoque_minimo;
CREATE VIEW vw_saidas AS SELECT * FROM movimentacao WHERE tipo='S';
CREATE VIEW vw_produtos_fornecedores AS SELECT p.id,p.nome,pf.id_fornecedor,pf.preco_unitario_aquisicao FROM produto p JOIN produto_fornecedor pf ON pf.id_produto=p.id;
CREATE VIEW vw_consumo_categoria AS SELECT p.id_categoria,p.id_unidade_medida,sum(m.quantidade) AS quantidade,sum(m.quantidade*m.valor_unitario_movimentado) AS valor FROM movimentacao m JOIN lote l ON l.id=m.id_lote JOIN produto p ON p.id=l.id_produto WHERE m.tipo='S' GROUP BY p.id_categoria,p.id_unidade_medida;