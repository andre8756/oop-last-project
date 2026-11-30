package model;

import model.Exceptions.ContaInativaException;
import model.Exceptions.EstacaoSemVagasException;
import model.Exceptions.SaldoInsuficienteException;
import model.Exceptions.VeiculoIndisponivelException;
import model.Exceptions.ViagemNaoEstaEmAndamentoException;
import model.Enums.StatusVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViagemTest {

    @Test
    @DisplayName("VIA-01 - permitir construcao para usuario ativo")
    void VIA_01_permitirConstrucaoParaUsuarioAtivo() {
        Usuario usuario = novoUsuario();
        Estacao partida = novaEstacao();
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);

        Viagem viagem = new Viagem(usuario, veiculo, partida);

        assertTrue(viagem.isEmAndamento());
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
        assertEquals(0, partida.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("VIA-02 - rejeitar construcao para usuario inativo")
    void VIA_02_rejeitarConstrucaoParaUsuarioInativo() {
        Usuario usuario = novoUsuario();
        usuario.setContaAtiva(false);
        Estacao partida = novaEstacao();
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);

        assertThrows(ContaInativaException.class, () -> new Viagem(usuario, veiculo, partida));
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
        assertEquals(1, partida.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("VIA-03 - rejeitar usuario nulo")
    void VIA_03_rejeitarUsuarioNulo() {
        Estacao partida = novaEstacao();
        BicicletaMecanica veiculo = novaBicicletaEstacionada(partida);

        assertThrows(IllegalArgumentException.class, () -> new Viagem(null, veiculo, partida));
    }

    @Test
    @DisplayName("VIA-04 - rejeitar veiculo nulo")
    void VIA_04_rejeitarVeiculoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Viagem(novoUsuario(), null, novaEstacao()));
    }

    @Test
    @DisplayName("VIA-05 - rejeitar estacao de partida nula")
    void VIA_05_rejeitarEstacaoDePartidaNula() {
        assertThrows(IllegalArgumentException.class,
                () -> new Viagem(novoUsuario(), new BicicletaMecanica("Urbana"), null));
    }

    @Test
    @DisplayName("VIA-06 - rejeitar veiculo ausente da estacao de partida")
    void VIA_06_rejeitarVeiculoAusenteDaEstacaoDePartida() {
        Estacao partida = novaEstacao();
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        assertThrows(VeiculoIndisponivelException.class,
                () -> new Viagem(novoUsuario(), veiculo, partida));
        assertEquals(0, partida.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("VIA-07 - encerrar viagem em estacao com vaga")
    void VIA_07_encerrarViagemEmEstacaoComVaga() {
        Viagem viagem = novaViagem();
        Estacao chegada = novaEstacao();

        assertTrue(viagem.encerrarViagem(chegada));
        assertFalse(viagem.isEmAndamento());
        assertNotNull(viagem.getDataFim());
        assertEquals(1, chegada.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.DISPONIVEL, viagem.getVeiculo().getStatus());
    }

    @Test
    @DisplayName("VIA-08 - rejeitar encerramento com estacao nula")
    void VIA_08_rejeitarEncerramentoComEstacaoNula() {
        Viagem viagem = novaViagem();

        assertThrows(IllegalArgumentException.class, () -> viagem.encerrarViagem(null));
        assertTrue(viagem.isEmAndamento());
    }

    @Test
    @DisplayName("VIA-09 - rejeitar encerramento em estacao lotada")
    void VIA_09_rejeitarEncerramentoEmEstacaoLotada() {
        Viagem viagem = novaViagem();
        Estacao chegada = novaEstacao();
        chegada.estacionarVeiculo(new BicicletaMecanica("Outra"));

        assertThrows(EstacaoSemVagasException.class, () -> viagem.encerrarViagem(chegada));
        assertTrue(viagem.isEmAndamento());
        assertEquals(StatusVeiculo.EM_USO, viagem.getVeiculo().getStatus());
    }

    @Test
    @DisplayName("VIA-10 - rejeitar encerramento de viagem ja encerrada")
    void VIA_10_rejeitarEncerramentoDeViagemJaEncerrada() {
        Viagem viagem = novaViagem();
        viagem.encerrarViagem(novaEstacao());

        assertThrows(ViagemNaoEstaEmAndamentoException.class,
                () -> viagem.encerrarViagem(novaEstacao()));
    }

    @Test
    @DisplayName("VIA-11 - rejeitar calculo de duracao durante viagem")
    void VIA_11_rejeitarCalculoDeDuracaoDuranteViagem() {
        Viagem viagem = novaViagem();

        assertThrows(IllegalStateException.class, viagem::calcularDuracao);
    }

    @Test
    @DisplayName("VIA-12 - calcular duracao apos encerrar viagem")
    void VIA_12_calcularDuracaoAposEncerrarViagem() {
        Viagem viagem = novaViagem();
        viagem.encerrarViagem(novaEstacao());

        assertTrue(viagem.calcularDuracao() >= 0);
    }

    @Test
    @DisplayName("VIA-13 - rejeitar consulta de valor durante viagem")
    void VIA_13_rejeitarConsultaDeValorDuranteViagem() {
        Viagem viagem = novaViagem();

        assertThrows(IllegalStateException.class, viagem::getValorTotal);
    }

    @Test
    @DisplayName("VIA-14 - debitar valor calculado ao encerrar viagem")
    void VIA_14_debitarValorCalculadoAoEncerrarViagem() {
        Viagem viagem = novaViagem();
        double saldoInicial = viagem.getUsuario().getCarteira().getSaldo();

        viagem.encerrarViagem(novaEstacao());

        assertTrue(viagem.getValorTotal() >= 1.00);
        assertEquals(saldoInicial - viagem.getValorTotal(),
                viagem.getUsuario().getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("VIA-15 - nao reduzir contador de viagens")
    void VIA_15_naoReduzirContadorDeViagens() {
        int contadorAtual = Viagem.getContadorViagem();

        Viagem.atualizarContador(contadorAtual - 1);

        assertEquals(contadorAtual, Viagem.getContadorViagem());
    }

    @Test
    @DisplayName("VIA-16 - integrar plano avulso com bicicleta mecanica")
    void VIA_16_integrarPlanoAvulsoComBicicletaMecanica() {
        Usuario usuario = usuarioComPlano("Carla", new PlanoAvulso());
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        assertViagemIntegraPlano(usuario, veiculo, 12, 2.80, -1);
    }

    @Test
    @DisplayName("VIA-17 - integrar plano universitario com bicicleta eletrica")
    void VIA_17_integrarPlanoUniversitarioComBicicletaEletrica() {
        Usuario usuario = usuarioComPlano("Ana", new PlanoUniversitario());
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(20);

        assertEquals(80, veiculo.getCargaBateria());
        assertViagemIntegraPlano(usuario, veiculo, 25, 4.75, 55);
    }

    @Test
    @DisplayName("VIA-18 - integrar plano mensal com patinete eletrico")
    void VIA_18_integrarPlanoMensalComPatineteEletrico() {
        Usuario usuario = usuarioComPlano("Bruno", new PlanoMensal());
        PatineteEletrico veiculo = new PatineteEletrico("Urbano");
        veiculo.consumirBateria(20);

        assertEquals(60, veiculo.getCargaBateria());
        assertViagemIntegraPlano(usuario, veiculo, 20, 2.00, 20);
    }

    @Test
    @DisplayName("VIA-19 - integrar plano universitario com patinete eletrico")
    void VIA_19_integrarPlanoUniversitarioComPatineteEletrico() {
        Usuario usuario = usuarioComPlano("Diego", new PlanoUniversitario());
        PatineteEletrico veiculo = new PatineteEletrico("Urbano");

        assertViagemIntegraPlano(usuario, veiculo, 10, 7.00, 80);
    }

    @Test
    @DisplayName("VIA-20 - integrar plano mensal com bicicleta mecanica")
    void VIA_20_integrarPlanoMensalComBicicletaMecanica() {
        Usuario usuario = usuarioComPlano("Eva", new PlanoMensal());
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");

        assertViagemIntegraPlano(usuario, veiculo, 10, 0.00, -1);
    }

    @Test
    @DisplayName("VIA-21 - rejeitar inicio sem saldo minimo sem retirar veiculo")
    void VIA_21_rejeitarInicioSemSaldoMinimoSemRetirarVeiculo() {
        Usuario usuario = new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "11999999999", new PlanoAvulso());
        Estacao partida = novaEstacao();
        BicicletaMecanica veiculo = novaBicicletaEstacionada(partida);

        assertThrows(SaldoInsuficienteException.class,
                () -> new Viagem(usuario, veiculo, partida));
        assertEquals(1, partida.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("VIA-22 - rejeitar veiculo eletrico com carga abaixo do minimo")
    void VIA_22_rejeitarVeiculoEletricoComCargaAbaixoDoMinimo() {
        Usuario usuario = novoUsuario();
        Estacao partida = novaEstacao();
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(81);
        partida.estacionarVeiculo(veiculo);

        assertThrows(VeiculoIndisponivelException.class,
                () -> new Viagem(usuario, veiculo, partida));
        assertEquals(1, partida.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
        assertEquals(19, veiculo.getCargaBateria());
    }

    @Test
    @DisplayName("VIA-23 - rejeitar encerramento sem saldo sem alterar viagem ou estacoes")
    void VIA_23_rejeitarEncerramentoSemSaldoSemAlterarEstado() {
        Plano planoCaro = new Plano("Caro", 0.00) {
            @Override
            public double calcularViagem(Veiculo veiculo, Long minutos) {
                return 10.00;
            }
        };
        Usuario usuario = new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "11999999999", planoCaro);
        usuario.getCarteira().recarregar(5.00);
        Estacao partida = novaEstacao();
        Estacao chegada = novaEstacao();
        BicicletaMecanica veiculo = novaBicicletaEstacionada(partida);
        Viagem viagem = new Viagem(usuario, veiculo, partida);

        assertThrows(SaldoInsuficienteException.class, () -> viagem.encerrarViagem(chegada));
        assertTrue(viagem.isEmAndamento());
        assertEquals(0, chegada.getQuantidadeVeiculos());
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
        assertEquals(5.00, usuario.getCarteira().getSaldo(), 0.001);
    }

    private static Usuario novoUsuario() {
        return usuarioComPlano("Ana Silva", new PlanoAvulso());
    }

    private static Usuario usuarioComPlano(String nome, Plano plano) {
        Usuario usuario = new Usuario("12345678900", nome, "ana@example.com",
                "11999999999", plano);
        usuario.getCarteira().recarregar(100.00);
        return usuario;
    }

    private static Estacao novaEstacao() {
        return new Estacao("Central", 1, "12345678",
                "Rua A", "10", "Centro", "Cidade", "SC");
    }

    private static BicicletaMecanica novaBicicletaEstacionada(Estacao estacao) {
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);
        return veiculo;
    }

    private static Viagem novaViagem() {
        Usuario usuario = novoUsuario();
        Estacao partida = novaEstacao();
        BicicletaMecanica veiculo = novaBicicletaEstacionada(partida);
        return new Viagem(usuario, veiculo, partida);
    }

    private static void assertViagemIntegraPlano(Usuario usuario, Veiculo veiculo,
                                                 long minutosEsperados,
                                                 double valorEsperado,
                                                 int cargaEsperada) {
        Estacao partida = novaEstacao();
        partida.estacionarVeiculo(veiculo);
        double saldoInicial = usuario.getCarteira().getSaldo();
        Viagem viagem = new Viagem(usuario, veiculo, partida);
        definirDuracaoDaViagem(viagem, minutosEsperados);

        assertTrue(viagem.encerrarViagem(novaEstacao()));

        assertEquals(minutosEsperados, viagem.calcularDuracao());
        assertEquals(valorEsperado, viagem.getValorTotal(), 0.001);
        assertEquals(saldoInicial - viagem.getValorTotal(),
                usuario.getCarteira().getSaldo(), 0.001);

        if (veiculo instanceof Eletrico) {
            Eletrico eletrico = (Eletrico) veiculo;
            assertEquals(cargaEsperada, eletrico.getCargaBateria());
        }
    }

    private static void definirDuracaoDaViagem(Viagem viagem, long minutos) {
        try {
            Field dataInicio = Viagem.class.getDeclaredField("dataInicio");
            dataInicio.setAccessible(true);
            dataInicio.set(viagem, viagem.getDataInicio().minusMinutes(minutos));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Nao foi possivel preparar a duracao fixa da viagem.", e);
        }
    }
}
