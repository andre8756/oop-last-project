package model;

import model.Exceptions.ContaInativaException;
import model.Exceptions.EstacaoSemVagasException;
import model.Exceptions.PeriodoFaturamentoInvalidoException;
import model.Exceptions.PlanoEmUsoException;
import model.Exceptions.UsuarioComViagemEmAndamentoException;
import model.Exceptions.VeiculoIndisponivelException;
import model.Exceptions.ViagemNaoEstaEmAndamentoException;
import model.Enums.StatusVeiculo;
import model.Enums.TipoVeiculo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlataformaTest {

    @Test
    @DisplayName("PLT-01 - cadastrar veiculo e sua estacao")
    void PLT_01_cadastrarVeiculoESuaEstacao() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();

        assertTrue(plataforma.cadastrarVeiculo(veiculo, estacao));
        assertSame(veiculo, plataforma.buscarVeiculoPorId(veiculo.getCodigo()));
        assertTrue(estacao.possuiVeiculo(veiculo.getCodigo()));
        assertSame(estacao, plataforma.getEstacoes().get(0));
    }

    @Test
    @DisplayName("PLT-02 - rejeitar veiculo nulo no cadastro")
    void PLT_02_rejeitarVeiculoNuloNoCadastro() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.cadastrarVeiculo(null, novaEstacao(1)));
    }

    @Test
    @DisplayName("PLT-03 - rejeitar estacao nula no cadastro de veiculo")
    void PLT_03_rejeitarEstacaoNulaNoCadastroDeVeiculo() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.cadastrarVeiculo(novaBicicleta(), null));
    }

    @Test
    @DisplayName("PLT-04 - nao cadastrar veiculo em estacao lotada")
    void PLT_04_naoCadastrarVeiculoEmEstacaoLotada() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        estacao.estacionarVeiculo(novaBicicleta());
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana 2");

        assertThrows(EstacaoSemVagasException.class,
                () -> plataforma.cadastrarVeiculo(veiculo, estacao));
        assertNull(plataforma.buscarVeiculoPorId(veiculo.getCodigo()));
    }

    @Test
    @DisplayName("PLT-05 - remover veiculo cadastrado")
    void PLT_05_removerVeiculoCadastrado() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, estacao);

        assertTrue(plataforma.removerVeiculo(veiculo));
        assertNull(plataforma.buscarVeiculoPorId(veiculo.getCodigo()));
        assertFalse(estacao.possuiVeiculo(veiculo.getCodigo()));
    }

    @Test
    @DisplayName("PLT-06 - retornar falso ao remover veiculo nulo ou nao cadastrado")
    void PLT_06_retornarFalsoAoRemoverVeiculoNuloOuNaoCadastrado() {
        Plataforma plataforma = new Plataforma();

        assertFalse(plataforma.removerVeiculo(null));
        assertFalse(plataforma.removerVeiculo(novaBicicleta()));
    }

    @Test
    @DisplayName("PLT-07 - retornar copia da lista de veiculos")
    void PLT_07_retornarCopiaDaListaDeVeiculos() {
        Plataforma plataforma = new Plataforma();
        plataforma.cadastrarVeiculo(novaBicicleta(), novaEstacao(1));

        plataforma.getVeiculos().clear();

        assertEquals(1, plataforma.getVeiculos().size());
    }

    @Test
    @DisplayName("PLT-08 - cadastrar usuario com plano registrado")
    void PLT_08_cadastrarUsuarioComPlanoRegistrado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());

        assertTrue(plataforma.cadastrarUsuario(usuario));
        assertSame(usuario, plataforma.buscarUsuarioPorCpf(usuario.getCpf()));
    }

    @Test
    @DisplayName("PLT-55 - registrar recarga apenas para usuário ativo cadastrado")
    void PLT_55_registrarRecargaParaUsuarioAtivoCadastrado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "11999999999", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);

        plataforma.recarregarCarteira(usuario, 12.50);

        assertEquals(12.50, usuario.getCarteira().getSaldo(), 0.001);
        assertEquals(1, usuario.getCarteira().getOperacoes().size());
    }

    @Test
    @DisplayName("PLT-09 - rejeitar usuario nulo no cadastro")
    void PLT_09_rejeitarUsuarioNuloNoCadastro() {
        Plataforma plataforma = plataformaComPlanoAvulso();

        assertThrows(IllegalArgumentException.class, () -> plataforma.cadastrarUsuario(null));
    }

    @Test
    @DisplayName("PLT-10 - rejeitar CPF duplicado")
    void PLT_10_rejeitarCpfDuplicado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        plataforma.cadastrarUsuario(novoUsuario("12345678900", new PlanoAvulso()));

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.cadastrarUsuario(novoUsuario("12345678900", new PlanoAvulso())));
    }

    @Test
    @DisplayName("PLT-11 - recusar usuario com plano nao cadastrado")
    void PLT_11_recusarUsuarioComPlanoNaoCadastrado() {
        Plataforma plataforma = new Plataforma();

        assertFalse(plataforma.cadastrarUsuario(novoUsuario("12345678900", new PlanoAvulso())));
    }

    @Test
    @DisplayName("PLT-12 - desativar usuario cadastrado")
    void PLT_12_desativarUsuarioCadastrado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);

        assertTrue(plataforma.removerUsuario(usuario));
        assertFalse(usuario.isContaAtiva());
    }

    @Test
    @DisplayName("PLT-13 - nao desativar usuario com viagem em andamento")
    void PLT_13_naoDesativarUsuarioComViagemEmAndamento() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, partida);
        plataforma.iniciarViagem(usuario, veiculo, partida);

        assertThrows(UsuarioComViagemEmAndamentoException.class,
                () -> plataforma.removerUsuario(usuario));
        assertTrue(usuario.isContaAtiva());
    }

    @Test
    @DisplayName("PLT-14 - buscar usuario por CPF")
    void PLT_14_buscarUsuarioPorCpf() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);

        assertSame(usuario, plataforma.buscarUsuarioPorCpf(usuario.getCpf()));
        assertNull(plataforma.buscarUsuarioPorCpf("00000000000"));
    }

    @Test
    @DisplayName("PLT-15 - rejeitar CPF de busca nulo ou vazio")
    void PLT_15_rejeitarCpfDeBuscaNuloOuVazio() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class, () -> plataforma.buscarUsuarioPorCpf(null));
        assertThrows(IllegalArgumentException.class, () -> plataforma.buscarUsuarioPorCpf(" "));
    }

    @Test
    @DisplayName("PLT-16 - reativar usuario desativado")
    void PLT_16_reativarUsuarioDesativado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        plataforma.removerUsuario(usuario);

        plataforma.reativarUsuario(usuario);

        assertTrue(usuario.isContaAtiva());
    }

    @Test
    @DisplayName("PLT-17 - rejeitar reativacao de usuario ativo ou nao cadastrado")
    void PLT_17_rejeitarReativacaoDeUsuarioAtivoOuNaoCadastrado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario ativo = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(ativo);

        assertThrows(IllegalStateException.class, () -> plataforma.reativarUsuario(ativo));
        assertThrows(IllegalArgumentException.class,
                () -> plataforma.reativarUsuario(novoUsuario("00000000000", new PlanoAvulso())));
    }

    @Test
    @DisplayName("PLT-18 - retornar copia da lista de usuarios")
    void PLT_18_retornarCopiaDaListaDeUsuarios() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        plataforma.cadastrarUsuario(novoUsuario("12345678900", new PlanoAvulso()));

        plataforma.getUsuarios().clear();

        assertEquals(1, plataforma.getUsuarios().size());
    }

    @Test
    @DisplayName("PLT-19 - cadastrar estacao e rejeitar duplicata")
    void PLT_19_cadastrarEstacaoERejeitarDuplicata() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);

        assertTrue(plataforma.cadastrarEstacao(estacao));
        assertFalse(plataforma.cadastrarEstacao(estacao));
        assertSame(estacao, plataforma.getEstacoes().get(0));
    }

    @Test
    @DisplayName("PLT-20 - rejeitar estacao nula")
    void PLT_20_rejeitarEstacaoNula() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class, () -> plataforma.cadastrarEstacao(null));
    }

    @Test
    @DisplayName("PLT-21 - remover estacao vazia e preservar estacao ocupada")
    void PLT_21_removerEstacaoVaziaEPreservarOcupada() {
        Plataforma plataforma = new Plataforma();
        Estacao vazia = novaEstacao(1);
        Estacao ocupada = novaEstacao(1);
        ocupada.estacionarVeiculo(novaBicicleta());
        plataforma.cadastrarEstacao(vazia);
        plataforma.cadastrarEstacao(ocupada);

        assertTrue(plataforma.removerEstacao(vazia));
        assertFalse(plataforma.removerEstacao(ocupada));
        assertEquals(1, plataforma.getEstacoes().size());
    }

    @Test
    @DisplayName("PLT-22 - retornar falso ao remover estacao nula ou ausente")
    void PLT_22_retornarFalsoAoRemoverEstacaoNulaOuAusente() {
        Plataforma plataforma = new Plataforma();

        assertFalse(plataforma.removerEstacao(null));
        assertFalse(plataforma.removerEstacao(novaEstacao(1)));
    }

    @Test
    @DisplayName("PLT-23 - retornar copia da lista de estacoes")
    void PLT_23_retornarCopiaDaListaDeEstacoes() {
        Plataforma plataforma = new Plataforma();
        plataforma.cadastrarEstacao(novaEstacao(1));

        plataforma.getEstacoes().clear();

        assertEquals(1, plataforma.getEstacoes().size());
    }

    @Test
    @DisplayName("PLT-24 - cadastrar plano e rejeitar nome duplicado")
    void PLT_24_cadastrarPlanoERejeitarNomeDuplicado() {
        Plataforma plataforma = new Plataforma();

        assertTrue(plataforma.cadastrarPlano(new PlanoAvulso()));
        assertFalse(plataforma.cadastrarPlano(new PlanoTeste("avulso", 10.00)));
        assertEquals(1, plataforma.getPlanos().size());
    }

    @Test
    @DisplayName("PLT-25 - rejeitar plano nulo")
    void PLT_25_rejeitarPlanoNulo() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class, () -> plataforma.cadastrarPlano(null));
    }

    @Test
    @DisplayName("PLT-26 - remover plano nao associado a usuario")
    void PLT_26_removerPlanoNaoAssociadoAUsuario() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Plano plano = plataforma.getPlanos().get(0);

        assertTrue(plataforma.removerPlano(plano));
        assertTrue(plataforma.getPlanos().isEmpty());
    }

    @Test
    @DisplayName("PLT-27 - rejeitar remocao de plano associado")
    void PLT_27_rejeitarRemocaoDePlanoAssociado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        plataforma.cadastrarUsuario(novoUsuario("12345678900", new PlanoAvulso()));

        assertThrows(PlanoEmUsoException.class,
                () -> plataforma.removerPlano(new PlanoAvulso()));
        assertEquals(1, plataforma.getPlanos().size());
    }

    @Test
    @DisplayName("PLT-28 - retornar copia da lista de planos")
    void PLT_28_retornarCopiaDaListaDePlanos() {
        Plataforma plataforma = plataformaComPlanoAvulso();

        plataforma.getPlanos().clear();

        assertEquals(1, plataforma.getPlanos().size());
    }

    @Test
    @DisplayName("PLT-29 - iniciar viagem com entidades cadastradas")
    void PLT_29_iniciarViagemComEntidadesCadastradas() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, partida);

        assertTrue(plataforma.iniciarViagem(usuario, veiculo, partida));
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
        assertTrue(usuario.possuiViagemEmAndamento());
    }

    @Test
    @DisplayName("PLT-30 - rejeitar argumentos nulos ao iniciar viagem")
    void PLT_30_rejeitarArgumentosNulosAoIniciarViagem() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.iniciarViagem(null, novaBicicleta(), novaEstacao(1)));
    }

    @Test
    @DisplayName("PLT-31 - rejeitar inicio de viagem com conta inativa")
    void PLT_31_rejeitarInicioDeViagemComContaInativa() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        usuario.setContaAtiva(false);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, partida);

        assertThrows(ContaInativaException.class,
                () -> plataforma.iniciarViagem(usuario, veiculo, partida));
    }

    @Test
    @DisplayName("PLT-32 - rejeitar estacao de partida nao cadastrada")
    void PLT_32_rejeitarEstacaoDePartidaNaoCadastrada() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.iniciarViagem(usuario, novaBicicleta(), novaEstacao(1)));
    }

    @Test
    @DisplayName("PLT-33 - retornar viagens dos usuarios cadastrados")
    void PLT_33_retornarViagensDosUsuariosCadastrados() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao partida = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, partida);
        plataforma.iniciarViagem(usuario, veiculo, partida);

        assertEquals(1, plataforma.getViagens().size());
        assertSame(usuario.getViagens().get(0), plataforma.getViagens().get(0));
    }

    @Test
    @DisplayName("PLT-34 - encerrar viagem em estacao cadastrada")
    void PLT_34_encerrarViagemEmEstacaoCadastrada() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao partida = novaEstacao(1);
        Estacao chegada = novaEstacao(1);
        plataforma.cadastrarEstacao(chegada);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, partida);
        plataforma.iniciarViagem(usuario, veiculo, partida);

        Viagem viagem = plataforma.encerrarViagem(usuario, chegada);

        assertFalse(viagem.isEmAndamento());
        assertSame(chegada, viagem.getEstacaoChegada());
        assertEquals(1, chegada.getQuantidadeVeiculos());
    }

    @Test
    @DisplayName("PLT-35 - rejeitar encerramento sem usuario ou estacao")
    void PLT_35_rejeitarEncerramentoSemUsuarioOuEstacao() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.encerrarViagem(null, novaEstacao(1)));
        assertThrows(IllegalArgumentException.class,
                () -> plataforma.encerrarViagem(novoUsuario("12345678900", new PlanoAvulso()), null));
    }

    @Test
    @DisplayName("PLT-36 - rejeitar encerramento sem viagem ativa")
    void PLT_36_rejeitarEncerramentoSemViagemAtiva() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao chegada = novaEstacao(1);
        plataforma.cadastrarEstacao(chegada);

        assertThrows(ViagemNaoEstaEmAndamentoException.class,
                () -> plataforma.encerrarViagem(usuario, chegada));
    }

    @Test
    @DisplayName("PLT-48 - consultar faturamento por tipo no periodo informado")
    void PLT_48_consultarFaturamentoPorTipoNoPeriodoInformado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Viagem bicicletaMecanica = registrarViagem(
                plataforma, "12345678901", new BicicletaMecanica("Urbana"), true);
        Viagem bicicletaEletrica = registrarViagem(
                plataforma, "12345678902", new BicicletaEletrica("Eletrica"), true);
        Viagem patineteEletrico = registrarViagem(
                plataforma, "12345678903", new PatineteEletrico("Urbano"), true);
        registrarViagem(plataforma, "12345678904", new BicicletaMecanica("Em uso"), false);

        LocalDate dataInicial = LocalDate.now().minusDays(1);
        LocalDate dataFinal = LocalDate.now().plusDays(1);
        RelatorioFaturamento relatorio =
                plataforma.consultarFaturamento(dataInicial, dataFinal);

        assertEquals(3, relatorio.getQuantidadeTotal());
        assertEquals(1, relatorio.getResumoPorTipo()
                .get(TipoVeiculo.BICICLETA_MECANICA).getQuantidadeViagens());
        assertEquals(1, relatorio.getResumoPorTipo()
                .get(TipoVeiculo.BICICLETA_ELETRICA).getQuantidadeViagens());
        assertEquals(1, relatorio.getResumoPorTipo()
                .get(TipoVeiculo.PATINETE_ELETRICO).getQuantidadeViagens());
        assertEquals(0, relatorio.getResumoPorTipo()
                .get(TipoVeiculo.BICICLETA_MECANICA).getValorArrecadado()
                .compareTo(BigDecimal.valueOf(bicicletaMecanica.getValorTotal())));
        assertEquals(0, relatorio.getResumoPorTipo()
                .get(TipoVeiculo.BICICLETA_ELETRICA).getValorArrecadado()
                .compareTo(BigDecimal.valueOf(bicicletaEletrica.getValorTotal())));
        assertEquals(0, relatorio.getResumoPorTipo()
                .get(TipoVeiculo.PATINETE_ELETRICO).getValorArrecadado()
                .compareTo(BigDecimal.valueOf(patineteEletrico.getValorTotal())));
        BigDecimal valorTotalEsperado = BigDecimal.valueOf(bicicletaMecanica.getValorTotal())
                .add(BigDecimal.valueOf(bicicletaEletrica.getValorTotal()))
                .add(BigDecimal.valueOf(patineteEletrico.getValorTotal()));
        assertEquals(0, relatorio.getValorTotal().compareTo(valorTotalEsperado));
    }

    @Test
    @DisplayName("PLT-49 - retornar valores zerados quando nao ha viagens no periodo")
    void PLT_49_retornarValoresZeradosQuandoNaoHaViagensNoPeriodo() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        registrarViagem(plataforma, "12345678905", new BicicletaMecanica("Urbana"), true);

        LocalDate dataSemViagens = LocalDate.now().plusDays(7);
        RelatorioFaturamento relatorio =
                plataforma.consultarFaturamento(dataSemViagens, dataSemViagens);

        assertEquals(0, relatorio.getQuantidadeTotal());
        assertEquals(0, relatorio.getValorTotal().compareTo(BigDecimal.ZERO));
        for (ResumoFaturamento resumo : relatorio.getResumoPorTipo().values()) {
            assertEquals(0, resumo.getQuantidadeViagens());
            assertEquals(0, resumo.getValorArrecadado().compareTo(BigDecimal.ZERO));
        }
    }

    @Test
    @DisplayName("PLT-50 - rejeitar data inicial nula no faturamento")
    void PLT_50_rejeitarDataInicialNulaNoFaturamento() {
        Plataforma plataforma = new Plataforma();

        assertThrows(PeriodoFaturamentoInvalidoException.class,
                () -> plataforma.consultarFaturamento(null, LocalDate.of(2026, 1, 1)));
    }

    @Test
    @DisplayName("PLT-51 - rejeitar periodo com data final anterior a inicial")
    void PLT_51_rejeitarPeriodoComDataFinalAnteriorAInicial() {
        Plataforma plataforma = new Plataforma();
        LocalDate dataInicial = LocalDate.of(2026, 2, 2);
        LocalDate dataFinal = dataInicial.minusDays(1);

        assertThrows(PeriodoFaturamentoInvalidoException.class,
                () -> plataforma.consultarFaturamento(dataInicial, dataFinal));
    }

    @Test
    @DisplayName("PLT-52 - incluir datas limites do periodo")
    void PLT_52_incluirDatasLimitesDoPeriodo() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Viagem primeiraViagem = registrarViagem(
                plataforma, "12345678906", new BicicletaMecanica("Primeira"), true);
        Viagem ultimaViagem = registrarViagem(
                plataforma, "12345678907", new BicicletaEletrica("Ultima"), true);

        LocalDate dataInicial = primeiraViagem.getDataFim().toLocalDate();
        LocalDate dataFinal = ultimaViagem.getDataFim().toLocalDate();
        LocalDate limiteInferior = dataInicial.isBefore(dataFinal) ? dataInicial : dataFinal;
        LocalDate limiteSuperior = dataInicial.isAfter(dataFinal) ? dataInicial : dataFinal;
        RelatorioFaturamento relatorio =
                plataforma.consultarFaturamento(limiteInferior, limiteSuperior);

        assertEquals(2, relatorio.getQuantidadeTotal());
        assertEquals(0, relatorio.getValorTotal().compareTo(
                BigDecimal.valueOf(primeiraViagem.getValorTotal())
                        .add(BigDecimal.valueOf(ultimaViagem.getValorTotal()))));
    }

    @Test
    @DisplayName("PLT-53 - rejeitar data final nula no faturamento")
    void PLT_53_rejeitarDataFinalNulaNoFaturamento() {
        Plataforma plataforma = new Plataforma();

        assertThrows(PeriodoFaturamentoInvalidoException.class,
                        () -> plataforma.consultarFaturamento(LocalDate.of(2026, 1, 1), null));
    }

    @Test
    @DisplayName("PLT-54 - rejeitar remocao de plano nao cadastrado")
    void PLT_54_rejeitarRemocaoDePlanoNaoCadastrado() {
        Plataforma plataforma = plataformaComPlanoAvulso();

        assertThrows(IllegalArgumentException.class,
                        () -> plataforma.removerPlano(new PlanoMensal()));
    }

    @Test
    @DisplayName("PLT-56 - rejeitar recarga para usuario nao cadastrado")
    void PLT_56_rejeitarRecargaParaUsuarioNaoCadastrado() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678909", new PlanoAvulso());

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.recarregarCarteira(usuario, 5.50));
    }

    @Test
    @DisplayName("PLT-57 - rejeitar recarga para usuario inativo")
    void PLT_57_rejeitarRecargaParaUsuarioInativo() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678910", new PlanoAvulso());
        assertTrue(plataforma.cadastrarUsuario(usuario));
        assertTrue(plataforma.removerUsuario(usuario));

        assertThrows(ContaInativaException.class,
                () -> plataforma.recarregarCarteira(usuario, 5.50));
    }

    @Test
    @DisplayName("PLT-37 - enviar veiculo cadastrado para manutencao")
    void PLT_37_enviarVeiculoCadastradoParaManutencao() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, estacao);

        assertTrue(plataforma.enviarVeiculoParaManutencao(veiculo));
        assertEquals(StatusVeiculo.EM_MANUTENCAO, veiculo.getStatus());
    }

    @Test
    @DisplayName("PLT-38 - rejeitar veiculo nulo para manutencao")
    void PLT_38_rejeitarVeiculoNuloParaManutencao() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class,
                () -> plataforma.enviarVeiculoParaManutencao(null));
    }

    @Test
    @DisplayName("PLT-39 - recusar manutencao de veiculo nao cadastrado")
    void PLT_39_recusarManutencaoDeVeiculoNaoCadastrado() {
        Plataforma plataforma = new Plataforma();
        BicicletaMecanica veiculo = novaBicicleta();

        assertFalse(plataforma.enviarVeiculoParaManutencao(veiculo));
        assertEquals(StatusVeiculo.DISPONIVEL, veiculo.getStatus());
    }

    @Test
    @DisplayName("PLT-40 - recusar manutencao de veiculo ja em manutencao")
    void PLT_40_recusarManutencaoDeVeiculoJaEmManutencao() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, estacao);
        veiculo.enviarManutencao();

        assertFalse(plataforma.enviarVeiculoParaManutencao(veiculo));
        assertEquals(StatusVeiculo.EM_MANUTENCAO, veiculo.getStatus());
    }

    @Test
    @DisplayName("PLT-41 - rejeitar manutencao de veiculo em uso")
    void PLT_41_rejeitarManutencaoDeVeiculoEmUso() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, estacao);
        plataforma.iniciarViagem(usuario, veiculo, estacao);

        assertThrows(VeiculoIndisponivelException.class,
                () -> plataforma.enviarVeiculoParaManutencao(veiculo));
    }

    @Test
    @DisplayName("PLT-42 - recarregar veiculo eletrico cadastrado")
    void PLT_42_recarregarVeiculoEletricoCadastrado() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(20);
        plataforma.cadastrarVeiculo(veiculo, estacao);

        assertTrue(plataforma.recarregarVeiculo(veiculo));
        assertEquals(100, veiculo.getCargaBateria());
    }

    @Test
    @DisplayName("PLT-43 - rejeitar veiculo nulo para recarga")
    void PLT_43_rejeitarVeiculoNuloParaRecarga() {
        Plataforma plataforma = new Plataforma();

        assertThrows(IllegalArgumentException.class, () -> plataforma.recarregarVeiculo(null));
    }

    @Test
    @DisplayName("PLT-44 - recusar recarga de veiculo nao cadastrado")
    void PLT_44_recusarRecargaDeVeiculoNaoCadastrado() {
        Plataforma plataforma = new Plataforma();
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(20);

        assertFalse(plataforma.recarregarVeiculo(veiculo));
        assertEquals(80, veiculo.getCargaBateria());
    }

    @Test
    @DisplayName("PLT-45 - recusar recarga de veiculo mecanico")
    void PLT_45_recusarRecargaDeVeiculoMecanico() {
        Plataforma plataforma = new Plataforma();
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, estacao);

        assertFalse(plataforma.recarregarVeiculo(veiculo));
    }

    @Test
    @DisplayName("PLT-46 - rejeitar recarga de veiculo em uso")
    void PLT_46_rejeitarRecargaDeVeiculoEmUso() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao estacao = novaEstacao(1);
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        plataforma.cadastrarVeiculo(veiculo, estacao);
        plataforma.iniciarViagem(usuario, veiculo, estacao);

        assertThrows(VeiculoIndisponivelException.class,
                () -> plataforma.recarregarVeiculo(veiculo));
    }

    @Test
    @DisplayName("PLT-47 - preservar veiculo com viagem em andamento")
    void PLT_47_preservarVeiculoComViagemEmAndamento() {
        Plataforma plataforma = plataformaComPlanoAvulso();
        Usuario usuario = novoUsuario("12345678900", new PlanoAvulso());
        plataforma.cadastrarUsuario(usuario);
        Estacao estacao = novaEstacao(1);
        BicicletaMecanica veiculo = novaBicicleta();
        plataforma.cadastrarVeiculo(veiculo, estacao);
        plataforma.iniciarViagem(usuario, veiculo, estacao);

        assertFalse(plataforma.removerVeiculo(veiculo));
        assertSame(veiculo, plataforma.buscarVeiculoPorId(veiculo.getCodigo()));
        assertEquals(StatusVeiculo.EM_USO, veiculo.getStatus());
    }

    private static Plataforma plataformaComPlanoAvulso() {
        Plataforma plataforma = new Plataforma();
        plataforma.cadastrarPlano(new PlanoAvulso());
        return plataforma;
    }

    private static Usuario novoUsuario(String cpf, Plano plano) {
        Usuario usuario = new Usuario(cpf, "Ana Silva", "ana@example.com", "11999999999", plano);
        usuario.getCarteira().recarregar(10.00);
        return usuario;
    }

    private static Estacao novaEstacao(int quantidadeVagas) {
        return new Estacao("Central", quantidadeVagas, "12345678",
                "Rua A", "10", "Centro", "Cidade", "SC");
    }

    private static BicicletaMecanica novaBicicleta() {
        return new BicicletaMecanica("Urbana");
    }

    private static Viagem registrarViagem(Plataforma plataforma, String cpf,
                                          Veiculo veiculo, boolean encerrar) {
        Usuario usuario = novoUsuario(cpf, new PlanoAvulso());
        assertTrue(plataforma.cadastrarUsuario(usuario));

        Estacao partida = novaEstacao(2);
        assertTrue(plataforma.cadastrarVeiculo(veiculo, partida));
        assertTrue(plataforma.iniciarViagem(usuario, veiculo, partida));

        if (!encerrar) {
            return usuario.getViagemEmAndamento();
        }

        Estacao chegada = novaEstacao(2);
        assertTrue(plataforma.cadastrarEstacao(chegada));
        return plataforma.encerrarViagem(usuario, chegada);
    }

    private static class PlanoTeste extends Plano {
        PlanoTeste(String nome, double valor) {
            super(nome, valor);
        }

        @Override
        public double calcularViagem(Veiculo veiculo, Long minutos) {
            return 0.0;
        }
    }
}
