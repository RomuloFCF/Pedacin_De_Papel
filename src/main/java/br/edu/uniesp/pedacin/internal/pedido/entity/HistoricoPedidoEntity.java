package br.edu.uniesp.pedacin.internal.pedido.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@Table(name = "historico_pedido")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HistoricoPedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;

    @Column(nullable = false, length = 30)
    private String campo;

    @Column(name = "valor_antigo", length = 1000)
    private String valorAntigo;

    @Column(name = "valor_novo", length = 1000)
    private String valorNovo;

    @Column(nullable = false, length = 150)
    private String responsavel;

    @Column(name = "data_alteracao", nullable = false, updatable = false)
    private LocalDateTime dataAlteracao;

    public HistoricoPedidoEntity(PedidoEntity pedido, String campo, String valorAntigo,
                                 String valorNovo, String responsavel) {
        this.pedido = pedido;
        this.campo = campo;
        this.valorAntigo = valorAntigo;
        this.valorNovo = valorNovo;
        this.responsavel = responsavel;
        this.dataAlteracao = LocalDateTime.now();
    }
}
