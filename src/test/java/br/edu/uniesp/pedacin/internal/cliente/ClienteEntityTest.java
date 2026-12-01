package br.edu.uniesp.pedacin.internal.cliente;

import br.edu.uniesp.pedacin.internal.cliente.entity.ClienteEntity;
import br.edu.uniesp.pedacin.shared.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClienteEntityTest {

    @Test
    void nomeEObrigatorio() {
        assertThatThrownBy(() -> new ClienteEntity("  ", null, null, null))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("nome do cliente");
    }

    @Test
    void removeEspacosEConverteTextoEmBrancoParaNulo() {
        ClienteEntity cliente = new ClienteEntity("  Maria Silva ", " ", "maria@email.com", "");

        assertThat(cliente.getNome()).isEqualTo("Maria Silva");
        assertThat(cliente.getTelefone() == null).isTrue();
        assertThat(cliente.getNotas() == null).isTrue();
        assertThat(cliente.getEmail()).isEqualTo("maria@email.com");
    }

    @Test
    void novoClienteNasceAtivoEPodeSerInativadoEAtivado() {
        ClienteEntity cliente = new ClienteEntity("Ana", null, null, null);
        assertThat(cliente.isAtivo()).isTrue();

        cliente.inativar();
        assertThat(cliente.isAtivo()).isFalse();

        cliente.ativar();
        assertThat(cliente.isAtivo()).isTrue();
    }

    @Test
    void alterarDadosAtualizaOsCampos() {
        ClienteEntity cliente = new ClienteEntity("Ana", null, null, null);

        cliente.alterarDados("Ana Souza", "83999999999", "ana@email.com", "Prefere WhatsApp");

        assertThat(cliente.getNome()).isEqualTo("Ana Souza");
        assertThat(cliente.getTelefone()).isEqualTo("83999999999");
        assertThat(cliente.getNotas()).isEqualTo("Prefere WhatsApp");
    }
}
