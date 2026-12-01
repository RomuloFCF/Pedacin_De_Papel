CREATE TABLE pedidos
(
    id               BIGSERIAL      NOT NULL,
    numero_protocolo VARCHAR(30)    NOT NULL,
    cliente_id       BIGINT         NOT NULL,
    tipo             VARCHAR(20)    NOT NULL,
    status           VARCHAR(30)    NOT NULL DEFAULT 'PENDENTE',
    origem           VARCHAR(20)    NOT NULL DEFAULT 'OUTRO',
    descricao        VARCHAR(1000)  NOT NULL,
    valor            NUMERIC(12, 2) NOT NULL,
    custo_material   NUMERIC(12, 2) NOT NULL DEFAULT 0,
    entrada          NUMERIC(12, 2) NOT NULL DEFAULT 0,
    data_pedido      DATE           NOT NULL,
    data_entrega     DATE           NOT NULL,
    pago             BOOLEAN        NOT NULL DEFAULT FALSE,
    retrabalho       BOOLEAN        NOT NULL DEFAULT FALSE,
    data_criacao     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_pedidos PRIMARY KEY (id),
    CONSTRAINT uk_pedidos_protocolo UNIQUE (numero_protocolo),
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT ck_pedidos_tipo CHECK (tipo IN ('PRODUTO_3D', 'IMPRESSO', 'PERSONALIZADO')),
    CONSTRAINT ck_pedidos_status CHECK (status IN ('PENDENTE', 'AGUARDANDO_MATERIAL', 'EM_PRODUCAO', 'CONCLUIDO', 'ENTREGUE')),
    CONSTRAINT ck_pedidos_origem CHECK (origem IN ('WHATSAPP', 'INSTAGRAM', 'PRESENCIAL', 'OUTRO')),
    CONSTRAINT ck_pedidos_valores CHECK (valor >= 0 AND custo_material >= 0 AND entrada >= 0 AND entrada <= valor)
);

CREATE INDEX idx_pedidos_cliente ON pedidos (cliente_id);
CREATE INDEX idx_pedidos_data_entrega ON pedidos (data_entrega);
