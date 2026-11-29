package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BateriaTest {

    @Test
    @DisplayName("BAT-01 - iniciar com carga maxima")
    void BAT_01_iniciarComCargaMaxima() {
        Bateria bateria = new Bateria();

        assertEquals(Bateria.MAX_CARGA, bateria.getCarga());
    }

    @Test
    @DisplayName("BAT-02 - consumir parte da carga")
    void BAT_02_consumirParteDaCarga() {
        Bateria bateria = new Bateria();

        bateria.utilizarCarga(25);

        assertEquals(75, bateria.getCarga());
    }

    @Test
    @DisplayName("BAT-03 - manter carga ao consumir zero")
    void BAT_03_manterCargaAoConsumirZero() {
        Bateria bateria = new Bateria();

        bateria.utilizarCarga(0);

        assertEquals(100, bateria.getCarga());
    }

    @Test
    @DisplayName("BAT-04 - zerar carga ao consumir valor exato")
    void BAT_04_zerarCargaAoConsumirValorExato() {
        Bateria bateria = new Bateria();

        bateria.utilizarCarga(100);

        assertEquals(Bateria.MIN_CARGA, bateria.getCarga());
    }

    @Test
    @DisplayName("BAT-05 - limitar carga a zero quando consumo excede")
    void BAT_05_limitarCargaAZeroQuandoConsumoExcede() {
        Bateria bateria = new Bateria();

        bateria.utilizarCarga(101);

        assertEquals(Bateria.MIN_CARGA, bateria.getCarga());
    }

    @Test
    @DisplayName("BAT-06 - rejeitar consumo negativo")
    void BAT_06_rejeitarConsumoNegativo() {
        Bateria bateria = new Bateria();

        assertThrows(IllegalArgumentException.class, () -> bateria.utilizarCarga(-1));
        assertEquals(Bateria.MAX_CARGA, bateria.getCarga());
    }

    @Test
    @DisplayName("BAT-07 - recarregar ate a carga maxima")
    void BAT_07_recarregarAteCargaMaxima() {
        Bateria bateria = new Bateria();
        bateria.utilizarCarga(40);

        bateria.recarregarBateria();

        assertEquals(Bateria.MAX_CARGA, bateria.getCarga());
    }
}
