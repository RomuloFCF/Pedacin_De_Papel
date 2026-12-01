package br.edu.uniesp.pedacin.internal.pedido.repository;

import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<PedidoEntity, Long> {

    List<PedidoEntity> findByClienteId(Long clienteId);

    Page<PedidoEntity> findByClienteId(Long clienteId, Pageable pageable);

    Page<PedidoEntity> findByStatus(StatusPedido status, Pageable pageable);

    Page<PedidoEntity> findByClienteIdAndStatus(Long clienteId, StatusPedido status, Pageable pageable);

    boolean existsByClienteId(Long clienteId);

    boolean existsByNumeroProtocolo(String numeroProtocolo);
}
