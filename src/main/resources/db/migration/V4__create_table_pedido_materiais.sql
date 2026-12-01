CREATE TABLE pedido_materiais
(
    id          BIGSERIAL      NOT NULL,
    pedido_id   BIGINT         NOT NULL,
    material_id BIGINT         NOT NULL,
    quantidade  NUMERIC(12, 2) NOT NULL,
    baixado     BOOLEAN        NOT NULL DEFAULT FALSE,

    CONSTRAINT pk_pedido_materiais PRIMARY KEY (id),
    CONSTRAINT fk_pedido_materiais_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos (id),
    CONSTRAINT fk_pedido_materiais_material FOREIGN KEY (material_id) REFERENCES materiais (id),
    CONSTRAINT ck_pedido_materiais_quantidade CHECK (quantidade > 0)
);

CREATE INDEX idx_pedido_materiais_pedido ON pedido_materiais (pedido_id);
CREATE INDEX idx_pedido_materiais_material ON pedido_materiais (material_id);
