package br.edu.uniesp.pedacin.internal.cliente.controller;

import br.edu.uniesp.pedacin.internal.cliente.dto.AtualizarClienteRequest;
import br.edu.uniesp.pedacin.internal.cliente.dto.ClienteResumoResponse;
import br.edu.uniesp.pedacin.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.pedacin.internal.cliente.dto.CriarClienteResponse;
import br.edu.uniesp.pedacin.internal.cliente.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    public ResponseEntity<CriarClienteResponse> criar(@Valid @RequestBody CriarClienteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criarCliente(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(clienteService.buscarClientePorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<ClienteResumoResponse>> listarTodos(@PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(clienteService.listarTodos(pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ClienteResumoResponse> atualizar(@PathVariable Long id,
                                                           @Valid @RequestBody AtualizarClienteRequest request) {
        return ResponseEntity.ok(clienteService.atualizarCliente(id, request));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        clienteService.inativarCliente(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        clienteService.ativarCliente(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        clienteService.excluirCliente(id);
        return ResponseEntity.noContent().build();
    }
}
