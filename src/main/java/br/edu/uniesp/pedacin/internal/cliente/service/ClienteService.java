package br.edu.uniesp.pedacin.internal.cliente.service;

import br.edu.uniesp.pedacin.internal.cliente.dto.AtualizarClienteRequest;
import br.edu.uniesp.pedacin.internal.cliente.dto.ClienteResumoResponse;
import br.edu.uniesp.pedacin.internal.cliente.dto.CriarClienteRequest;
import br.edu.uniesp.pedacin.internal.cliente.dto.CriarClienteResponse;
import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.pedacin.internal.cliente.mapper.ClienteMapper;
import br.edu.uniesp.pedacin.internal.cliente.repository.ClienteRepository;
import br.edu.uniesp.pedacin.internal.pedido.repository.PedidoRepository;
import br.edu.uniesp.pedacin.shared.exception.RecursoNaoEncontradoException;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    @Transactional
    public CriarClienteResponse criarCliente(CriarClienteRequest request) {
        validarNomeDisponivel(request.nome());
        ClienteEntity cliente = ClienteMapper.converteParaEntidade(request);
        clienteRepository.save(cliente);
        return ClienteMapper.converterParaResposta(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteResumoResponse buscarClientePorId(Long id) {
        return ClienteMapper.paraResumoResposta(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<ClienteResumoResponse> listarTodos(Pageable pageable) {
        return clienteRepository.findAll(pageable).map(ClienteMapper::paraResumoResposta);
    }

    @Transactional
    public ClienteResumoResponse atualizarCliente(Long id, AtualizarClienteRequest request) {
        ClienteEntity cliente = buscarEntidadePorId(id);
        if (!cliente.getNome().equalsIgnoreCase(request.nome().trim())) {
            validarNomeDisponivel(request.nome());
        }
        cliente.alterarDados(request.nome(), request.telefone(), request.email(), request.notas());
        return ClienteMapper.paraResumoResposta(cliente);
    }

    @Transactional
    public void inativarCliente(Long id) {
        buscarEntidadePorId(id).inativar();
    }

    @Transactional
    public void ativarCliente(Long id) {
        buscarEntidadePorId(id).ativar();
    }

    /** Cliente com pedidos não pode ser excluído (o histórico é preservado): deve ser inativado. */
    @Transactional
    public void excluirCliente(Long id) {
        ClienteEntity cliente = buscarEntidadePorId(id);
        if (pedidoRepository.existsByClienteId(id)) {
            throw new RegraNegocioException("O cliente possui pedidos e não pode ser excluído. Inative-o.");
        }
        clienteRepository.delete(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteEntity buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private void validarNomeDisponivel(String nome) {
        if (clienteRepository.existsByNomeIgnoreCase(nome.trim())) {
            throw new RegraNegocioException("Já existe um cliente cadastrado com o nome '" + nome.trim() + "'.");
        }
    }
}
