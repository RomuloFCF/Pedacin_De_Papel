package br.edu.uniesp.pedacin.internal.pedido.dto;

import java.math.BigDecimal;

public record ItemPedidoResponse(
        Long id,
        Long materialId,
        String materialNome,
        String unidade,
        BigDecimal quantidade,
        boolean baixado
) {
}
