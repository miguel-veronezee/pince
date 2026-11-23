CREATE TABLE public.preferencia_usuario (
    id_usuario integer PRIMARY KEY REFERENCES public.usuario(id),
    tema varchar(10) NOT NULL DEFAULT 'claro'
        CHECK (tema IN ('claro', 'escuro')),
    densidade varchar(12) NOT NULL DEFAULT 'confortavel'
        CHECK (densidade IN ('confortavel', 'compacta'))
);

CREATE TABLE public.configuracao_sistema (
    id smallint PRIMARY KEY CHECK (id = 1),
    nome_organizacao varchar(80) NOT NULL
        CHECK (length(btrim(nome_organizacao)) BETWEEN 1 AND 80)
);

INSERT INTO public.configuracao_sistema(id, nome_organizacao)
VALUES (1, 'Almoxarifado');

COMMENT ON TABLE public.preferencia_usuario IS 'Preferências visuais por usuário.';
COMMENT ON COLUMN public.preferencia_usuario.id_usuario IS 'PK e FK da conta proprietária das preferências.';
COMMENT ON COLUMN public.preferencia_usuario.tema IS 'Tema visual: claro ou escuro.';
COMMENT ON COLUMN public.preferencia_usuario.densidade IS 'Espaçamento das células das tabelas.';
COMMENT ON TABLE public.configuracao_sistema IS 'Configuração global única da instalação.';
COMMENT ON COLUMN public.configuracao_sistema.id IS 'Chave fixa 1 para impedir múltiplas configurações globais.';
COMMENT ON COLUMN public.configuracao_sistema.nome_organizacao IS 'Nome exibido no cabeçalho das páginas autenticadas.';
