package br.edu.uniesp.pedacin.internal.material;

import br.edu.uniesp.pedacin.internal.material.entity.MaterialEntity;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MaterialEntityTest {

    private MaterialEntity papel(String estoque, String minimo) {
        return new MaterialEntity("Papel fotográfico", "folha", new BigDecimal(estoque), new BigDecimal(minimo));
    }

    @Test
    void nomeEObrigatorio() {
        assertThatThrownBy(() -> new MaterialEntity(" ", "un", BigDecimal.ONE, BigDecimal.ZERO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("nome do material");
    }

    @Test
    void naoPermiteEstoqueInicialNegativo() {
        assertThatThrownBy(() -> new MaterialEntity("Papel", "un", new BigDecimal("-1"), BigDecimal.ZERO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("negativo");
    }

    @Test
    void unidadePadraoEUn() {
        MaterialEntity material = new MaterialEntity("Cola", null, BigDecimal.TEN, BigDecimal.ZERO);

        assertThat(material.getUnidade()).isEqualTo("un");
    }

    @Test
    void debitarReduzOEstoque() {
        MaterialEntity material = papel("10", "0");

        material.debitarEstoque(new BigDecimal("4"));

        assertThat(material.getQuantidadeEstoque()).isEqualByComparingTo("6");
    }

    @Test
    void debitarMaisQueOEstoqueEBloqueado() {
        MaterialEntity material = papel("3", "0");

        assertThatThrownBy(() -> material.debitarEstoque(new BigDecimal("4")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Estoque insuficiente");
        assertThat(material.getQuantidadeEstoque()).isEqualByComparingTo("3");
    }

    @Test
    void reporSomaNoEstoqueEExigeQuantidadePositiva() {
        MaterialEntity material = papel("3", "0");

        material.reporEstoque(new BigDecimal("7"));
        assertThat(material.getQuantidadeEstoque()).isEqualByComparingTo("10");

        assertThatThrownBy(() -> material.reporEstoque(BigDecimal.ZERO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    void corrigirEstoqueNaoAceitaValorNegativo() {
        MaterialEntity material = papel("3", "0");

        assertThatThrownBy(() -> material.corrigirEstoque(new BigDecimal("-2")))
                .isInstanceOf(RegraNegocioException.class);

        material.corrigirEstoque(new BigDecimal("12"));
        assertThat(material.getQuantidadeEstoque()).isEqualByComparingTo("12");
    }

    @Test
    void identificaEstoqueAbaixoDoMinimo() {
        assertThat(papel("2", "5").isAbaixoDoMinimo()).isTrue();
        assertThat(papel("5", "5").isAbaixoDoMinimo()).isTrue();
        assertThat(papel("6", "5").isAbaixoDoMinimo()).isFalse();
        assertThat(papel("0", "0").isAbaixoDoMinimo()).isFalse();
    }

    @Test
    void disponivelDescontaOQueEstaReservado() {
        MaterialEntity material = papel("10", "0");

        assertThat(material.calcularDisponivel(new BigDecimal("4"))).isEqualByComparingTo("6");
        assertThat(material.calcularDisponivel(new BigDecimal("12"))).isEqualByComparingTo("-2");
    }
}
