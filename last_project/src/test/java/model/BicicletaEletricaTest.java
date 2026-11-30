package model;

import model.Exceptions.VeiculoIndisponivelException;
import model.Enums.StatusVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BicicletaEletricaTest {

    @Test
    @DisplayName("BEL-01 - retornar taxa de desbloqueio")
    void BEL_01_retornarTaxaDeDesbloqueio() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        assertEquals(2.00, bicicleta.taxaDesbloqueio(), 0.001);
    }

    @Test
    @DisplayName("BEL-02 - retornar valor por minuto")
    void BEL_02_retornarValorPorMinuto() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");
        
        assertEquals(0.30, bicicleta.valorMinuto(), 0.001);
    }

    @Test
    @DisplayName("BEL-03 - retornar consumo de bateria por minuto")
    void BEL_03_retornarConsumoPorMinuto() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        assertEquals(1, bicicleta.consumoPorMinuto());
    }

    @Test
    @DisplayName("BEL-04 - consumir bateria por minutos de uso")
    void BEL_04_consumirBateriaPorMinutosDeUso() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        bicicleta.consumirBateria(15);

        assertEquals(85, bicicleta.getCargaBateria());
    }

    @Test
    @DisplayName("BEL-05 - rejeitar consumo de bateria com zero minutos")
    void BEL_05_rejeitarConsumoComZeroMinutos() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        assertThrows(IllegalArgumentException.class, () -> bicicleta.consumirBateria(0));
        assertEquals(100, bicicleta.getCargaBateria());
    }

    @Test
    @DisplayName("BEL-06 - consumir energia conforme os minutos")
    void BEL_06_consumirEnergiaConformeMinutos() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        bicicleta.consumirEnergia(15);

        assertEquals(85, bicicleta.getCargaBateria());
    }

    @Test
    @DisplayName("BEL-07 - nao consumir energia com zero minutos")
    void BEL_07_naoConsumirEnergiaComZeroMinutos() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        bicicleta.consumirEnergia(0);

        assertEquals(100, bicicleta.getCargaBateria());
    }

    @Test
    @DisplayName("BEL-08 - zerar bateria ao atingir o limite de consumo")
    void BEL_08_zerarBateriaNoLimiteDeConsumo() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");

        bicicleta.consumirEnergia(100);

        assertEquals(0, bicicleta.getCargaBateria());
    }

    @Test
    @DisplayName("BEL-09 - permitir uso com carga minima")
    void BEL_09_permitirUsoComCargaMinima() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");
        bicicleta.consumirBateria(80);

        bicicleta.utilizarVeiculo();

        assertEquals(StatusVeiculo.EM_USO, bicicleta.getStatus());
    }

    @Test
    @DisplayName("BEL-10 - rejeitar uso abaixo da carga minima")
    void BEL_10_rejeitarUsoAbaixoDaCargaMinima() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");
        bicicleta.consumirBateria(81);

        assertThrows(VeiculoIndisponivelException.class, bicicleta::utilizarVeiculo);
        assertEquals(StatusVeiculo.DISPONIVEL, bicicleta.getStatus());
    }

    @Test
    @DisplayName("BEL-11 - recarregar bateria")
    void BEL_11_recarregarBateria() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");
        bicicleta.consumirBateria(40);

        bicicleta.recarregar();

        assertEquals(100, bicicleta.getCargaBateria());
    }

    @Test
    @DisplayName("BEL-12 - rejeitar recarga durante uso")
    void BEL_12_rejeitarRecargaDuranteUso() {
        BicicletaEletrica bicicleta = new BicicletaEletrica("Eletrica urbana");
        bicicleta.utilizarVeiculo();

        assertThrows(VeiculoIndisponivelException.class, bicicleta::recarregar);
        assertEquals(100, bicicleta.getCargaBateria());
    }
}
