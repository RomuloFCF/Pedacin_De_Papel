package br.edu.uniesp.pedacin.internal.pedido.entity;

import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import br.edu.uniesp.pedacin.shared.util.FormatadorUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Raiz do agregado de pedido: controla seus itens de material, o histórico de alterações
 * e as regras de status, pagamento e estoque.
 */
@Entity
@Getter
@Table(name = "pedidos")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PedidoEntity {

    /** Mudanças que a produção precisa saber (usadas para marcar o pedido como "alterado"). */
    private static final Set<String> CAMPOS_MONITORADOS = Set.of("descricao", "dataEntrega", "valor", "tipo");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_protocolo", nullable = false, unique = true, length = 30)
    private String numeroProtocolo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoPedido tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusPedido status = StatusPedido.PENDENTE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrigemPedido origem = OrigemPedido.OUTRO;

    @Column(nullable = false, length = 1000)
    private String descricao;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Column(name = "custo_material", nullable = false, precision = 12, scale = 2)
    private BigDecimal custoMaterial = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal entrada = BigDecimal.ZERO;

    @Column(name = "data_pedido", nullable = false)
    private LocalDate dataPedido;

    @Column(name = "data_entrega", nullable = false)
    private LocalDate dataEntrega;

    @Column(nullable = false)
    private boolean pago;

    @Column(nullable = false)
    private boolean retrabalho;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PedidoMaterialEntity> itens = new ArrayList<>();

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HistoricoPedidoEntity> historico = new ArrayList<>();

    public PedidoEntity(String numeroProtocolo, ClienteEntity cliente, TipoPedido tipo, OrigemPedido origem,
                        String descricao, BigDecimal valor, BigDecimal custoMaterial, BigDecimal entrada,
                        LocalDate dataPedido, LocalDate dataEntrega, boolean pago, String responsavel) {
        validarDados(tipo, descricao, valor, custoMaterial, entrada, dataPedido, dataEntrega);
        cliente.adicionarPedido(this); // valida que o cliente está ativo

        this.numeroProtocolo = numeroProtocolo;
        this.cliente = cliente;
        this.tipo = tipo;
        this.origem = origem == null ? OrigemPedido.OUTRO : origem;
        this.descricao = descricao.trim();
        this.valor = valor;
        this.custoMaterial = zeroSeNulo(custoMaterial);
        this.entrada = zeroSeNulo(entrada);
        this.dataPedido = dataPedido;
        this.dataEntrega = dataEntrega;
        this.pago = pago;
        this.status = StatusPedido.PENDENTE;
        this.dataCriacao = LocalDateTime.now();
        registrarMudanca("status", null, StatusPedido.PENDENTE.getDescricao(), responsavel);
    }

    // ------------------------------------------------------------------ dados do pedido

    /** Altera os dados comerciais do pedido e registra no histórico tudo o que mudou. */
    public void alterarDados(ClienteEntity cliente, TipoPedido tipo, OrigemPedido origem, String descricao,
                             BigDecimal valor, BigDecimal custoMaterial, BigDecimal entrada,
                             LocalDate dataPedido, LocalDate dataEntrega, String responsavel) {
        if (this.status == StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Pedidos entregues não podem ser alterados.");
        }
        validarDados(tipo, descricao, valor, custoMaterial, entrada, dataPedido, dataEntrega);

        if (!Objects.equals(this.cliente.getId(), cliente.getId())) {
            cliente.adicionarPedido(this); // valida que o novo cliente está ativo
            registrarMudanca("cliente", this.cliente.getNome(), cliente.getNome(), responsavel);
            this.cliente.removerPedido(this);
            this.cliente = cliente;
        }
        if (this.tipo != tipo) {
            registrarMudanca("tipo", this.tipo.getDescricao(), tipo.getDescricao(), responsavel);
            this.tipo = tipo;
        }
        OrigemPedido novaOrigem = origem == null ? OrigemPedido.OUTRO : origem;
        if (this.origem != novaOrigem) {
            registrarMudanca("origem", this.origem.getDescricao(), novaOrigem.getDescricao(), responsavel);
            this.origem = novaOrigem;
        }
        String novaDescricao = descricao.trim();
        if (!this.descricao.equals(novaDescricao)) {
            registrarMudanca("descricao", this.descricao, novaDescricao, responsavel);
            this.descricao = novaDescricao;
        }
        if (this.valor.compareTo(valor) != 0) {
            registrarMudanca("valor", FormatadorUtil.decimal(this.valor), FormatadorUtil.decimal(valor), responsavel);
            this.valor = valor;
        }
        BigDecimal novoCusto = zeroSeNulo(custoMaterial);
        if (this.custoMaterial.compareTo(novoCusto) != 0) {
            registrarMudanca("custoMaterial", FormatadorUtil.decimal(this.custoMaterial), FormatadorUtil.decimal(novoCusto), responsavel);
            this.custoMaterial = novoCusto;
        }
        BigDecimal novaEntrada = zeroSeNulo(entrada);
        if (this.entrada.compareTo(novaEntrada) != 0) {
            registrarMudanca("entrada", FormatadorUtil.decimal(this.entrada), FormatadorUtil.decimal(novaEntrada), responsavel);
            this.entrada = novaEntrada;
        }
        if (!this.dataPedido.equals(dataPedido)) {
            registrarMudanca("dataPedido", this.dataPedido.toString(), dataPedido.toString(), responsavel);
            this.dataPedido = dataPedido;
        }
        if (!this.dataEntrega.equals(dataEntrega)) {
            registrarMudanca("dataEntrega", this.dataEntrega.toString(), dataEntrega.toString(), responsavel);
            this.dataEntrega = dataEntrega;
        }
    }

    // ------------------------------------------------------------------ pagamento

    public void marcarComoPago(String responsavel) {
        if (!this.pago) {
            this.pago = true;
            registrarMudanca("pagamento", "Não pago", "Pago", responsavel);
        }
    }

    public void desfazerPagamento(String responsavel) {
        if (this.pago) {
            this.pago = false;
            registrarMudanca("pagamento", "Pago", "Não pago", responsavel);
        }
    }

    // ------------------------------------------------------------------ materiais

    /**
     * Substitui a lista de materiais do pedido. Se o pedido já estiver em produção,
     * devolve ao estoque o que tinha saído e retira o novo material na hora.
     */
    public void substituirItens(Map<MaterialEntity, BigDecimal> novosItens) {
        if (this.status == StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Pedidos entregues não podem ter os materiais alterados.");
        }
        this.itens.forEach(PedidoMaterialEntity::devolverAoEstoque);
        this.itens.clear();
        novosItens.forEach(this::adicionarItem);
    }

    private void adicionarItem(MaterialEntity material, BigDecimal quantidade) {
        PedidoMaterialEntity item = new PedidoMaterialEntity(this, material, quantidade);
        if (this.status.consomeEstoque()) {
            item.baixarDoEstoque();
        }
        this.itens.add(item);
    }

    // ------------------------------------------------------------------ transições de status

    public void aguardarMaterial(String responsavel) {
        mudarStatus(StatusPedido.AGUARDANDO_MATERIAL, responsavel);
    }

    public void voltarParaPendente(String responsavel) {
        mudarStatus(StatusPedido.PENDENTE, responsavel);
    }

    /** Ao iniciar a produção, os materiais do pedido saem do estoque. */
    public void iniciarProducao(String responsavel) {
        mudarStatus(StatusPedido.EM_PRODUCAO, responsavel);
    }

    public void concluir(String responsavel) {
        mudarStatus(StatusPedido.CONCLUIDO, responsavel);
    }

    /** Não permite entregar com valor a receber, a menos que a entrega seja confirmada explicitamente. */
    public void entregar(boolean confirmarSaldoPendente, String responsavel) {
        validarTransicao(StatusPedido.ENTREGUE);
        BigDecimal saldo = calcularSaldo();
        if (saldo.signum() > 0 && !confirmarSaldoPendente) {
            throw new RegraNegocioException("O pedido ainda tem " + FormatadorUtil.moeda(saldo)
                    + " a receber. Confirme a entrega para prosseguir mesmo assim.");
        }
        mudarStatus(StatusPedido.ENTREGUE, responsavel);
    }

    /** Pedido concluído com erro volta para a produção e fica marcado como retrabalho. */
    public void reabrirParaRetrabalho(String responsavel) {
        if (this.status != StatusPedido.CONCLUIDO) {
            throw new RegraNegocioException("Somente pedidos concluídos podem ser reabertos para retrabalho.");
        }
        mudarStatus(StatusPedido.EM_PRODUCAO, responsavel);
        if (!this.retrabalho) {
            this.retrabalho = true;
            registrarMudanca("retrabalho", "Não", "Sim", responsavel);
        }
    }

    /** Valida se o pedido pode ser excluído e devolve ao estoque os materiais que já tinham saído. */
    public void prepararExclusao() {
        if (this.status.isFinalizado()) {
            throw new RegraNegocioException("Pedidos concluídos ou entregues não podem ser excluídos.");
        }
        this.itens.forEach(PedidoMaterialEntity::devolverAoEstoque);
    }

    private void mudarStatus(StatusPedido novo, String responsavel) {
        validarTransicao(novo);
        boolean consumia = this.status.consomeEstoque();
        if (!consumia && novo.consomeEstoque()) {
            this.itens.forEach(PedidoMaterialEntity::baixarDoEstoque);
        } else if (consumia && !novo.consomeEstoque()) {
            this.itens.forEach(PedidoMaterialEntity::devolverAoEstoque);
        }
        StatusPedido anterior = this.status;
        this.status = novo;
        registrarMudanca("status", anterior.getDescricao(), novo.getDescricao(), responsavel);
    }

    private void validarTransicao(StatusPedido novo) {
        if (!this.status.podeIrPara(novo)) {
            throw new RegraNegocioException("Não é permitido mudar o pedido de '" + this.status.getDescricao()
                    + "' para '" + novo.getDescricao() + "'.");
        }
    }

    // ------------------------------------------------------------------ consultas do domínio

    /** Quanto ainda falta receber do cliente. */
    public BigDecimal calcularSaldo() {
        if (this.pago) {
            return BigDecimal.ZERO;
        }
        return this.valor.subtract(this.entrada).max(BigDecimal.ZERO);
    }

    public BigDecimal calcularLucro() {
        return this.valor.subtract(this.custoMaterial);
    }

    public boolean isAtrasado(LocalDate hoje) {
        return this.dataEntrega.isBefore(hoje) && !this.status.isFinalizado();
    }

    /** Pedido em aberto que teve descrição, entrega, valor ou tipo alterados depois de cadastrado. */
    public boolean isAlterado() {
        return !this.status.isFinalizado()
                && this.historico.stream().anyMatch(h -> CAMPOS_MONITORADOS.contains(h.getCampo()));
    }

    public List<PedidoMaterialEntity> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public List<HistoricoPedidoEntity> getHistorico() {
        return Collections.unmodifiableList(historico);
    }

    // ------------------------------------------------------------------ apoio

    private void registrarMudanca(String campo, String valorAntigo, String valorNovo, String responsavel) {
        this.historico.add(new HistoricoPedidoEntity(this, campo, valorAntigo, valorNovo, responsavel));
    }

    private static void validarDados(TipoPedido tipo, String descricao, BigDecimal valor, BigDecimal custoMaterial,
                                     BigDecimal entrada, LocalDate dataPedido, LocalDate dataEntrega) {
        if (tipo == null) {
            throw new RegraNegocioException("O tipo do pedido é obrigatório.");
        }
        if (descricao == null || descricao.isBlank()) {
            throw new RegraNegocioException("A descrição do pedido é obrigatória.");
        }
        if (descricao.trim().length() > 1000) {
            throw new RegraNegocioException("A descrição do pedido deve possuir no máximo 1000 caracteres.");
        }
        if (valor == null || valor.signum() < 0) {
            throw new RegraNegocioException("O valor do pedido não pode ser negativo.");
        }
        if (zeroSeNulo(custoMaterial).signum() < 0) {
            throw new RegraNegocioException("O custo de material não pode ser negativo.");
        }
        BigDecimal valorEntrada = zeroSeNulo(entrada);
        if (valorEntrada.signum() < 0) {
            throw new RegraNegocioException("A entrada não pode ser negativa.");
        }
        if (valorEntrada.compareTo(valor) > 0) {
            throw new RegraNegocioException("A entrada não pode ser maior que o valor total.");
        }
        if (dataPedido == null || dataEntrega == null) {
            throw new RegraNegocioException("As datas do pedido e da entrega são obrigatórias.");
        }
        if (dataEntrega.isBefore(dataPedido)) {
            throw new RegraNegocioException("A data de entrega não pode ser anterior à data do pedido.");
        }
    }

    private static BigDecimal zeroSeNulo(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
