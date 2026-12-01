package br.edu.uniesp.pedacin.internal.pedido.dto;

import br.edu.uniesp.pedacin.internal.pedido.entity.OrigemPedido;
import br.edu.uniesp.pedacin.internal.pedido.entity.TipoPedido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CriarPedidoRequest(

        @NotNull(message = "O cliente é obrigatório")
        Long clienteId,

        @NotNull(message = "O tipo do pedido é obrigatório")
        TipoPedido tipo,

        OrigemPedido origem,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 1000, message = "A descrição deve possuir no máximo 1000 caracteres")
        String descricao,

        @NotNull(message = "O valor é obrigatório")
        @PositiveOrZero(message = "O valor não pode ser negativo")
        BigDecimal valor,

        @PositiveOrZero(message = "O custo de material não pode ser negativo")
        BigDecimal custoMaterial,

        @PositiveOrZero(message = "A entrada não pode ser negativa")
        BigDecimal entrada,

        @NotNull(message = "A data do pedido é obrigatória")
        LocalDate dataPedido,

        @NotNull(message = "A data de entrega é obrigatória")
        LocalDate dataEntrega,

        boolean pago,

        @Size(max = 150, message = "O responsável deve possuir no máximo 150 caracteres")
        String responsavel,

        @Valid
        List<ItemPedidoRequest> itens
) {
}
