package br.edu.uniesp.pedacin.internal.pedido.entity;

public enum StatusPedido {
    PENDENTE("Pendente"),
    AGUARDANDO_MATERIAL("Aguardando material"),
    EM_PRODUCAO("Em produção"),
    CONCLUIDO("Concluído"),
    ENTREGUE("Entregue");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /** A partir da produção o material do pedido já saiu do estoque. */
    public boolean consomeEstoque() {
        return this == EM_PRODUCAO || this == CONCLUIDO || this == ENTREGUE;
    }

    public boolean isFinalizado() {
        return this == CONCLUIDO || this == ENTREGUE;
    }

    /** Fluxo permitido: PENDENTE/AGUARDANDO_MATERIAL -> EM_PRODUCAO -> CONCLUIDO -> ENTREGUE. */
    public boolean podeIrPara(StatusPedido destino) {
        return switch (this) {
            case PENDENTE -> destino == AGUARDANDO_MATERIAL || destino == EM_PRODUCAO;
            case AGUARDANDO_MATERIAL -> destino == PENDENTE || destino == EM_PRODUCAO;
            case EM_PRODUCAO -> destino == PENDENTE || destino == AGUARDANDO_MATERIAL || destino == CONCLUIDO;
            case CONCLUIDO -> destino == EM_PRODUCAO || destino == ENTREGUE;
            case ENTREGUE -> false;
        };
    }
}
