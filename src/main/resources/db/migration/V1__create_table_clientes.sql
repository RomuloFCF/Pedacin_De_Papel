CREATE TABLE clientes
(
    id       BIGSERIAL    NOT NULL,
    nome     VARCHAR(150) NOT NULL,
    telefone VARCHAR(20),
    email    VARCHAR(150),
    notas    VARCHAR(500),
    ativo    BOOLEAN      NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uk_clientes_nome UNIQUE (nome)
);
