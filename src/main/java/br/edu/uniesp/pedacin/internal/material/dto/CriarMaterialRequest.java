package br.edu.uniesp.pedacin.internal.material.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CriarMaterialRequest(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve possuir no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "A unidade é obrigatória")
        @Size(max = 20, message = "A unidade deve possuir no máximo 20 caracteres")
        String unidade,

        @PositiveOrZero(message = "A quantidade em estoque não pode ser negativa")
        BigDecimal quantidadeEstoque,

        @PositiveOrZero(message = "O estoque mínimo não pode ser negativo")
        BigDecimal estoqueMinimo
) {
}
