package br.edu.uniesp.pedacin.internal.pedido.mapper;

import br.edu.uniesp.pedacin.internal.pedido.dto.HistoricoPedidoResponse;
import br.edu.uniesp.pedacin.internal.pedido.dto.ItemPedidoResponse;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoDetalheResponse;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoResumoResponse;
import br.edu.uniesp.pedacin.internal.pedido.entity.HistoricoPedidoEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoMaterialEntity;

import java.time.LocalDate;

/** Deve ser chamado dentro da transação do service (cliente e material são carregados sob demanda). */
public final class PedidoMapper {

    private PedidoMapper() {
    }

    public static PedidoResumoResponse paraResumoResposta(PedidoEntity pedido) {
        return new PedidoResumoResponse(
                pedido.getId(),
                pedido.getNumeroProtocolo(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNome(),
                pedido.getTipo(),
                pedido.getStatus(),
                pedido.getOrigem(),
                pedido.getDescricao(),
                pedido.getValor(),
                pedido.getCustoMaterial(),
                pedido.getEntrada(),
                pedido.calcularSaldo(),
                pedido.calcularLucro(),
                pedido.getDataPedido(),
                pedido.getDataEntrega(),
                pedido.isPago(),
                pedido.isRetrabalho(),
                pedido.isAtrasado(LocalDate.now()),
                pedido.isAlterado()
        );
    }

    public static PedidoDetalheResponse paraDetalheResposta(PedidoEntity pedido) {
        return new PedidoDetalheResponse(
                paraResumoResposta(pedido),
                pedido.getItens().stream().map(PedidoMapper::paraItemResposta).toList(),
                pedido.getHistorico().stream().map(PedidoMapper::paraHistoricoResposta).toList()
        );
    }

    private static ItemPedidoResponse paraItemResposta(PedidoMaterialEntity item) {
        return new ItemPedidoResponse(
                item.getId(),
                item.getMaterial().getId(),
                item.getMaterial().getNome(),
                item.getMaterial().getUnidade(),
                item.getQuantidade(),
                item.isBaixado()
        );
    }

    private static HistoricoPedidoResponse paraHistoricoResposta(HistoricoPedidoEntity registro) {
        return new HistoricoPedidoResponse(
                registro.getCampo(),
                registro.getValorAntigo(),
                registro.getValorNovo(),
                registro.getResponsavel(),
                registro.getDataAlteracao()
        );
    }
}
