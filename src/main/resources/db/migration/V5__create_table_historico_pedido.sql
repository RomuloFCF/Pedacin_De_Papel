CREATE TABLE historico_pedido
(
    id             BIGSERIAL     NOT NULL,
    pedido_id      BIGINT        NOT NULL,
    campo          VARCHAR(30)   NOT NULL,
    valor_antigo   VARCHAR(1000),
    valor_novo     VARCHAR(1000),
    responsavel    VARCHAR(150)  NOT NULL,
    data_alteracao TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_historico_pedido PRIMARY KEY (id),
    CONSTRAINT fk_historico_pedido_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos (id)
);

CREATE INDEX idx_historico_pedido_pedido ON historico_pedido (pedido_id);
