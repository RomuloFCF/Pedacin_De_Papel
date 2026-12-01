package br.edu.uniesp.pedacin.internal.material.dto;

import java.math.BigDecimal;

public record MaterialResumoResponse(
        Long id,
        String nome,
        String unidade,
        BigDecimal quantidadeEstoque,
        BigDecimal estoqueMinimo,
        BigDecimal reservado,
        BigDecimal disponivel,
        boolean abaixoDoMinimo,
        boolean ativo
) {
}
