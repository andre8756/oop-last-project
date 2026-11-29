package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BicicletaMecanicaTest {

    @Test
    @DisplayName("BMC-01 - retornar taxa de desbloqueio")
    void BMC_01_retornarTaxaDeDesbloqueio() {
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");
        assertEquals(1.00, bicicleta.taxaDesbloqueio(), 0.001);
    }

    @Test
    @DisplayName("BMC-02 - retornar valor por minuto")
    void BMC_02_retornarValorPorMinuto() {
        BicicletaMecanica bicicleta = new BicicletaMecanica("Urbana");

        assertEquals(0.15, bicicleta.valorMinuto(), 0.001);
    }
}
