package model;

import model.Exceptions.SaldoInsuficienteException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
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
        assertTrue(extrato.get(0).contains("Recarga - Crédito R$ 5,50 - Saldo: R$ 15,50"));
    }

    @Test
    @DisplayName("CAR-15 - listar entradas e saidas em ordem")
    void CAR_15_listarEntradasESaidasEmOrdem() {
        Carteira carteira = new Carteira(10.00);
        carteira.recarregar(2.00);
        carteira.debitar(3.00);

        List<String> extrato = carteira.gerarExtrato();

        assertEquals(2, extrato.size());
        assertTrue(extrato.get(0).startsWith("1 - "));
        assertTrue(extrato.get(0).contains("Recarga - Crédito R$ 2,00 - Saldo: R$ 12,00"));
        assertTrue(extrato.get(1).startsWith("2 - "));
        assertTrue(extrato.get(1).contains("Débito R$ 3,00 - Saldo: R$ 9,00"));
    }

    @Test
    @DisplayName("CAR-16 - ordenar lançamentos pela data e recalcular saldo")
    void CAR_16_ordenarLancamentosPelaDataERecalcularSaldo() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime dataEncerramentoPosterior = LocalDateTime.of(2026, 11, 30, 12, 0);
        LocalDateTime dataEncerramentoAnterior = LocalDateTime.of(2026, 11, 30, 10, 0);
        carteira.registrarViagem(3.00, dataEncerramentoPosterior, 1, "Viagem #1");
        carteira.registrarViagem(2.00, dataEncerramentoAnterior, 2, "Viagem #2");

        List<String> extrato = carteira.gerarExtrato();

        assertEquals(2, extrato.size());
        assertTrue(extrato.get(0).contains("Viagem #2 - Débito R$ 2,00 - Saldo: R$ 8,00"));
        assertTrue(extrato.get(1).contains("Viagem #1 - Débito R$ 3,00 - Saldo: R$ 5,00"));
    }

    @Test
    @DisplayName("CAR-17 - incluir débito de viagem com valor zero")
    void CAR_17_incluirDebitoDeViagemComValorZero() {
        Carteira carteira = new Carteira(5.00);
        carteira.registrarViagem(0.00, LocalDateTime.of(2026, 11, 30, 12, 0),
                1, "Viagem #1");

        List<String> extrato = carteira.gerarExtrato();

        assertEquals(1, extrato.size());
        assertTrue(extrato.get(0).contains("Viagem #1 - Débito R$ 0,00 - Saldo: R$ 5,00"));
    }

    @Test
    @DisplayName("CAR-18 - registrar débito com data e descrição informadas")
    void CAR_18_registrarDebitoComDataEDescricaoInformadas() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        carteira.debitar(2.50, data, "Plano mensal");

        assertEquals(7.50, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().get(0)
                .contains("30/11/2026 09:15 - Plano mensal - Débito R$ 2,50 - Saldo: R$ 7,50"));
    }

    @Test
    @DisplayName("CAR-19 - rejeitar débito com data nula")
    void CAR_19_rejeitarDebitoComDataNula() {
        Carteira carteira = new Carteira(10.00);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.debitar(2.50, null, "Plano mensal"));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-20 - rejeitar débito com descrição em branco")
    void CAR_20_rejeitarDebitoComDescricaoEmBranco() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.debitar(2.50, data, " "));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-21 - rejeitar débito informado com valor zero")
    void CAR_21_rejeitarDebitoInformadoComValorZero() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.debitar(0.00, data, "Plano mensal"));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-22 - rejeitar débito informado acima do saldo")
    void CAR_22_rejeitarDebitoInformadoAcimaDoSaldo() {
        Carteira carteira = new Carteira(5.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(SaldoInsuficienteException.class,
                () -> carteira.debitar(8.00, data, "Plano mensal"));

        assertEquals(5.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-23 - rejeitar débito de viagem com valor negativo")
    void CAR_23_rejeitarDebitoDeViagemComValorNegativo() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.registrarViagem(-1.00, data, 1, "Viagem #1"));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-24 - rejeitar débito de viagem com data nula")
    void CAR_24_rejeitarDebitoDeViagemComDataNula() {
        Carteira carteira = new Carteira(10.00);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.registrarViagem(2.00, null, 1, "Viagem #1"));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-25 - rejeitar débito de viagem com código inválido")
    void CAR_25_rejeitarDebitoDeViagemComCodigoInvalido() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.registrarViagem(2.00, data, 0, "Viagem #1"));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-26 - rejeitar débito de viagem com descrição em branco")
    void CAR_26_rejeitarDebitoDeViagemComDescricaoEmBranco() {
        Carteira carteira = new Carteira(10.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(IllegalArgumentException.class,
                () -> carteira.registrarViagem(2.00, data, 1, " "));

        assertEquals(10.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("CAR-27 - rejeitar débito de viagem acima do saldo")
    void CAR_27_rejeitarDebitoDeViagemAcimaDoSaldo() {
        Carteira carteira = new Carteira(5.00);
        LocalDateTime data = LocalDateTime.of(2026, 11, 30, 9, 15);

        assertThrows(SaldoInsuficienteException.class,
                () -> carteira.registrarViagem(8.00, data, 1, "Viagem #1"));

        assertEquals(5.00, carteira.getSaldo(), 0.001);
        assertTrue(carteira.gerarExtrato().isEmpty());
    }
}
