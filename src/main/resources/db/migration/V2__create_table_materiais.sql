CREATE TABLE materiais
(
    id                 BIGSERIAL      NOT NULL,
    nome               VARCHAR(150)   NOT NULL,
    unidade            VARCHAR(20)    NOT NULL DEFAULT 'un',
    quantidade_estoque NUMERIC(12, 2) NOT NULL DEFAULT 0,
    estoque_minimo     NUMERIC(12, 2) NOT NULL DEFAULT 0,
    ativo              BOOLEAN        NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_materiais PRIMARY KEY (id),
    CONSTRAINT uk_materiais_nome UNIQUE (nome),
    CONSTRAINT ck_materiais_estoque CHECK (quantidade_estoque >= 0),
    CONSTRAINT ck_materiais_minimo CHECK (estoque_minimo >= 0)
);
