package model;

import model.Exceptions.ContaInativaException;
import model.Exceptions.SaldoInsuficienteException;
import model.Exceptions.UsuarioComViagemEmAndamentoException;
import model.Exceptions.VeiculoIndisponivelException;
import model.Enums.StatusVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioTest {

    @Test
    @DisplayName("USU-01 - criar usuario com dados validos")
    void USU_01_criarUsuarioComDadosValidos() {
        Plano plano = new PlanoAvulso();

        Usuario usuario = new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "(11) 99999-9999", plano);

        assertSame(plano, usuario.getPlano());
        assertEquals(0.0, usuario.getCarteira().getSaldo(), 0.001);
        assertTrue(usuario.getViagens().isEmpty());
        assertTrue(usuario.isContaAtiva());
    }

    @Test
    @DisplayName("USU-02 - rejeitar plano nulo na criacao")
    void USU_02_rejeitarPlanoNuloNaCriacao() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("12345678900", "Ana Silva", "ana@example.com", "11999999999", null));
    }

    @Test
    @DisplayName("USU-03 - rejeitar CPF nulo")
    void USU_03_rejeitarCpfNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario(null, "Ana Silva", "ana@example.com", "11999999999", new PlanoAvulso()));
    }

    @Test
    @DisplayName("USU-25 - rejeitar CPF em branco")
    void USU_25_rejeitarCpfEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario(" ", "Ana Silva", "ana@example.com", "11999999999", new PlanoAvulso()));
    }

    @Test
    @DisplayName("USU-04 - rejeitar nome em branco")
    void USU_04_rejeitarNomeEmBranco() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("12345678900", " ", "ana@example.com", "11999999999", new PlanoAvulso()));
    }

    @Test
    @DisplayName("USU-05 - rejeitar email sem arroba")
    void USU_05_rejeitarEmailSemArroba() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("12345678900", "Ana Silva", "ana.example.com", "11999999999",
                        new PlanoAvulso()));
    }

    @Test
    @DisplayName("USU-06 - rejeitar telefone com formato invalido")
    void USU_06_rejeitarTelefoneComFormatoInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("12345678900", "Ana Silva", "ana@example.com", "12345abc",
                        new PlanoAvulso()));
    }

    @Test
    @DisplayName("USU-07 - permitir email e telefone opcionais")
    void USU_07_permitirEmailETelefoneOpcionais() {
        Usuario usuario = new Usuario("12345678900", "Ana Silva", null, null, new PlanoAvulso());

        assertNull(usuario.getEmail());
        assertNull(usuario.getTelefone());
    }

    @Test
    @DisplayName("USU-08 - nao mudar para o mesmo plano")
    void USU_08_naoMudarParaMesmoPlano() {
        Usuario usuario = novoUsuario(20.00);
        Plano planoAtual = usuario.getPlano();

        assertFalse(usuario.mudarPlano(planoAtual));
        assertSame(planoAtual, usuario.getPlano());
        assertEquals(20.00, usuario.getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("USU-09 - mudar plano com saldo exato")
    void USU_09_mudarPlanoComSaldoExato() {
        Usuario usuario = novoUsuario(40.00);
        Plano novoPlano = new PlanoMensal();

        assertTrue(usuario.mudarPlano(novoPlano));
        assertSame(novoPlano, usuario.getPlano());
        assertEquals(0.00, usuario.getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("USU-10 - rejeitar plano sem saldo suficiente")
    void USU_10_rejeitarPlanoSemSaldoSuficiente() {
        Usuario usuario = novoUsuario(39.99);
        Plano planoAtual = usuario.getPlano();

        assertThrows(SaldoInsuficienteException.class,
                () -> usuario.mudarPlano(new PlanoMensal()));
        assertSame(planoAtual, usuario.getPlano());
        assertEquals(39.99, usuario.getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("USU-11 - mudar para plano gratuito sem debitar")
    void USU_11_mudarParaPlanoGratuitoSemDebitar() {
        Usuario usuario = novoUsuario(12.00);
        Plano planoGratuito = new PlanoAvulso();

        assertTrue(usuario.mudarPlano(planoGratuito));
        assertSame(planoGratuito, usuario.getPlano());
        assertEquals(12.00, usuario.getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("USU-12 - indicar que nao ha viagem em andamento")
    void USU_12_indicarQueNaoHaViagemEmAndamento() {
        Usuario usuario = novoUsuario(5.00);

        assertFalse(usuario.possuiViagemEmAndamento());
    }

    @Test
    @DisplayName("USU-13 - identificar viagem em andamento")
    void USU_13_identificarViagemEmAndamento() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);

        usuario.iniciarViagem(veiculo, partida);

        assertTrue(usuario.possuiViagemEmAndamento());
    }

    @Test
    @DisplayName("USU-14 - iniciar viagem com saldo minimo")
    void USU_14_iniciarViagemComSaldoMinimo() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);

        boolean iniciada = usuario.iniciarViagem(veiculo, partida);

        assertTrue(iniciada);
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
        assertEquals(1, usuario.getViagens().size());
    }

    @Test
    @DisplayName("USU-15 - rejeitar veiculo nulo ao iniciar viagem")
    void USU_15_rejeitarVeiculoNuloAoIniciarViagem() {
        Usuario usuario = novoUsuario(5.00);

        assertThrows(IllegalArgumentException.class,
                () -> usuario.iniciarViagem(null, novaEstacao(1)));
    }

    @Test
    @DisplayName("USU-16 - rejeitar estacao nula ao iniciar viagem")
    void USU_16_rejeitarEstacaoNulaAoIniciarViagem() {
        Usuario usuario = novoUsuario(5.00);

        assertThrows(IllegalArgumentException.class,
                () -> usuario.iniciarViagem(new BicicletaMecanica("Urbana"), null));
    }

    @Test
    @DisplayName("USU-17 - rejeitar viagem com saldo abaixo do minimo")
    void USU_17_rejeitarViagemComSaldoAbaixoDoMinimo() {
        Usuario usuario = novoUsuario(4.99);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);

        assertThrows(SaldoInsuficienteException.class,
                () -> usuario.iniciarViagem(veiculo, partida));
        assertTrue(usuario.getViagens().isEmpty());
        assertEquals(4.99, usuario.getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("USU-18 - rejeitar segunda viagem em andamento")
    void USU_18_rejeitarSegundaViagemEmAndamento() {
        Usuario usuario = novoUsuario(10.00);
        Estacao partida = novaEstacao(2);
        BicicletaMecanica primeira = new BicicletaMecanica("Urbana");
        BicicletaMecanica segunda = new BicicletaMecanica("Urbana 2");
        partida.estacionarVeiculo(primeira);
        partida.estacionarVeiculo(segunda);
        usuario.iniciarViagem(primeira, partida);

        assertThrows(UsuarioComViagemEmAndamentoException.class,
                () -> usuario.iniciarViagem(segunda, partida));
        assertEquals(1, usuario.getViagens().size());
    }

    @Test
    @DisplayName("USU-19 - rejeitar veiculo indisponivel")
    void USU_19_rejeitarVeiculoIndisponivel() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        veiculo.enviarManutencao();

        assertThrows(VeiculoIndisponivelException.class,
                () -> usuario.iniciarViagem(veiculo, partida));
    }

    @Test
    @DisplayName("USU-20 - rejeitar veiculo eletrico abaixo da carga minima")
    void USU_20_rejeitarVeiculoEletricoAbaixoDaCargaMinima() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(81);
        partida.estacionarVeiculo(veiculo);

        assertThrows(VeiculoIndisponivelException.class,
                () -> usuario.iniciarViagem(veiculo, partida));
    }

    @Test
    @DisplayName("USU-31 - permitir viagem com carga eletrica minima exata")
    void USU_31_permitirViagemComCargaEletricaMinimaExata() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(80);
        partida.estacionarVeiculo(veiculo);

        boolean iniciada = usuario.iniciarViagem(veiculo, partida);

        assertTrue(iniciada);
        assertEquals(20, veiculo.getCargaBateria());
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
    }

    @Test
    @DisplayName("USU-21 - exigir veiculo presente na estacao de partida")
    void USU_21_exigirVeiculoPresenteNaEstacaoDePartida() {
        Usuario usuario = novoUsuario(5.00);

        assertThrows(VeiculoIndisponivelException.class,
                () -> usuario.iniciarViagem(new BicicletaMecanica("Urbana"), novaEstacao(1)));
    }

    @Test
    @DisplayName("USU-22 - rejeitar plano nulo ao definir plano")
    void USU_22_rejeitarPlanoNuloAoDefinirPlano() {
        Usuario usuario = novoUsuario(0.00);

        assertThrows(IllegalArgumentException.class, () -> usuario.setPlano(null));
    }

    @Test
    @DisplayName("USU-23 - adicionar viagem valida")
    void USU_23_adicionarViagemValida() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        Viagem viagem = new Viagem(usuario, veiculo, partida);

        usuario.addViagem(viagem);

        assertTrue(usuario.getViagens().contains(viagem));
    }

    @Test
    @DisplayName("USU-24 - rejeitar viagem nula")
    void USU_24_rejeitarViagemNula() {
        Usuario usuario = novoUsuario(0.00);

        assertThrows(IllegalArgumentException.class, () -> usuario.addViagem(null));
    }

    @Test
    @DisplayName("USU-26 - rejeitar troca de plano com conta inativa")
    void USU_26_rejeitarTrocaDePlanoComContaInativa() {
        Usuario usuario = novoUsuario(40.00);
        Plano planoAtual = usuario.getPlano();
        usuario.setContaAtiva(false);

        assertThrows(ContaInativaException.class, () -> usuario.mudarPlano(new PlanoMensal()));
        assertSame(planoAtual, usuario.getPlano());
        assertEquals(40.00, usuario.getCarteira().getSaldo(), 0.001);
    }

    @Test
    @DisplayName("USU-27 - rejeitar inicio de viagem com conta inativa")
    void USU_27_rejeitarInicioDeViagemComContaInativa() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        usuario.setContaAtiva(false);

        assertThrows(ContaInativaException.class, () -> usuario.iniciarViagem(veiculo, partida));
        assertTrue(usuario.getViagens().isEmpty());
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("USU-28 - obter viagem em andamento")
    void USU_28_obterViagemEmAndamento() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        usuario.iniciarViagem(veiculo, partida);

        assertSame(usuario.getViagens().get(0), usuario.getViagemEmAndamento());
    }

    @Test
    @DisplayName("USU-29 - retornar nulo sem viagem em andamento")
    void USU_29_retornarNuloSemViagemEmAndamento() {
        Usuario usuario = novoUsuario(5.00);

        assertNull(usuario.getViagemEmAndamento());
    }

    @Test
    @DisplayName("USU-30 - proteger lista interna de viagens")
    void USU_30_protegerListaInternaDeViagens() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        usuario.iniciarViagem(veiculo, partida);

        usuario.getViagens().clear();

        assertEquals(1, usuario.getViagens().size());
        assertTrue(usuario.possuiViagemEmAndamento());
    }

    @Test
    @DisplayName("USU-32 - retornar extrato vazio sem viagens")
    void USU_32_retornarExtratoVazioSemViagens() {
        Usuario usuario = novoUsuario(5.00);

        assertTrue(usuario.gerarExtrato().isEmpty());
    }

    @Test
    @DisplayName("USU-33 - incluir viagem em andamento no extrato")
    void USU_33_incluirViagemEmAndamentoNoExtrato() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        usuario.iniciarViagem(veiculo, partida);

        String linhaExtrato = usuario.gerarExtrato().get(0);

        assertTrue(linhaExtrato.contains("Veículo: Urbana"));
        assertTrue(linhaExtrato.contains("Partida: Central"));
        assertTrue(linhaExtrato.contains("Fim: Em andamento"));
        assertTrue(linhaExtrato.contains("Chegada: Em andamento"));
        assertTrue(linhaExtrato.contains("Duração: Em andamento"));
        assertTrue(linhaExtrato.contains("Valor total: Em andamento"));
    }

    @Test
    @DisplayName("USU-34 - incluir dados da viagem encerrada no extrato")
    void USU_34_incluirDadosDaViagemEncerradaNoExtrato() {
        Usuario usuario = novoUsuario(5.00);
        Estacao partida = novaEstacao(1);
        Estacao chegada = new Estacao("Destino", 1, "87654321",
                "Rua B", "20", "Bairro", "Cidade", "SC");
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        usuario.iniciarViagem(veiculo, partida);
        Viagem viagem = usuario.getViagemEmAndamento();
        viagem.encerrarViagem(chegada);

        String linhaExtrato = usuario.gerarExtrato().get(0);

        assertFalse(linhaExtrato.contains("Fim: Em andamento"));
        assertTrue(linhaExtrato.contains("Chegada: Destino"));
        assertTrue(linhaExtrato.contains("Duração: " + viagem.calcularDuracao() + " minutos"));
        assertTrue(linhaExtrato.contains("Valor total: " + viagem.getValorTotal()));
    }

    private static Usuario novoUsuario(double saldo) {
        Usuario usuario = new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "11999999999", new PlanoAvulso());
        if (saldo > 0) {
            usuario.getCarteira().recarregar(saldo);
        }
        return usuario;
    }

    private static Estacao novaEstacao(int quantidadeVagas) {
        return new Estacao("Central", quantidadeVagas, "12345678",
                "Rua A", "10", "Centro", "Cidade", "SC");
    }
}
