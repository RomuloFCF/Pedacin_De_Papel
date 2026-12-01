package br.edu.uniesp.pedacin.internal.pedido.entity;

import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Entidade associativa do relacionamento N:N entre Pedido e Material.
 * Guarda a quantidade necessária e se ela já foi retirada do estoque (baixado).
 * Só o agregado PedidoEntity cria e movimenta estes itens.
 */
@Entity
@Getter
@Table(name = "pedido_materiais")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PedidoMaterialEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private MaterialEntity material;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantidade;

    @Column(nullable = false)
    private boolean baixado = false;

    PedidoMaterialEntity(PedidoEntity pedido, MaterialEntity material, BigDecimal quantidade) {
        if (material == null) {
            throw new RegraNegocioException("O material do item é obrigatório.");
        }
        if (!material.isAtivo()) {
            throw new RegraNegocioException("O material '" + material.getNome() + "' está inativo.");
        }
        if (quantidade == null || quantidade.signum() <= 0) {
            throw new RegraNegocioException("A quantidade do material deve ser maior que zero.");
        }
        this.pedido = pedido;
        this.material = material;
        this.quantidade = quantidade;
    }

    void baixarDoEstoque() {
        if (!this.baixado) {
            this.material.debitarEstoque(this.quantidade);
            this.baixado = true;
        }
    }

    void devolverAoEstoque() {
        if (this.baixado) {
            this.material.reporEstoque(this.quantidade);
            this.baixado = false;
        }
    }
}
