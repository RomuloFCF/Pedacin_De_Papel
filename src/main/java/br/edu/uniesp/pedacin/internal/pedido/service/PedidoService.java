package br.edu.uniesp.pedacin.internal.pedido.service;

import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.pedacin.internal.cliente.service.ClienteService;
import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.internal.material.service.MaterialService;
import br.edu.uniesp.pedacin.internal.pedido.dto.AtualizarPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.CriarPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.ItemPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoDetalheResponse;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoResumoResponse;
import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.pedacin.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.pedacin.internal.pedido.mapper.PedidoMapper;
import br.edu.uniesp.pedacin.internal.pedido.repository.PedidoRepository;
import br.edu.uniesp.pedacin.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final String RESPONSAVEL_PADRAO = "Sistema";

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final MaterialService materialService;

    // ------------------------------------------------------------------ cadastro e consulta

    @Transactional
    public PedidoDetalheResponse criarPedido(CriarPedidoRequest request) {
        ClienteEntity cliente = clienteService.buscarEntidadePorId(request.clienteId());
        PedidoEntity pedido = new PedidoEntity(
                gerarNumeroProtocolo(), cliente, request.tipo(), request.origem(), request.descricao(),
                request.valor(), request.custoMaterial(), request.entrada(),
                request.dataPedido(), request.dataEntrega(), request.pago(),
                responsavel(request.responsavel()));

        if (request.itens() != null && !request.itens().isEmpty()) {
            pedido.substituirItens(carregarMateriais(request.itens()));
        }
        pedidoRepository.save(pedido);
        return PedidoMapper.paraDetalheResposta(pedido);
    }

    @Transactional(readOnly = true)
    public PedidoDetalheResponse buscarPedidoPorId(Long id) {
        return PedidoMapper.paraDetalheResposta(buscarEntidadePorId(id));
    }

    /** Lista com filtros opcionais por cliente e/ou status. */
    @Transactional(readOnly = true)
    public Page<PedidoResumoResponse> listarPedidos(Long clienteId, StatusPedido status, Pageable pageable) {
        Page<PedidoEntity> pagina;
        if (clienteId != null && status != null) {
            pagina = pedidoRepository.findByClienteIdAndStatus(clienteId, status, pageable);
        } else if (clienteId != null) {
            pagina = pedidoRepository.findByClienteId(clienteId, pageable);
        } else if (status != null) {
            pagina = pedidoRepository.findByStatus(status, pageable);
        } else {
            pagina = pedidoRepository.findAll(pageable);
        }
        return pagina.map(PedidoMapper::paraResumoResposta);
    }

    // ------------------------------------------------------------------ alterações

    @Transactional
    public PedidoDetalheResponse atualizarPedido(Long id, AtualizarPedidoRequest request) {
        PedidoEntity pedido = buscarEntidadePorId(id);
        ClienteEntity cliente = clienteService.buscarEntidadePorId(request.clienteId());
        pedido.alterarDados(cliente, request.tipo(), request.origem(), request.descricao(), request.valor(),
                request.custoMaterial(), request.entrada(), request.dataPedido(), request.dataEntrega(),
                responsavel(request.responsavel()));
        return PedidoMapper.paraDetalheResposta(pedido);
    }

    @Transactional
    public PedidoDetalheResponse substituirItens(Long id, List<ItemPedidoRequest> itens) {
        PedidoEntity pedido = buscarEntidadePorId(id);
        pedido.substituirItens(carregarMateriais(itens));
        return PedidoMapper.paraDetalheResposta(pedido);
    }

    @Transactional
    public void excluirPedido(Long id) {
        PedidoEntity pedido = buscarEntidadePorId(id);
        pedido.prepararExclusao();
        pedido.getCliente().removerPedido(pedido);
        pedidoRepository.delete(pedido);
    }

    // ------------------------------------------------------------------ pagamento e status

    @Transactional
    public PedidoDetalheResponse marcarComoPago(Long id, String responsavel) {
        return executar(id, pedido -> pedido.marcarComoPago(responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse desfazerPagamento(Long id, String responsavel) {
        return executar(id, pedido -> pedido.desfazerPagamento(responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse aguardarMaterial(Long id, String responsavel) {
        return executar(id, pedido -> pedido.aguardarMaterial(responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse voltarParaPendente(Long id, String responsavel) {
        return executar(id, pedido -> pedido.voltarParaPendente(responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse iniciarProducao(Long id, String responsavel) {
        return executar(id, pedido -> pedido.iniciarProducao(responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse concluir(Long id, String responsavel) {
        return executar(id, pedido -> pedido.concluir(responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse entregar(Long id, boolean confirmarSaldoPendente, String responsavel) {
        return executar(id, pedido -> pedido.entregar(confirmarSaldoPendente, responsavel(responsavel)));
    }

    @Transactional
    public PedidoDetalheResponse reabrirParaRetrabalho(Long id, String responsavel) {
        return executar(id, pedido -> pedido.reabrirParaRetrabalho(responsavel(responsavel)));
    }

    // ------------------------------------------------------------------ apoio

    @Transactional(readOnly = true)
    public PedidoEntity buscarEntidadePorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido", id));
    }

    private PedidoDetalheResponse executar(Long id, Consumer<PedidoEntity> acao) {
        PedidoEntity pedido = buscarEntidadePorId(id);
        acao.accept(pedido);
        return PedidoMapper.paraDetalheResposta(pedido);
    }

    /** Junta materiais repetidos somando as quantidades e recusa material inativo. */
    private Map<MaterialEntity, BigDecimal> carregarMateriais(List<ItemPedidoRequest> itens) {
        Map<Long, BigDecimal> quantidadePorMaterial = new LinkedHashMap<>();
        for (ItemPedidoRequest item : itens) {
            quantidadePorMaterial.merge(item.materialId(), item.quantidade(), BigDecimal::add);
        }
        Map<MaterialEntity, BigDecimal> materiais = new LinkedHashMap<>();
        quantidadePorMaterial.forEach((materialId, quantidade) -> {
            MaterialEntity material = materialService.buscarEntidadePorId(materialId);
            if (!material.isAtivo()) {
                throw new RegraNegocioException("O material '" + material.getNome() + "' está inativo.");
            }
            materiais.put(material, quantidade);
        });
        return materiais;
    }

    private String gerarNumeroProtocolo() {
        String protocolo;
        do {
            protocolo = "PED-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (pedidoRepository.existsByNumeroProtocolo(protocolo));
        return protocolo;
    }

    private static String responsavel(String responsavel) {
        return responsavel == null || responsavel.isBlank() ? RESPONSAVEL_PADRAO : responsavel.trim();
    }
}
