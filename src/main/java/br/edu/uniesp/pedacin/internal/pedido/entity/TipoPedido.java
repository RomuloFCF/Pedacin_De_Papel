package br.edu.uniesp.pedacin.internal.pedido.entity;

public enum TipoPedido {
    PRODUTO_3D("3D"),
    IMPRESSO("Impresso"),
    PERSONALIZADO("Personalizado");

    private final String descricao;

    TipoPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
