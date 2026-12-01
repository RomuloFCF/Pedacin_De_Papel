package br.edu.uniesp.pedacin.internal.pedido.dto;

import jakarta.validation.constraints.Size;

/** Corpo opcional das ações de status/pagamento: quem executou a ação (vai para o histórico). */
public record AcaoPedidoRequest(

        @Size(max = 150, message = "O responsável deve possuir no máximo 150 caracteres")
        String responsavel
) {
}
