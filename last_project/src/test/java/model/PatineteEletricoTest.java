package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PatineteEletricoTest {

    @Test
    @DisplayName("PAT-01 - retornar taxa de desbloqueio")
    void PAT_01_retornarTaxaDeDesbloqueio() {
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        assertEquals(3.00, patinete.taxaDesbloqueio(), 0.001);
    }

    @Test
    @DisplayName("PAT-02 - retornar valor por minuto")
    void PAT_02_retornarValorPorMinuto() {
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        assertEquals(0.40, patinete.valorMinuto(), 0.001);
    }

    @Test
    @DisplayName("PAT-03 - retornar consumo de bateria por minuto")
    void PAT_03_retornarConsumoPorMinuto() {
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        assertEquals(2, patinete.consumoPorMinuto());
    }

    @Test
    @DisplayName("PAT-04 - nao aceitar desconto")
    void PAT_04_naoAceitarDesconto() {
        PatineteEletrico patinete = new PatineteEletrico("Urbano");

        assertFalse(patinete.aceitaDesconto());
    }
}
