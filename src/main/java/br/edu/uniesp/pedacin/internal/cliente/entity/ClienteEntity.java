package br.edu.uniesp.pedacin.internal.cliente.entity;

import br.edu.uniesp.pedacin.internal.pedido.entity.PedidoEntity;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
@Getter
@Table(name = "clientes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ClienteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String nome;

    @Column(length = 20)
    private String telefone;

    @Column(length = 150)
    private String email;

    @Column(length = 500)
    private String notas;

    @Column(nullable = false)
    private boolean ativo = true;

    @Getter(AccessLevel.NONE)
    @OneToMany(mappedBy = "cliente")
    private List<PedidoEntity> pedidos = new ArrayList<>();

    public ClienteEntity(String nome, String telefone, String email, String notas) {
        this.nome = normalizarNome(nome);
        this.telefone = normalizar(telefone);
        this.email = normalizar(email);
        this.notas = normalizar(notas);
    }

    public void alterarDados(String nome, String telefone, String email, String notas) {
        this.nome = normalizarNome(nome);
        this.telefone = normalizar(telefone);
        this.email = normalizar(email);
        this.notas = normalizar(notas);
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    public void adicionarPedido(PedidoEntity pedido) {
        if (!this.ativo) {
            throw new RegraNegocioException("Não é permitido abrir pedido para um cliente inativo.");
        }
        this.pedidos.add(pedido);
    }

    public void removerPedido(PedidoEntity pedido) {
        this.pedidos.remove(pedido);
    }

    public List<PedidoEntity> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    private static String normalizarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome do cliente é obrigatório.");
        }
        return nome.trim();
    }

    private static String normalizar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
