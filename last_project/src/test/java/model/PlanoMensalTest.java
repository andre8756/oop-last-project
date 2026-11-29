package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanoMensalTest {

    @Test
    @DisplayName("MEN-01 - retornar mensalidade mensal")
    void MEN_01_retornarMensalidadeMensal() {
        PlanoMensal plano = new PlanoMensal();

        assertEquals(40.00, plano.calcularMensalidade(), 0.001);
    }

    @Test
    @DisplayName("MEN-02 - nao cobrar viagem abaixo dos quinze minutos gratuitos")
    void MEN_02_naoCobrarAbaixoDosQuinzeMinutosGratuitos() {
        PlanoMensal plano = new PlanoMensal();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 14L);

        assertEquals(0.00, valor, 0.001);
    }

    @Test
    @DisplayName("MEN-03 - nao cobrar viagem no limite gratuito")
    void MEN_03_naoCobrarNoLimiteGratuito() {
        PlanoMensal plano = new PlanoMensal();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 15L);

        assertEquals(0.00, valor, 0.001);
    }

    @Test
    @DisplayName("MEN-04 - cobrar minutos acima do limite gratuito")
    void MEN_04_cobrarMinutosAcimaDoLimiteGratuito() {
        PlanoMensal plano = new PlanoMensal();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 16L);

        assertEquals(0.15, valor, 0.001);
    }

    @Test
    @DisplayName("MEN-05 - calcular exemplo do Bruno")
    void MEN_05_calcularExemploDoBruno() {
        PlanoMensal plano = new PlanoMensal();
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        double valor = plano.calcularViagem(patinete, 20L);

        assertEquals(2.00, valor, 0.001);
    }

    @Test
    @DisplayName("MEN-06 - calcular exemplo da Eva")
    void MEN_06_calcularExemploDaEva() {
        PlanoMensal plano = new PlanoMensal();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 10L);

        assertEquals(0.00, valor, 0.001);
    }
}
