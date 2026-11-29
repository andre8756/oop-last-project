package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanoUniversitarioTest {

    @Test
    @DisplayName("UNI-01 - retornar mensalidade universitaria")
    void UNI_01_retornarMensalidadeUniversitaria() {
        PlanoUniversitario plano = new PlanoUniversitario();

        assertEquals(25.00, plano.calcularMensalidade(), 0.001);
    }

    @Test
    @DisplayName("UNI-02 - aplicar desconto a veiculo elegivel")
    void UNI_02_aplicarDescontoAVeiculoElegivel() {
        PlanoUniversitario plano = new PlanoUniversitario();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 10L);

        assertEquals(1.25, valor, 0.001);
    }

    @Test
    @DisplayName("UNI-03 - nao aplicar desconto a veiculo nao elegivel")
    void UNI_03_naoAplicarDescontoAVeiculoNaoElegivel() {
        PlanoUniversitario plano = new PlanoUniversitario();
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        double valor = plano.calcularViagem(patinete, 10L);

        assertEquals(7.00, valor, 0.001);
    }

    @Test
    @DisplayName("UNI-04 - aplicar desconto somente a taxa no uso de zero minutos")
    void UNI_04_aplicarDescontoATaxaComZeroMinutos() {
        PlanoUniversitario plano = new PlanoUniversitario();
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        double valor = plano.calcularViagem(bicicleta, 0L);

        assertEquals(0.50, valor, 0.001);
    }

    @Test
    @DisplayName("UNI-05 - calcular exemplo da Ana")
    void UNI_05_calcularExemploDaAna() {
        PlanoUniversitario plano = new PlanoUniversitario();
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        double valor = plano.calcularViagem(bicicleta, 25L);

        assertEquals(4.75, valor, 0.001);
    }

    @Test
    @DisplayName("UNI-06 - calcular exemplo do Diego")
    void UNI_06_calcularExemploDoDiego() {
        PlanoUniversitario plano = new PlanoUniversitario();
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        double valor = plano.calcularViagem(patinete, 10L);

        assertEquals(7.00, valor, 0.001);
    }
}
