package br.edu.uniesp.pedacin.internal.material.service;

import br.edu.uniesp.pedacin.internal.material.dto.AtualizarMaterialRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CorrigirEstoqueRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CriarMaterialRequest;
import br.edu.uniesp.pedacin.internal.material.dto.CriarMaterialResponse;
import br.edu.uniesp.pedacin.internal.material.dto.MaterialResumoResponse;
import br.edu.uniesp.pedacin.internal.material.dto.ReporEstoqueRequest;
import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.internal.material.mapper.MaterialMapper;
import br.edu.uniesp.pedacin.internal.material.repository.MaterialRepository;
import br.edu.uniesp.pedacin.internal.pedido.repository.PedidoMaterialRepository;
import br.edu.uniesp.pedacin.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final PedidoMaterialRepository pedidoMaterialRepository;

    @Transactional
    public CriarMaterialResponse criarMaterial(CriarMaterialRequest request) {
        validarNomeDisponivel(request.nome());
        MaterialEntity material = MaterialMapper.converteParaEntidade(request);
        materialRepository.save(material);
        return MaterialMapper.converterParaResposta(material);
    }

    @Transactional(readOnly = true)
    public MaterialResumoResponse buscarMaterialPorId(Long id) {
        return resumir(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<MaterialResumoResponse> listarTodos(Pageable pageable) {
        return materialRepository.findAll(pageable).map(this::resumir);
    }

    @Transactional
    public MaterialResumoResponse atualizarMaterial(Long id, AtualizarMaterialRequest request) {
        MaterialEntity material = buscarEntidadePorId(id);
        if (!material.getNome().equalsIgnoreCase(request.nome().trim())) {
            validarNomeDisponivel(request.nome());
        }
        material.alterarDados(request.nome(), request.unidade(), request.estoqueMinimo());
        return resumir(material);
    }

    @Transactional
    public MaterialResumoResponse reporEstoque(Long id, ReporEstoqueRequest request) {
        MaterialEntity material = buscarEntidadePorId(id);
        material.reporEstoque(request.quantidade());
        return resumir(material);
    }

    @Transactional
    public MaterialResumoResponse corrigirEstoque(Long id, CorrigirEstoqueRequest request) {
        MaterialEntity material = buscarEntidadePorId(id);
        material.corrigirEstoque(request.novaQuantidade());
        return resumir(material);
    }

    @Transactional
    public void ativarMaterial(Long id) {
        buscarEntidadePorId(id).ativar();
    }

    @Transactional
    public void inativarMaterial(Long id) {
        buscarEntidadePorId(id).inativar();
    }

    /** Material usado em algum pedido não pode ser excluído: deve ser inativado. */
    @Transactional
    public void excluirMaterial(Long id) {
        MaterialEntity material = buscarEntidadePorId(id);
        if (pedidoMaterialRepository.existsByMaterialId(id)) {
            throw new RegraNegocioException("O material é usado em pedidos e não pode ser excluído. Inative-o.");
        }
        materialRepository.delete(material);
    }

    @Transactional(readOnly = true)
    public MaterialEntity buscarEntidadePorId(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Material", id));
    }

    private MaterialResumoResponse resumir(MaterialEntity material) {
        BigDecimal reservado = pedidoMaterialRepository.somarReservado(material.getId()).orElse(BigDecimal.ZERO);
        return MaterialMapper.paraResumoResposta(material, reservado);
    }

    private void validarNomeDisponivel(String nome) {
        if (materialRepository.existsByNomeIgnoreCase(nome.trim())) {
            throw new RegraNegocioException("Já existe um material cadastrado com o nome '" + nome.trim() + "'.");
        }
    }
}
