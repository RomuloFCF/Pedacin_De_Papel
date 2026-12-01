package br.edu.uniesp.pedacin.internal.pedido;

import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoDetalheResponse;
import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.pedacin.internal.pedido.entity.TipoPedido;
import br.edu.uniesp.pedacin.internal.pedido.mapper.PedidoMapper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PedidoMapperTest {

    @Test
    void converteOPedidoComItensEHistoricoParaDetalhe() {
        ClienteEntity cliente = new ClienteEntity("Maria", null, null, null);
        MaterialEntity papel = new MaterialEntity("Papel", "folha", new BigDecimal("10"), BigDecimal.ZERO);
        LocalDate hoje = LocalDate.now();
        PedidoEntity pedido = new PedidoEntity("PED-1", cliente, TipoPedido.IMPRESSO, null, "Convites",
                new BigDecimal("100"), new BigDecimal("20"), new BigDecimal("30"), hoje, hoje.plusDays(3), false, "Ana");
        Map<MaterialEntity, BigDecimal> itens = new LinkedHashMap<>();
        itens.put(papel, new BigDecimal("4"));
        pedido.substituirItens(itens);

        PedidoDetalheResponse detalhe = PedidoMapper.paraDetalheResposta(pedido);

        assertThat(detalhe.pedido().clienteNome()).isEqualTo("Maria");
        assertThat(detalhe.pedido().status()).isEqualTo(StatusPedido.PENDENTE);
        assertThat(detalhe.pedido().saldo()).isEqualByComparingTo("70");
        assertThat(detalhe.pedido().lucro()).isEqualByComparingTo("80");
        assertThat(detalhe.pedido().atrasado()).isFalse();
        assertThat(detalhe.itens()).hasSize(1);
        assertThat(detalhe.itens().get(0).materialNome()).isEqualTo("Papel");
        assertThat(detalhe.itens().get(0).baixado()).isFalse();
        assertThat(detalhe.historico()).hasSize(1);
    }
}
