package br.edu.uniesp.pedacin.internal.pedido.controller;

import br.edu.uniesp.pedacin.internal.pedido.dto.AcaoPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.AtualizarPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.CriarPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.EntregarPedidoRequest;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoDetalheResponse;
import br.edu.uniesp.pedacin.internal.pedido.dto.PedidoResumoResponse;
import br.edu.uniesp.pedacin.internal.pedido.dto.SubstituirItensRequest;
import br.edu.uniesp.pedacin.internal.pedido.entity.StatusPedido;
import br.edu.uniesp.pedacin.internal.pedido.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoDetalheResponse> criar(@Valid @RequestBody CriarPedidoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.criarPedido(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDetalheResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.buscarPedidoPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<PedidoResumoResponse>> listar(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) StatusPedido status,
            @PageableDefault(size = 10, sort = "dataEntrega") Pageable pageable) {
        return ResponseEntity.ok(pedidoService.listarPedidos(clienteId, status, pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<PedidoDetalheResponse> atualizar(@PathVariable Long id,
                                                           @Valid @RequestBody AtualizarPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.atualizarPedido(id, request));
    }

    @PutMapping("/{id}/itens")
    public ResponseEntity<PedidoDetalheResponse> substituirItens(@PathVariable Long id,
                                                                 @Valid @RequestBody SubstituirItensRequest request) {
        return ResponseEntity.ok(pedidoService.substituirItens(id, request.itens()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        pedidoService.excluirPedido(id);
        return ResponseEntity.noContent().build();
    }

    // ---- pagamento

    @PatchMapping("/{id}/pagar")
    public ResponseEntity<PedidoDetalheResponse> pagar(@PathVariable Long id,
                                                       @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.marcarComoPago(id, responsavel(request)));
    }

    @PatchMapping("/{id}/desfazer-pagamento")
    public ResponseEntity<PedidoDetalheResponse> desfazerPagamento(@PathVariable Long id,
                                                                   @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.desfazerPagamento(id, responsavel(request)));
    }

    // ---- status

    @PatchMapping("/{id}/aguardar-material")
    public ResponseEntity<PedidoDetalheResponse> aguardarMaterial(@PathVariable Long id,
                                                                  @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.aguardarMaterial(id, responsavel(request)));
    }

    @PatchMapping("/{id}/pendente")
    public ResponseEntity<PedidoDetalheResponse> voltarParaPendente(@PathVariable Long id,
                                                                    @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.voltarParaPendente(id, responsavel(request)));
    }

    @PatchMapping("/{id}/iniciar-producao")
    public ResponseEntity<PedidoDetalheResponse> iniciarProducao(@PathVariable Long id,
                                                                 @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.iniciarProducao(id, responsavel(request)));
    }

    @PatchMapping("/{id}/concluir")
    public ResponseEntity<PedidoDetalheResponse> concluir(@PathVariable Long id,
                                                          @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.concluir(id, responsavel(request)));
    }

    @PatchMapping("/{id}/entregar")
    public ResponseEntity<PedidoDetalheResponse> entregar(@PathVariable Long id,
                                                          @Valid @RequestBody(required = false) EntregarPedidoRequest request) {
        boolean confirmar = request != null && request.confirmarSaldoPendente();
        String responsavel = request == null ? null : request.responsavel();
        return ResponseEntity.ok(pedidoService.entregar(id, confirmar, responsavel));
    }

    @PatchMapping("/{id}/retrabalho")
    public ResponseEntity<PedidoDetalheResponse> reabrirParaRetrabalho(@PathVariable Long id,
                                                                       @Valid @RequestBody(required = false) AcaoPedidoRequest request) {
        return ResponseEntity.ok(pedidoService.reabrirParaRetrabalho(id, responsavel(request)));
    }

    private static String responsavel(AcaoPedidoRequest request) {
        return request == null ? null : request.responsavel();
    }
}
