package br.edu.uniesp.pedacin.internal.material.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record CorrigirEstoqueRequest(

        @NotNull(message = "A nova quantidade é obrigatória")
        @PositiveOrZero(message = "A quantidade não pode ser negativa")
        BigDecimal novaQuantidade
) {
}
