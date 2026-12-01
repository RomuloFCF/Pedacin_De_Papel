package br.edu.uniesp.pedacin.internal.pedido.repository;

import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoMaterialEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface PedidoMaterialRepository extends JpaRepository<PedidoMaterialEntity, Long> {

    boolean existsByMaterialId(Long materialId);

    /** Soma o que pedidos ainda não iniciados já reservaram do material (itens ainda não baixados). */
    @Query("select sum(pm.quantidade) from PedidoMaterialEntity pm "
            + "where pm.material.id = :materialId and pm.baixado = false")
    Optional<BigDecimal> somarReservado(@Param("materialId") Long materialId);
}
