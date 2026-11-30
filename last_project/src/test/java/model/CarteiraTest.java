package model;

import model.Exceptions.SaldoInsuficienteException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarteiraTest {

    @Test
    @DisplayName("CAR-01 - criar carteira com saldo zero")
    void CAR_01_criarCarteiraComSaldoZero() {
        Carteira carteira = new Carteira();

        assertEquals(0.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-02 - aceitar saldo inicial zero")
    void CAR_02_aceitarSaldoInicialZero() {
        Carteira carteira = new Carteira(0.00);

        assertEquals(0.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-03 - aceitar saldo inicial positivo")
    void CAR_03_aceitarSaldoInicialPositivo() {
        Carteira carteira = new Carteira(25.50);

        assertEquals(25.50, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-04 - rejeitar saldo inicial negativo")
    void CAR_04_rejeitarSaldoInicialNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Carteira(-0.01));
    }

    @Test
    @DisplayName("CAR-05 - recarregar saldo")
    void CAR_05_recarregarSaldo() {
        Carteira carteira = new Carteira(10.00);

        boolean recarregada = carteira.recarregar(5.50);

        assertTrue(recarregada);
        assertEquals(15.50, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-06 - rejeitar recarga zero")
    void CAR_06_rejeitarRecargaZero() {
        Carteira carteira = new Carteira(10.00);

        assertThrows(IllegalArgumentException.class, () -> carteira.recarregar(0.00));
        assertEquals(10.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-07 - rejeitar recarga negativa")
    void CAR_07_rejeitarRecargaNegativa() {
        Carteira carteira = new Carteira(10.00);

        assertThrows(IllegalArgumentException.class, () -> carteira.recarregar(-1.00));
        assertEquals(10.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-08 - debitar saldo")
    void CAR_08_debitarSaldo() {
        Carteira carteira = new Carteira(10.00);

        boolean debitada = carteira.debitar(3.25);

        assertTrue(debitada);
        assertEquals(6.75, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-09 - debitar valor exato do saldo")
    void CAR_09_debitarValorExatoDoSaldo() {
        Carteira carteira = new Carteira(10.00);

        boolean debitada = carteira.debitar(10.00);

        assertTrue(debitada);
        assertEquals(0.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-10 - rejeitar debito zero")
    void CAR_10_rejeitarDebitoZero() {
        Carteira carteira = new Carteira(10.00);

        assertThrows(IllegalArgumentException.class, () -> carteira.debitar(0.00));
        assertEquals(10.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-11 - rejeitar debito negativo")
    void CAR_11_rejeitarDebitoNegativo() {
        Carteira carteira = new Carteira(10.00);

        assertThrows(IllegalArgumentException.class, () -> carteira.debitar(-1.00));
        assertEquals(10.00, carteira.getSaldo(), 0.001);
    }

    @Test
    @DisplayName("CAR-12 - rejeitar debito acima do saldo")
    void CAR_12_rejeitarDebitoAcimaDoSaldo() {
        Carteira carteira = new Carteira(5.00);

        assertThrows(SaldoInsuficienteException.class, () -> carteira.debitar(8.00));
        assertEquals(5.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-13 - retornar extrato vazio sem operacoes")
    void CAR_13_retornarExtratoVazioSemOperacoes() {
        Carteira carteira = new Carteira();

        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-14 - formatar operacao de entrada no extrato")
    void CAR_14_formatarOperacaoDeEntradaNoExtrato() {
        Carteira carteira = new Carteira(10.00);
        carteira.recarregar(5.50);

        List<String> extrato = carteira.gerarExtrato();

        assertEquals(1, extrato.size());
        assertTrue(extrato.get(0).matches(
                "1- ID: [0-9a-fA-F-]{36} - Data: \\d{2}/\\d{2}/\\d{4}"
                        + " - Hora: \\d{2}:\\d{2} - Tipo: Entrada"
                        + " - Valor: 5.5 - Valor após: 15.5"));
    }

    @Test
    @DisplayName("CAR-15 - listar entradas e saidas em ordem")
    void CAR_15_listarEntradasESaidasEmOrdem() {
        Carteira carteira = new Carteira(10.00);
        carteira.recarregar(2.00);
        carteira.debitar(3.00);

        List<String> extrato = carteira.gerarExtrato();

        assertEquals(2, extrato.size());
        assertTrue(extrato.get(0).startsWith("1- ID: "));
        assertTrue(extrato.get(0).contains(" - Tipo: Entrada - Valor: 2.0 - Valor após: 12.0"));
        assertTrue(extrato.get(1).startsWith("2- ID: "));
        assertTrue(extrato.get(1).contains(" - Tipo: Saída - Valor: 3.0 - Valor após: 9.0"));
    }
}
