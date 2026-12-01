package br.edu.uniesp.pedacin.internal.pedido.dto;

import br.edu.uniesp.pedacin.internal.pedido.entity.OrigemPedido;
import br.edu.uniesp.pedacin.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.pedacin.internal.pedido.entity.TipoPedido;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PedidoResumoResponse(
        Long id,
        String numeroProtocolo,
        Long clienteId,
        String clienteNome,
        TipoPedido tipo,
        StatusPedido status,
        OrigemPedido origem,
        String descricao,
        BigDecimal valor,
        BigDecimal custoMaterial,
        BigDecimal entrada,
        BigDecimal saldo,
        BigDecimal lucro,
        LocalDate dataPedido,
        LocalDate dataEntrega,
        boolean pago,
        boolean retrabalho,
        boolean atrasado,
        boolean alterado
) {
}
