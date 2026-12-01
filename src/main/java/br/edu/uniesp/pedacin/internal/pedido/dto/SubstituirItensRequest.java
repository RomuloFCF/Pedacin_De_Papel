package br.edu.uniesp.pedacin.internal.pedido.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record SubstituirItensRequest(

        @NotNull(message = "A lista de materiais é obrigatória (pode ser vazia)")
        @Valid
        List<ItemPedidoRequest> itens
) {
}
