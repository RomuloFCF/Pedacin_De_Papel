package br.edu.uniesp.pedacin.internal.pedido.dto;

import java.util.List;

public record PedidoDetalheResponse(
        PedidoResumoResponse pedido,
        List<ItemPedidoResponse> itens,
        List<HistoricoPedidoResponse> historico
) {
}
