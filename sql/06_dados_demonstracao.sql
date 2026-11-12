-- Dados fictícios para o esquema da aplicação após Flyway V1, V2 e V3.
-- Executar com: psql -X -v ON_ERROR_STOP=1 -d pince -f sql/06_dados_demonstracao.sql
-- O bloco é atômico e pode ser repetido sem duplicar a carga.
-- Não altera registros existentes, histórico Flyway ou fotografia da migração.
DO $carga$
DECLARE
    i integer;
    uf text;
    estado_id integer;
    cidade_id integer;
    bairro_id integer;
    categoria_id integer;
    unidade_id integer;
    local_id integer;
    setor_id integer;
    fornecedor_id integer;
    produto_id integer;
    lote_id integer;
    pedido_id integer;
    item_id integer;
    autor integer;
    preco numeric;
    codigo text;
    cnpj_base text;
    soma integer;
    peso integer;
    digito integer;
    pos integer;
    j integer;
    nomes text[] := ARRAY['Papel A4 branco','Detergente neutro','Luva de proteção','Cabo de rede CAT6','Café torrado 500 g'];
    categorias text[] := ARRAY['Papelaria (demo)','Limpeza (demo)','Proteção individual (demo)','Informática (demo)','Copa (demo)'];
    fornecedores text[] := ARRAY['Papelaria Horizonte (fictício)','Limpeza Aurora (fictício)','Proteção Sul (fictício)','Conecta Tecnologia (fictício)','Copa Boa Mesa (fictício)'];
    unidades text[] := ARRAY['DRESMA','DLITRO','DPAR','DMETRO','DPACOTE'];
