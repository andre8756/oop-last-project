package model;

import model.Exceptions.EstacaoSemVagasException;
import model.Enums.StatusVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstacaoTest {

    @Test
    @DisplayName("EST-01 - criar estacao e formatar endereco")
    void EST_01_criarEstacaoEFormatarEndereco() {
        Estacao estacao = novaEstacao(1);

        assertEquals("12345678", estacao.getCep());
        assertEquals("SC", estacao.getEstado());
        assertEquals("Rua A, 10 - Centro, Cidade/SC - CEP 12345-678", estacao.getEndereco());
    }

    @Test
    @DisplayName("EST-02 - rejeitar nome em branco")
    void EST_02_rejeitarNomeEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao(" ", 1, "12345678", "Rua A", "10", "Centro", "Cidade", "SC"));
    }

    @Test
    @DisplayName("EST-03 - rejeitar quantidade de vagas zero")
    void EST_03_rejeitarQuantidadeDeVagasZero() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 0, "12345678", "Rua A", "10", "Centro", "Cidade", "SC"));
    }

    @Test
    @DisplayName("EST-04 - rejeitar CEP invalido")
    void EST_04_rejeitarCepInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "1234", "Rua A", "10", "Centro", "Cidade", "SC"));
    }

    @Test
    @DisplayName("EST-05 - rejeitar rua em branco")
    void EST_05_rejeitarRuaEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "12345678", " ", "10", "Centro", "Cidade", "SC"));
    }

    @Test
    @DisplayName("EST-06 - rejeitar numero em branco")
    void EST_06_rejeitarNumeroEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "12345678", "Rua A", " ", "Centro", "Cidade", "SC"));
    }

    @Test
    @DisplayName("EST-07 - rejeitar bairro em branco")
    void EST_07_rejeitarBairroEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "12345678", "Rua A", "10", " ", "Cidade", "SC"));
    }

    @Test
    @DisplayName("EST-08 - rejeitar cidade em branco")
    void EST_08_rejeitarCidadeEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "12345678", "Rua A", "10", "Centro", " ", "SC"));
    }

    @Test
    @DisplayName("EST-09 - rejeitar estado em branco")
    void EST_09_rejeitarEstadoEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "12345678", "Rua A", "10", "Centro", "Cidade", " "));
    }

    @Test
    @DisplayName("EST-10 - rejeitar estado fora do formato de sigla")
    void EST_10_rejeitarEstadoForaDoFormatoDeSigla() {
        assertThrows(IllegalArgumentException.class,
                () -> new Estacao("Central", 1, "12345678", "Rua A", "10", "Centro", "Cidade", "Santa Catarina"));
    }

    @Test
    @DisplayName("EST-11 - estacionar veiculo e disponibiliza-lo")
    void EST_11_estacionarVeiculoEDisponibilizaLo() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        veiculo.enviarManutencao();

        boolean estacionado = estacao.estacionarVeiculo(veiculo);

        assertTrue(estacionado);
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
        assertEquals(1, estacao.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("EST-12 - rejeitar veiculo nulo")
    void EST_12_rejeitarVeiculoNulo() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class, () -> estacao.estacionarVeiculo(null));
    }

    @Test
    @DisplayName("EST-13 - rejeitar estacionamento quando nao ha vagas")
    void EST_13_rejeitarEstacionamentoQuandoNaoHaVagas() {
        Estacao estacao = novaEstacao(1);
        estacao.estacionarVeiculo(new BicicletaMecanica("Urbana"));

        assertThrows(EstacaoSemVagasException.class,
                () -> estacao.estacionarVeiculo(new BicicletaMecanica("Urbana 2")));
        assertEquals(1, estacao.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("EST-14 - nao estacionar veiculo duplicado")
    void EST_14_naoEstacionarVeiculoDuplicado() {
        Estacao estacao = novaEstacao(2);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        assertFalse(estacao.estacionarVeiculo(veiculo));
        assertEquals(1, estacao.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("EST-15 - procurar veiculo pelo codigo")
    void EST_15_procurarVeiculoPeloCodigo() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        assertSame(veiculo, estacao.procurarVeiculo(veiculo.getCodigo()));
    }

    @Test
    @DisplayName("EST-16 - retornar nulo ao procurar codigo inexistente")
    void EST_16_retornarNuloAoProcurarCodigoInexistente() {
        Estacao estacao = novaEstacao(1);

        assertNull(estacao.procurarVeiculo(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("EST-17 - remover veiculo e iniciar utilizacao")
    void EST_17_removerVeiculoEIniciarUtilizacao() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        boolean removido = estacao.removerVeiculo(veiculo);

        assertTrue(removido);
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
        assertEquals(0, estacao.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("EST-18 - rejeitar remocao de veiculo nulo")
    void EST_18_rejeitarRemocaoDeVeiculoNulo() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class, () -> estacao.removerVeiculo((Veiculo) null));
    }

    @Test
    @DisplayName("EST-19 - rejeitar remocao de veiculo ausente")
    void EST_19_rejeitarRemocaoDeVeiculoAusente() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class,
                () -> estacao.removerVeiculo(new BicicletaMecanica("Urbana")));
    }

    @Test
    @DisplayName("EST-20 - remover veiculo pelo codigo")
    void EST_20_removerVeiculoPeloCodigo() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        assertTrue(estacao.removerVeiculo(veiculo.getCodigo()));
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
    }

    @Test
    @DisplayName("EST-21 - rejeitar remocao de codigo inexistente")
    void EST_21_rejeitarRemocaoDeCodigoInexistente() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class, () -> estacao.removerVeiculo(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("EST-22 - identificar veiculo estacionado")
    void EST_22_identificarVeiculoEstacionado() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        assertTrue(estacao.possuiVeiculo(veiculo.getCodigo()));
        assertFalse(estacao.possuiVeiculo(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("EST-23 - verificar disponibilidade de vagas")
    void EST_23_verificarDisponibilidadeDeVagas() {
        Estacao estacao = novaEstacao(1);

        assertTrue(estacao.possuiVagaDisponivel());
        estacao.estacionarVeiculo(new BicicletaMecanica("Urbana"));
        assertFalse(estacao.possuiVagaDisponivel());
    }

    @Test
    @DisplayName("EST-24 - contar veiculos estacionados")
    void EST_24_contarVeiculosEstacionados() {
        Estacao estacao = novaEstacao(2);

        assertEquals(0, estacao.getQuantidadeVeiculos());
        estacao.estacionarVeiculo(new BicicletaMecanica("Urbana"));
        assertEquals(1, estacao.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("EST-25 - nao reduzir contador de estacoes")
    void EST_25_naoReduzirContadorDeEstacoes() {
        int contadorAtual = Estacao.getContadorEstacao();

        Estacao.atualizarContador(contadorAtual - 1);

        assertEquals(contadorAtual, Estacao.getContadorEstacao());
    }

    @Test
    @DisplayName("EST-26 - desativar veiculo sem alterar seu status")
    void EST_26_desativarVeiculoSemAlterarSeuStatus() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        assertTrue(estacao.desativarVeiculo(veiculo));
        assertEquals(0, estacao.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("EST-27 - desativar veiculo pelo codigo")
    void EST_27_desativarVeiculoPeloCodigo() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        assertTrue(estacao.desativarVeiculo(veiculo.getCodigo()));
        assertEquals(0, estacao.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("EST-28 - proteger frota interna da estacao")
    void EST_28_protegerFrotaInternaDaEstacao() {
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);

        estacao.getFrota().clear();

        assertEquals(1, estacao.getQuantidadeVeiculos());
        assertTrue(estacao.possuiVeiculo(veiculo.getCodigo()));
    }

    @Test
    @DisplayName("EST-29 - rejeitar desativacao de veiculo nulo")
    void EST_29_rejeitarDesativacaoDeVeiculoNulo() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class, () -> estacao.desativarVeiculo((Veiculo) null));
    }

    @Test
    @DisplayName("EST-30 - rejeitar desativacao de veiculo ausente")
    void EST_30_rejeitarDesativacaoDeVeiculoAusente() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class,
                () -> estacao.desativarVeiculo(new BicicletaMecanica("Urbana")));
    }

    @Test
    @DisplayName("EST-31 - rejeitar desativacao por codigo ausente")
    void EST_31_rejeitarDesativacaoPorCodigoAusente() {
        Estacao estacao = novaEstacao(1);

        assertThrows(IllegalArgumentException.class,
                () -> estacao.desativarVeiculo(Integer.MAX_VALUE));
    }

    private static Estacao novaEstacao(int quantidadeVagas) {
        return new Estacao("Central", quantidadeVagas, "12345-678",
                "Rua A", "10", "Centro", "Cidade", " sc ");
    }
}
