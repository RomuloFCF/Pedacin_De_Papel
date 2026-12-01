package br.edu.uniesp.pedacin.internal.cliente.mapper;

import br.edu.uniesp.pedacin.internal.cliente.dto.ClienteResumoResponse;
import br.edu.uniesp.pedacin.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.pedacin.internal.cliente.dto.CriarClienteResponse;
import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;

public final class ClienteMapper {

    private ClienteMapper() {
    }

    public static ClienteEntity converteParaEntidade(CriarClienteRequest request) {
        return new ClienteEntity(
                request.nome(),
                request.telefone(),
                request.email(),
                request.notas()
        );
    }

    public static CriarClienteResponse converterParaResposta(ClienteEntity cliente) {
        return new CriarClienteResponse(
                cliente.getId(),
                cliente.getNome()
        );
    }

    public static ClienteResumoResponse paraResumoResposta(ClienteEntity cliente) {
        return new ClienteResumoResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail(),
                cliente.getNotas(),
                cliente.isAtivo()
        );
    }
}