BEGIN
    PERFORM pg_advisory_xact_lock(709204);
    IF NOT EXISTS(SELECT 1 FROM information_schema.columns WHERE table_name='lote' AND column_name='custo_medio')
       OR to_regclass('public.auditoria_custo_inicial') IS NULL THEN
        RAISE EXCEPTION 'Aplique as migrações Flyway V1 a V3 antes da carga.';
    END IF;

    -- Conta técnica sem senha utilizável, usada somente como responsável pela carga.
    INSERT INTO usuario(nome,login,senha,ativo,nivel_acesso)
    VALUES('Carga de demonstração','carga.demo','!SEM_LOGIN',true,'OPERADOR')
    ON CONFLICT(login) DO NOTHING;
    SELECT id INTO autor FROM usuario WHERE login='carga.demo' AND ativo AND nome='Carga de demonstração';
    IF autor IS NULL THEN RAISE EXCEPTION 'Responsável da carga indisponível.'; END IF;
    PERFORM set_config('pince.usuario_id',autor::text,true);

    FOR i IN 1..5 LOOP
        codigo := 'PINCE-DEMO-' || i;
        -- O produto funciona como identificador da unidade completa de demonstração.
        IF EXISTS(SELECT 1 FROM produto WHERE codigo_barras=codigo) THEN CONTINUE; END IF;

        INSERT INTO usuario(nome,login,senha,ativo,nivel_acesso)
        VALUES('Pessoa fictícia '||i,'pessoa.demo.'||i,'!SEM_LOGIN',false,
               CASE WHEN i%2=0 THEN 'GESTOR' ELSE 'OPERADOR' END)
        ON CONFLICT(login) DO NOTHING;

        uf := (ARRAY['SC','PR','RS','SP','MG'])[i];
        INSERT INTO estado(nome,sigla)
        VALUES((ARRAY['Santa Catarina','Paraná','Rio Grande do Sul','São Paulo','Minas Gerais'])[i],uf)
        ON CONFLICT(sigla) DO NOTHING;
        SELECT id INTO estado_id FROM estado WHERE sigla=uf;
        INSERT INTO cidade(nome,id_estado) VALUES('Cidade de demonstração '||i,estado_id)
        ON CONFLICT(id_estado,nome) DO NOTHING;
        SELECT id INTO cidade_id FROM cidade WHERE nome='Cidade de demonstração '||i AND id_estado=estado_id;
        INSERT INTO bairro(nome,id_cidade) VALUES('Bairro de demonstração '||i,cidade_id)
        ON CONFLICT(id_cidade,nome) DO NOTHING;
        SELECT id INTO bairro_id FROM bairro WHERE nome='Bairro de demonstração '||i AND id_cidade=cidade_id;
        INSERT INTO cep(codigo_cep,logradouro,id_bairro)
        VALUES('9900000'||i,'Rua fictícia '||i,bairro_id);

        INSERT INTO categoria(nome,descricao) VALUES(categorias[i],'Categoria para demonstração')
        RETURNING id INTO categoria_id;
        INSERT INTO unidade_medida(sigla,nome) VALUES(unidades[i],(ARRAY['Resma','Litro','Par','Metro','Pacote'])[i])
        RETURNING id INTO unidade_id;
        INSERT INTO localizacao(galpao,corredor,prateleira,posicao)
        VALUES('Demonstração','A',i::text,'01') RETURNING id INTO local_id;
        INSERT INTO setor(nome,centro_custo)
        VALUES((ARRAY['Administrativo','Manutenção','Produção','Tecnologia','Recepção'])[i]||' (demo)','DEMO0'||i)
        RETURNING id INTO setor_id;

        -- CNPJ sintético com dígitos verificadores válidos; não representa empresa real.
        cnpj_base := '9900000'||i||'0001';
        FOR pos IN 12..13 LOOP
            soma := 0; peso := 2;
            FOR j IN REVERSE pos..1 LOOP
                soma := soma + substring(cnpj_base,j,1)::integer*peso;
                peso := CASE WHEN peso=9 THEN 2 ELSE peso+1 END;
            END LOOP;
            digito := CASE WHEN soma%11<2 THEN 0 ELSE 11-soma%11 END;
            cnpj_base := cnpj_base||digito;
        END LOOP;
        INSERT INTO fornecedor(nome,cnpj,descricao)
        VALUES(fornecedores[i],cnpj_base,'Fornecedor fictício para testes e apresentação') RETURNING id INTO fornecedor_id;
        INSERT INTO telefone_fornecedor(id_fornecedor,tipo,numero) VALUES(fornecedor_id,'Comercial','4900000000'||i);
        INSERT INTO email_fornecedor(id_fornecedor,email) VALUES(fornecedor_id,'contato'||i||'@exemplo.invalid');
        INSERT INTO endereco_fornecedor(id_fornecedor,codigo_cep,numero,complemento)
        VALUES(fornecedor_id,'9900000'||i,(100+i)::text,'Endereço fictício');

        preco := (ARRAY[29.90,8.50,14.00,3.20,18.90])[i];
        INSERT INTO produto(nome,descricao,codigo_barras,estoque_atual,estoque_minimo,id_categoria,id_unidade_medida,id_localizacao)
        VALUES(nomes[i],'Produto de demonstração',codigo,0,5,categoria_id,unidade_id,local_id) RETURNING id INTO produto_id;
        INSERT INTO produto_fornecedor VALUES(produto_id,fornecedor_id,preco,codigo);
        INSERT INTO lote(numero_lote,data_fabricacao,data_de_vencimento,quantidade,custo_medio,id_produto,id_localizacao)
        VALUES(codigo,current_date-30,current_date+730,0,NULL,produto_id,local_id) RETURNING id INTO lote_id;
        -- Definição real do custo inicial zero de um lote vazio, com respectiva auditoria.
        UPDATE lote SET custo_medio=0 WHERE id=lote_id;
        INSERT INTO auditoria_custo_inicial(id_lote,id_usuario,custo) VALUES(lote_id,autor,0);
        CALL registrar_entrada(lote_id,autor,setor_id,20,preco,md5(codigo||'-entrada')::uuid,NULL);
        CALL registrar_saida(lote_id,autor,setor_id,CASE WHEN i=1 THEN 19 ELSE 3 END,md5(codigo||'-saida')::uuid);

        INSERT INTO pedido(data_pedido,status,id_fornecedor,legado)
        VALUES(localtimestamp,'ABERTO',fornecedor_id,false) RETURNING id INTO pedido_id;
        INSERT INTO itempedido(id_pedido,id_produto,quantidade,preco_unitario)
        VALUES(pedido_id,produto_id,10,preco) RETURNING id INTO item_id;
        IF i IN (2,3,4) THEN UPDATE pedido SET status='PENDENTE' WHERE id=pedido_id; END IF;
        IF i IN (3,4) THEN
            CALL registrar_entrada(lote_id,autor,setor_id,CASE WHEN i=3 THEN 4 ELSE 10 END,
                                   preco,md5(codigo||'-recebimento')::uuid,item_id);
            UPDATE pedido SET status=CASE WHEN i=3 THEN 'PARCIAL' ELSE 'RECEBIDO' END WHERE id=pedido_id;
        END IF;
        IF i=5 THEN UPDATE pedido SET status='CANCELADO' WHERE id=pedido_id; END IF;
    END LOOP;
END
$carga$;
