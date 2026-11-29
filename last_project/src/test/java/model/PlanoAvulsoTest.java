package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlanoAvulsoTest {

    @Test
    @DisplayName("AVU-01 - mensalidade avulsa igual a zero")
    void AVU_01_mensalidadeAvulsaIgualAZero() {
        PlanoAvulso plano = new PlanoAvulso();

        assertEquals(0.0, plano.calcularMensalidade(), 0.001);
    }

    @Test
    @DisplayName("AVU-02 - calcular viagem com bicicleta mecanica")
    void AVU_02_calcularViagemComBicicletaMecanica() {
        PlanoAvulso plano = new PlanoAvulso();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 10L);

        assertEquals(2.50, valor, 0.001);
    }

    @Test
    @DisplayName("AVU-03 - cobrar apenas desbloqueio com zero minutos")
    void AVU_03_cobrarApenasDesbloqueioComZeroMinutos() {
        PlanoAvulso plano = new PlanoAvulso();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 0L);

        assertEquals(1.00, valor, 0.001);
    }

    @Test
    @DisplayName("AVU-08 - calcular exemplo da Carla")
    void AVU_08_calcularExemploDaCarla() {
        PlanoAvulso plano = new PlanoAvulso();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 12L);

        assertEquals(2.80, valor, 0.001);
    }

    @Test
    @DisplayName("AVU-04 - aceitar nome e valor validos no plano base")
    void AVU_04_aceitarNomeEValorValidosNoPlanoBase() {
        PlanoTeste plano = new PlanoTeste("Personalizado", 12.50);

        assertEquals(12.50, plano.calcularMensalidade(), 0.001);
    }

    @Test
    @DisplayName("AVU-05 - rejeitar nome nulo no plano base")
    void AVU_05_rejeitarNomeNuloNoPlanoBase() {
        assertThrows(IllegalArgumentException.class, () -> new PlanoTeste(null, 10.00));
    }

    @Test
    @DisplayName("AVU-06 - rejeitar nome em branco no plano base")
    void AVU_06_rejeitarNomeEmBrancoNoPlanoBase() {
        assertThrows(IllegalArgumentException.class, () -> new PlanoTeste("  ", 10.00));
    }

    @Test
    @DisplayName("AVU-07 - rejeitar valor negativo no plano base")
    void AVU_07_rejeitarValorNegativoNoPlanoBase() {
        assertThrows(IllegalArgumentException.class, () -> new PlanoTeste("Personalizado", -0.01));
    }

    private static class PlanoTeste extends Plano {
        PlanoTeste(String nome, double valor) {
            super(nome, valor);
        }

        @Override
        public double calcularViagem(Veiculo veiculo, Long minutos) {
            return 0.0;
        }
    }
}
