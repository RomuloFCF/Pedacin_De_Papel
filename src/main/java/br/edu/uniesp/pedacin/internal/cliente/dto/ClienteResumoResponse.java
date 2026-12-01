package br.edu.uniesp.pedacin.internal.cliente.dto;

public record ClienteResumoResponse(
        Long id,
        String nome,
        String telefone,
        String email,
        String notas,
        boolean ativo
) {
}
