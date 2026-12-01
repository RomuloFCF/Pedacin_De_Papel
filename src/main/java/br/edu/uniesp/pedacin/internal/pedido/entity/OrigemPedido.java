package br.edu.uniesp.pedacin.internal.pedido.entity;

public enum OrigemPedido {
    WHATSAPP("WhatsApp"),
    INSTAGRAM("Instagram"),
    PRESENCIAL("Presencial"),
    OUTRO("Outro");

    private final String descricao;

    OrigemPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
