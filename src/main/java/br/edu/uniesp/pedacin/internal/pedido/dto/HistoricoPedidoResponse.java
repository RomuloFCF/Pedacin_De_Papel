package br.edu.uniesp.pedacin.internal.pedido.dto;

import java.time.LocalDateTime;

public record HistoricoPedidoResponse(
        String campo,
        String valorAntigo,
        String valorNovo,
        String responsavel,
        LocalDateTime dataAlteracao
) {
}
