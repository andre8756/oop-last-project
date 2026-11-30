package model;

import model.Exceptions.VeiculoIndisponivelException;
import model.Enums.StatusVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VeiculoTest {

    @Test
    @DisplayName("VEI-01 - criar veiculo disponivel")
    void VEI_01_criarVeiculoDisponivel() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        assertEquals("Urbana", veiculo.getModelo());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-02 - rejeitar modelo nulo")
    void VEI_02_rejeitarModeloNulo() {
        assertThrows(IllegalArgumentException.class, () -> new BicicletaMecanica(null));
    }

    @Test
    @DisplayName("VEI-03 - rejeitar modelo em branco")
    void VEI_03_rejeitarModeloEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new BicicletaMecanica("   "));
    }

    @Test
    @DisplayName("VEI-04 - aceitar desconto por padrao")
    void VEI_04_aceitarDescontoPorPadrao() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        assertTrue(veiculo.aceitaDesconto());
    }

    @Test
    @DisplayName("VEI-05 - enviar veiculo disponivel para manutencao")
    void VEI_05_enviarVeiculoDisponivelParaManutencao() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        veiculo.enviarManutencao();

        assertEquals(StatusVeiculo.EM_MANUTENCAO, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-06 - rejeitar manutencao durante uso")
    void VEI_06_rejeitarManutencaoDuranteUso() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        veiculo.utilizarVeiculo();

        assertThrows(VeiculoIndisponivelException.class, veiculo::enviarManutencao);
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-07 - disponibilizar veiculo em manutencao")
    void VEI_07_disponibilizarVeiculoEmManutencao() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        veiculo.enviarManutencao();

        veiculo.disponibilizarVeiculo();

        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-08 - utilizar veiculo disponivel")
    void VEI_08_utilizarVeiculoDisponivel() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        veiculo.utilizarVeiculo();

        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-09 - rejeitar utilizacao durante manutencao")
    void VEI_09_rejeitarUtilizacaoDuranteManutencao() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        veiculo.enviarManutencao();

        assertThrows(VeiculoIndisponivelException.class, veiculo::utilizarVeiculo);
        assertEquals(StatusVeiculo.EM_MANUTENCAO, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-10 - consumo de energia nao altera estado mecanico")
    void VEI_10_consumoDeEnergiaNaoAlteraEstadoMecanico() {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        veiculo.consumirEnergia(15);

        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("VEI-11 - atualizar contador nao reduz valor atual")
    void VEI_11_atualizarContadorNaoReduzValorAtual() {
        int contadorAtual = Veiculo.getContadorVeiculo();

        Veiculo.atualizarContador(contadorAtual - 1);

        assertEquals(contadorAtual, Veiculo.getContadorVeiculo());
    }
}
