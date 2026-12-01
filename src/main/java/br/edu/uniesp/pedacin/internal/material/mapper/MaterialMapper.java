package br.edu.uniesp.pedacin.internal.material.mapper;

import br.edu.uniesp.pedacin.internal.material.dto.CriarMaterialRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CriarMaterialResponse;
import br.edu.uniesp.pedacin.internal.material.dto.MaterialResumoResponse;
import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;

import java.math.BigDecimal;

public final class MaterialMapper {

    private MaterialMapper() {
    }

    public static MaterialEntity converteParaEntidade(CriarMaterialRequest request) {
        return new MaterialEntity(
                request.nome(),
                request.unidade(),
                request.quantidadeEstoque(),
                request.estoqueMinimo()
        );
    }

    public static CriarMaterialResponse converterParaResposta(MaterialEntity material) {
        return new CriarMaterialResponse(material.getId(), material.getNome());
    }

    /** @param reservado quantidade já prometida a pedidos que ainda não entraram em produção */
    public static MaterialResumoResponse paraResumoResposta(MaterialEntity material, BigDecimal reservado) {
        return new MaterialResumoResponse(
                material.getId(),
                material.getNome(),
                material.getUnidade(),
                material.getQuantidadeEstoque(),
                material.getEstoqueMinimo(),
                reservado,
                material.calcularDisponivel(reservado),
                material.isAbaixoDoMinimo(),
                material.isAtivo()
        );
    }
}
