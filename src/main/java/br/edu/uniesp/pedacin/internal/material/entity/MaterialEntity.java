package br.edu.uniesp.pedacin.internal.material.entity;

import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import br.edu.uniesp.pedacin.shared.util.FormatadorUtil;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@Table(name = "materiais")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150, unique = true)
    private String nome;

    @Column(nullable = false, length = 20)
    private String unidade;

    @Column(name = "quantidade_estoque", nullable = false, precision = 12, scale = 2)
    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;

    @Column(name = "estoque_minimo", nullable = false, precision = 12, scale = 2)
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean ativo = true;

    public MaterialEntity(String nome, String unidade, BigDecimal quantidadeEstoque, BigDecimal estoqueMinimo) {
        this.nome = normalizarNome(nome);
        this.unidade = normalizarUnidade(unidade);
        this.quantidadeEstoque = naoNegativo(quantidadeEstoque, "A quantidade em estoque");
        this.estoqueMinimo = naoNegativo(estoqueMinimo, "O estoque mínimo");
    }

    public void alterarDados(String nome, String unidade, BigDecimal estoqueMinimo) {
        this.nome = normalizarNome(nome);
        this.unidade = normalizarUnidade(unidade);
        this.estoqueMinimo = naoNegativo(estoqueMinimo, "O estoque mínimo");
    }

    /** Saída de material para a produção. Não permite estoque negativo. */
    public void debitarEstoque(BigDecimal quantidade) {
        validarQuantidadePositiva(quantidade, "débito");
        if (this.quantidadeEstoque.compareTo(quantidade) < 0) {
            throw new RegraNegocioException("Estoque insuficiente para o material '" + this.nome
                    + "'. Disponível: " + FormatadorUtil.quantidade(this.quantidadeEstoque) + " " + this.unidade + ".");
        }
        this.quantidadeEstoque = this.quantidadeEstoque.subtract(quantidade);
    }

    /** Entrada de material (compra ou devolução ao estoque). */
    public void reporEstoque(BigDecimal quantidade) {
        validarQuantidadePositiva(quantidade, "reposição");
        this.quantidadeEstoque = this.quantidadeEstoque.add(quantidade);
    }

    /** Correção manual da contagem (inventário). */
    public void corrigirEstoque(BigDecimal novaQuantidade) {
        this.quantidadeEstoque = naoNegativo(novaQuantidade, "A quantidade em estoque");
    }

    /** Quantidade livre: o que está em estoque menos o que já está reservado por pedidos que ainda não iniciaram. */
    public BigDecimal calcularDisponivel(BigDecimal reservado) {
        return this.quantidadeEstoque.subtract(reservado == null ? BigDecimal.ZERO : reservado);
    }

    public boolean isAbaixoDoMinimo() {
        return this.estoqueMinimo.signum() > 0 && this.quantidadeEstoque.compareTo(this.estoqueMinimo) <= 0;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void inativar() {
        this.ativo = false;
    }

    private static void validarQuantidadePositiva(BigDecimal quantidade, String operacao) {
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade para " + operacao + " deve ser maior que zero.");
        }
    }

    private static BigDecimal naoNegativo(BigDecimal valor, String campo) {
        BigDecimal resultado = valor == null ? BigDecimal.ZERO : valor;
        if (resultado.signum() < 0) {
            throw new RegraNegocioException(campo + " não pode ser negativo.");
        }
        return resultado;
    }

    private static String normalizarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome do material é obrigatório.");
        }
        return nome.trim();
    }

    private static String normalizarUnidade(String unidade) {
        return unidade == null || unidade.isBlank() ? "un" : unidade.trim();
    }
}
