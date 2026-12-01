package br.edu.uniesp.pedacin.internal.pedido;

import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.OrigemPedido;
import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.pedacin.internal.pedido.entity.TipoPedido;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PedidoEntityTest {

    private static final String RESPONSAVEL = "TESTE";
    private final LocalDate hoje = LocalDate.now();

    private ClienteEntity cliente() {
        return new ClienteEntity("Ana", "83999999999", null, null);
    }

    private MaterialEntity papel(String estoque) {
        return new MaterialEntity("Papel", "folha", new BigDecimal(estoque), BigDecimal.ZERO);
    }

    private PedidoEntity pedido(ClienteEntity cliente, String valor, String entrada) {
        return new PedidoEntity("PED-1", cliente, TipoPedido.PERSONALIZADO, OrigemPedido.WHATSAPP,
                "Caixa personalizada", new BigDecimal(valor), BigDecimal.ZERO, new BigDecimal(entrada),
                hoje, hoje.plusDays(3), false, RESPONSAVEL);
    }

    private PedidoEntity pedido(String valor, String entrada) {
        return pedido(cliente(), valor, entrada);
    }

    // ------------------------------------------------------------ abertura

    @Test
    void novoPedidoNasceComoPendenteERegistraHistoricoEVinculoComCliente() {
        ClienteEntity cliente = cliente();

        PedidoEntity pedido = pedido(cliente, "100", "20");

        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.PENDENTE);
        assertThat(pedido.getHistorico()).hasSize(1);
        assertThat(cliente.getPedidos()).hasSize(1);
    }

    @Test
    void naoPermiteAbrirPedidoParaClienteInativo() {
        ClienteEntity cliente = cliente();
        cliente.inativar();

        assertThatThrownBy(() -> pedido(cliente, "100", "0"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("cliente inativo");
    }

    @Test
    void naoPermiteEntradaMaiorQueOValorTotal() {
        assertThatThrownBy(() -> pedido("100", "150"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("entrada");
    }

    @Test
    void naoPermiteEntregaAntesDaDataDoPedido() {
        assertThatThrownBy(() -> new PedidoEntity("PED-2", cliente(), TipoPedido.IMPRESSO, null,
                "Convite", new BigDecimal("50"), null, null, hoje, hoje.minusDays(1), false, RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("anterior");
    }

    // ------------------------------------------------------------ financeiro

    @Test
    void saldoConsideraEntradaEPagamento() {
        PedidoEntity pedido = pedido("100", "20");
        assertThat(pedido.calcularSaldo()).isEqualByComparingTo("80");

        pedido.marcarComoPago(RESPONSAVEL);
        assertThat(pedido.calcularSaldo()).isEqualByComparingTo("0");

        pedido.desfazerPagamento(RESPONSAVEL);
        assertThat(pedido.calcularSaldo()).isEqualByComparingTo("80");
    }

    @Test
    void lucroEValorMenosCustoDeMaterial() {
        PedidoEntity pedido = new PedidoEntity("PED-3", cliente(), TipoPedido.PRODUTO_3D, OrigemPedido.INSTAGRAM,
                "Chaveiro 3D", new BigDecimal("100"), new BigDecimal("35.50"), BigDecimal.ZERO,
                hoje, hoje.plusDays(2), false, RESPONSAVEL);

        assertThat(pedido.calcularLucro()).isEqualByComparingTo("64.50");
    }

    @Test
    void entregaComSaldoPendenteExigeConfirmacao() {
        PedidoEntity pedido = pedido("100", "20");
        pedido.iniciarProducao(RESPONSAVEL);
        pedido.concluir(RESPONSAVEL);

        assertThatThrownBy(() -> pedido.entregar(false, RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("a receber");
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.CONCLUIDO);

        pedido.entregar(true, RESPONSAVEL);
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.ENTREGUE);
    }

    @Test
    void entregaSemSaldoNaoExigeConfirmacao() {
        PedidoEntity pedido = pedido("100", "100");
        pedido.iniciarProducao(RESPONSAVEL);
        pedido.concluir(RESPONSAVEL);

        pedido.entregar(false, RESPONSAVEL);

        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.ENTREGUE);
    }

    // ------------------------------------------------------------ fluxo de status

    @Test
    void naoPermiteTransicaoForaDoFluxo() {
        PedidoEntity pedido = pedido("100", "0");

        assertThatThrownBy(() -> pedido.concluir(RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Não é permitido");
    }

    @Test
    void pedidoEntregueNaoMudaMaisDeStatusNemPodeSerAlterado() {
        PedidoEntity pedido = pedido("100", "100");
        pedido.iniciarProducao(RESPONSAVEL);
        pedido.concluir(RESPONSAVEL);
        pedido.entregar(false, RESPONSAVEL);

        assertThatThrownBy(() -> pedido.iniciarProducao(RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> pedido.alterarDados(pedido.getCliente(), TipoPedido.IMPRESSO, null, "Outra",
                new BigDecimal("100"), null, new BigDecimal("100"), hoje, hoje.plusDays(3), RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("entregues");
    }

    @Test
    void reabrirParaRetrabalhoVoltaParaProducaoEMarcaRetrabalho() {
        PedidoEntity pedido = pedido("100", "0");
        pedido.iniciarProducao(RESPONSAVEL);
        pedido.concluir(RESPONSAVEL);

        pedido.reabrirParaRetrabalho(RESPONSAVEL);

        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.EM_PRODUCAO);
        assertThat(pedido.isRetrabalho()).isTrue();
    }

    @Test
    void soReabrePedidoConcluido() {
        PedidoEntity pedido = pedido("100", "0");

        assertThatThrownBy(() -> pedido.reabrirParaRetrabalho(RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("concluídos");
    }

    // ------------------------------------------------------------ estoque

    @Test
    void iniciarProducaoRetiraMaterialDoEstoqueEVoltarParaPendenteDevolve() {
        MaterialEntity papel = papel("10");
        PedidoEntity pedido = pedido("100", "0");
        pedido.substituirItens(Map.of(papel, new BigDecimal("4")));
        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("10");

        pedido.iniciarProducao(RESPONSAVEL);
        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("6");

        pedido.voltarParaPendente(RESPONSAVEL);
        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("10");
    }

    @Test
    void estoqueInsuficienteImpedeIniciarProducao() {
        MaterialEntity papel = papel("3");
        PedidoEntity pedido = pedido("100", "0");
        pedido.substituirItens(Map.of(papel, new BigDecimal("4")));

        assertThatThrownBy(() -> pedido.iniciarProducao(RESPONSAVEL))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Estoque insuficiente");
        assertThat(pedido.getStatus()).isEqualTo(StatusPedido.PENDENTE);
        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("3");
    }

    @Test
    void materialAdicionadoComPedidoEmProducaoSaiDoEstoqueNaHora() {
        MaterialEntity papel = papel("10");
        PedidoEntity pedido = pedido("100", "0");
        pedido.iniciarProducao(RESPONSAVEL);

        pedido.substituirItens(Map.of(papel, new BigDecimal("3")));

        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("7");
    }

    @Test
    void trocarOsMateriaisDevolveOsAntigosEPegaOsNovos() {
        MaterialEntity papel = papel("10");
        MaterialEntity cola = new MaterialEntity("Cola", "un", new BigDecimal("5"), BigDecimal.ZERO);
        PedidoEntity pedido = pedido("100", "0");
        pedido.substituirItens(Map.of(papel, new BigDecimal("4")));
        pedido.iniciarProducao(RESPONSAVEL);
        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("6");

        pedido.substituirItens(Map.of(cola, new BigDecimal("2")));

        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("10");
        assertThat(cola.getQuantidadeEstoque()).isEqualByComparingTo("3");
        assertThat(pedido.getItens()).hasSize(1);
    }

    @Test
    void naoPermiteMaterialInativoNoPedido() {
        MaterialEntity papel = papel("10");
        papel.inativar();
        PedidoEntity pedido = pedido("100", "0");

        assertThatThrownBy(() -> pedido.substituirItens(Map.of(papel, BigDecimal.ONE)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("inativo");
    }

    @Test
    void excluirPedidoEmProducaoDevolveOMaterialMasPedidoConcluidoNaoPodeSerExcluido() {
        MaterialEntity papel = papel("10");
        PedidoEntity emProducao = pedido("100", "0");
        emProducao.substituirItens(Map.of(papel, new BigDecimal("4")));
        emProducao.iniciarProducao(RESPONSAVEL);

        emProducao.prepararExclusao();
        assertThat(papel.getQuantidadeEstoque()).isEqualByComparingTo("10");

        PedidoEntity concluido = pedido("100", "0");
        concluido.iniciarProducao(RESPONSAVEL);
        concluido.concluir(RESPONSAVEL);
        assertThatThrownBy(concluido::prepararExclusao)
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não podem ser excluídos");
    }

    // ------------------------------------------------------------ histórico

    @Test
    void alterarDadosRegistraNoHistoricoEMarcaOPedidoComoAlterado() {
        PedidoEntity pedido = pedido("100", "20");
        assertThat(pedido.isAlterado()).isFalse();
        int antes = pedido.getHistorico().size();

        pedido.alterarDados(pedido.getCliente(), TipoPedido.PERSONALIZADO, OrigemPedido.WHATSAPP,
                "Caixa personalizada GRANDE", new BigDecimal("120"), BigDecimal.ZERO, new BigDecimal("20"),
                hoje, hoje.plusDays(5), RESPONSAVEL);

        assertThat(pedido.getHistorico().size() - antes).isEqualTo(3); // descrição, valor e data de entrega
        assertThat(pedido.isAlterado()).isTrue();
        assertThat(pedido.getDescricao()).isEqualTo("Caixa personalizada GRANDE");
    }

    @Test
    void alterarDadosSemMudancaNaoGeraHistorico() {
        PedidoEntity pedido = pedido("100", "20");
        int antes = pedido.getHistorico().size();

        pedido.alterarDados(pedido.getCliente(), TipoPedido.PERSONALIZADO, OrigemPedido.WHATSAPP,
                "Caixa personalizada", new BigDecimal("100.00"), BigDecimal.ZERO, new BigDecimal("20"),
                hoje, hoje.plusDays(3), RESPONSAVEL);

        assertThat(pedido.getHistorico().size()).isEqualTo(antes);
        assertThat(pedido.isAlterado()).isFalse();
    }

    @Test
    void pedidoAtrasadoSoSeNaoEstiverFinalizado() {
        PedidoEntity pedido = pedido("100", "0");

        assertThat(pedido.isAtrasado(hoje.plusDays(10))).isTrue();
        assertThat(pedido.isAtrasado(hoje)).isFalse();

        pedido.iniciarProducao(RESPONSAVEL);
        pedido.concluir(RESPONSAVEL);
        assertThat(pedido.isAtrasado(hoje.plusDays(10))).isFalse();
    }
}
