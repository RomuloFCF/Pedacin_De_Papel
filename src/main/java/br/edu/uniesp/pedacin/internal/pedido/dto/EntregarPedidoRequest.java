package br.edu.uniesp.pedacin.internal.pedido.dto;

import jakarta.validation.constraints.Size;

/** Para entregar um pedido com saldo a receber, {@code confirmarSaldoPendente} deve ser true. */
public record EntregarPedidoRequest(

        boolean confirmarSaldoPendente,

        @Size(max = 150, message = "O responsável deve possuir no máximo 150 caracteres")
        String responsavel
) {
}
