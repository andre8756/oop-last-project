package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OperacaoTest {

    @Test
    @DisplayName("OPE-01 - criar operacao de entrada")
    void OPE_01_criarOperacaoDeEntrada() {
        Operacao operacao = new Operacao(25.50, true, 40.50);

        assertNotNull(operacao.getId());
        assertNotNull(operacao.getData());
        assertEquals(25.50, operacao.getValor(), 0.001);
        assertTrue(operacao.isEntrada());
        assertEquals(40.50, operacao.getSaldoApos(), 0.001);
    }

    @Test
    @DisplayName("OPE-02 - criar operacao de saida")
    void OPE_02_criarOperacaoDeSaida() {
        Operacao operacao = new Operacao(10.00, false, 15.00);

        assertNotNull(operacao.getId());
        assertNotNull(operacao.getData());
        assertEquals(10.00, operacao.getValor(), 0.001);
        assertFalse(operacao.isEntrada());
        assertEquals(15.00, operacao.getSaldoApos(), 0.001);
    }

    @Test
    @DisplayName("OPE-03 - rejeitar valor zero")
    void OPE_03_rejeitarValorZero() {
        assertThrows(IllegalArgumentException.class, () -> new Operacao(0.00, true, 10.00));
    }

    @Test
    @DisplayName("OPE-04 - rejeitar valor negativo")
    void OPE_04_rejeitarValorNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Operacao(-0.01, false, 10.00));
    }
}
