package br.edu.uniesp.pedacin.internal.material.controller;

import br.edu.uniesp.pedacin.internal.material.dto.AtualizarMaterialRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CorrigirEstoqueRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CriarMaterialRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CriarMaterialResponse;
import br.edu.uniesp.pedacin.internal.material.dto.MaterialResumoResponse;
import br.edu.uniesp.pedacin.internal.material.dto.ReporEstoqueRequest;
import br.edu.uniesp.pedacin.internal.material.service.MaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/materiais")
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService materialService;

    @PostMapping
    public ResponseEntity<CriarMaterialResponse> criar(@Valid @RequestBody CriarMaterialRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(materialService.criarMaterial(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MaterialResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(materialService.buscarMaterialPorId(id));
    }

    @GetMapping
    public ResponseEntity<Page<MaterialResumoResponse>> listarTodos(@PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(materialService.listarTodos(pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<MaterialResumoResponse> atualizar(@PathVariable Long id,
                                                            @Valid @RequestBody AtualizarMaterialRequest request) {
        return ResponseEntity.ok(materialService.atualizarMaterial(id, request));
    }

    @PatchMapping("/{id}/repor-estoque")
    public ResponseEntity<MaterialResumoResponse> reporEstoque(@PathVariable Long id,
                                                               @Valid @RequestBody ReporEstoqueRequest request) {
        return ResponseEntity.ok(materialService.reporEstoque(id, request));
    }

    @PatchMapping("/{id}/corrigir-estoque")
    public ResponseEntity<MaterialResumoResponse> corrigirEstoque(@PathVariable Long id,
                                                                  @Valid @RequestBody CorrigirEstoqueRequest request) {
        return ResponseEntity.ok(materialService.corrigirEstoque(id, request));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        materialService.ativarMaterial(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        materialService.inativarMaterial(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        materialService.excluirMaterial(id);
        return ResponseEntity.noContent().build();
    }
}
