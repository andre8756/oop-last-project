package model;

import model.Enums.TipoVeiculo;
import model.Exceptions.ContaInativaException;
import model.Exceptions.PeriodoFaturamentoInvalidoException;
import model.Exceptions.PlanoEmUsoException;
import model.Exceptions.UsuarioComViagemEmAndamentoException;
import model.Exceptions.ViagemNaoEstaEmAndamentoException;
import model.Enums.StatusVeiculo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

public class Plataforma implements Serializable {

    private static final long serialVersionUID = 1L;

    private ArrayList<Veiculo> veiculos;
    private ArrayList<Usuario> usuarios;
    private ArrayList<Estacao> estacoes;
    private ArrayList<Plano> planos;

    public Plataforma(){
        veiculos = new ArrayList<>();
        usuarios = new ArrayList<>();
        estacoes = new ArrayList<>();
        planos = new ArrayList<>();
    }

    // ======================= VEICULOS =======================

    public boolean enviarVeiculoParaManutencao(Veiculo veiculo) {

        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo.");
        }

        Veiculo cadastrado = buscarVeiculoPorId(veiculo.getCodigo());

        if (cadastrado != veiculo) {
            return false;
        }

        if (veiculo.getStatus() == StatusVeiculo.EM_MANUTENCAO) {
            return false;
        }

        veiculo.enviarManutencao();

        return true;
    }

    public boolean devolverVeiculoParaOperacao(Veiculo veiculo) {

        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo.");
        }

        Veiculo cadastrado = buscarVeiculoPorId(veiculo.getCodigo());

        if (cadastrado != veiculo) {
            return false;
        }

        // Lança exceção se o veículo não estiver em manutenção.
        veiculo.retornarDaManutencao();

        return true;
    }

    public boolean recarregarVeiculo(Veiculo veiculo) {

        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo.");
        }

        Veiculo cadastrado = buscarVeiculoPorId(veiculo.getCodigo());

        if (cadastrado != veiculo) {
            return false;
        }

        // Somente veículos elétricos possuem bateria.
        if (!(veiculo instanceof Eletrico eletrico)) {
            return false;
        }

        eletrico.recarregar();

        return true;
    }

    public boolean cadastrarVeiculo(Veiculo veiculo, Estacao estacao) {
        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo.");
        }
        if (estacao == null) {
            throw new IllegalArgumentException("Estação não pode ser nula.");
        }
        if (buscarVeiculoPorId(veiculo.getCodigo()) != null) {
            return false;
        }

        Estacao estacaoCadastrada = buscarEstacaoPorCodigo(estacao.getCodigo());
        if (estacaoCadastrada != null && estacaoCadastrada != estacao) {
            return false;
        }

        // Só registra o veículo na plataforma se a estação conseguir estacioná-lo.
        if (!estacao.estacionarVeiculo(veiculo)) {
            return false;
        }

        veiculos.add(veiculo);
        if (estacaoCadastrada == null) {
            estacoes.add(estacao);
        }
        return true;
    }

    public boolean removerVeiculo(Veiculo veiculo) {
        if (veiculo == null) {
            return false;
        }

        Veiculo cadastrado = buscarVeiculoPorId(veiculo.getCodigo());
        if (cadastrado == null || cadastrado != veiculo
                || veiculo.getStatus() == StatusVeiculo.EM_USO) {
            return false;
        }

        for (Estacao estacao : estacoes) {
            if (estacao.possuiVeiculo(veiculo.getCodigo())) {
                if (!estacao.desativarVeiculo(veiculo)) {
                    return false;
                }
                break;
            }
        }

        return veiculos.remove(veiculo);
    }

    // Estação onde o veículo está estacionado (null se estiver em viagem)
    public Estacao buscarEstacaoDoVeiculo(Veiculo veiculo) {
        if (veiculo == null) {
            return null;
        }

        for (Estacao estacao : estacoes) {
            if (estacao.possuiVeiculo(veiculo.getCodigo())) {
                return estacao;
            }
        }
        return null;
    }

    public Veiculo buscarVeiculoPorId(int codigo) {
        for (Veiculo veiculo : veiculos) {
            if (veiculo.getCodigo() == codigo) {
                return veiculo;
            }
        }
        return null;
    }

    public ArrayList <Veiculo> getVeiculos(){
        return new ArrayList<>(veiculos);
    }

    // ======================= USUARIOS =======================

    public boolean cadastrarUsuario(Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }

        if (buscarUsuarioPorCpf(usuario.getCpf()) != null) {
            throw new IllegalArgumentException("Usuário já registrado na plataforma!");
        }

        Plano planoCadastrado =
                buscarPlanoPorNome(usuario.getPlano().getNome());

        // vai associar o usuario ao plano oficial
        if (planoCadastrado == null) {
            return false;
        }

        usuario.setPlano(planoCadastrado);

        return usuarios.add(usuario);}

    public boolean removerUsuario(Usuario usuario) {
        if (usuario == null) {
            return false;
        }

        Usuario usuarioCadastrado = buscarUsuarioPorCpf(usuario.getCpf());
        if (usuarioCadastrado == null || usuarioCadastrado != usuario
                || !usuarioCadastrado.isContaAtiva()) {
            return false;
        }
        if (usuarioCadastrado.possuiViagemEmAndamento()) {
            throw new UsuarioComViagemEmAndamentoException(
                    "Não é possível remover um usuário com viagem em andamento.");
        }

        usuario.setContaAtiva(false);
        return true;
    }

    public Usuario buscarUsuarioPorCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("CPF não pode ser nulo ou vazio.");
        }

        for (Usuario usuario : usuarios) {
            if (usuario.getCpf().equals(cpf)) {
                return usuario;
            }
        }
        return null;
    }

    public void reativarUsuario(Usuario usuario){

        if(usuario == null || !usuarios.contains(usuario)){
            throw new IllegalArgumentException("Usuário não encontrado, não foi possível reativar a conta!");
        }

        if(usuario.isContaAtiva()){
            throw new IllegalStateException("Usuário já possui a conta ativa");
        }

        buscarUsuarioPorCpf(usuario.getCpf()).setContaAtiva(true);

    }


    public ArrayList <Usuario> getUsuarios(){
        return new ArrayList<>(usuarios);
    }

    // ======================= ESTACOES =======================

    public boolean cadastrarEstacao(Estacao estacao) {
        if (estacao == null) {
            throw new IllegalArgumentException("Estação não pode ser nula.");
        }
        if (buscarEstacaoPorCodigo(estacao.getCodigo()) != null) {
            return false;
        }
        return estacoes.add(estacao);
    }

    public boolean removerEstacao(Estacao estacao) {
        if (estacao == null) {
            return false;
        }

        Estacao estacaoCadastrada = buscarEstacaoPorCodigo(estacao.getCodigo());
        if (estacaoCadastrada == null
                || estacaoCadastrada != estacao
                || estacaoCadastrada.getQuantidadeVeiculos() > 0) {
            return false;
        }

        return estacoes.remove(estacaoCadastrada);
    }

    private Estacao buscarEstacaoPorCodigo(int codigo) {
        for (Estacao estacao : estacoes) {
            if (estacao.getCodigo() == codigo) {
                return estacao;
            }
        }
        return null;
    }

    public ArrayList <Estacao> getEstacoes(){
        return new ArrayList<>(estacoes);
    }

    // ======================= PLANOS =======================

    public boolean cadastrarPlano(Plano plano) {
        if (plano == null) {
            throw new IllegalArgumentException("model.Plano não pode ser nulo.");
        }

        for (Plano planoCadastrado : planos) {
            if (planoCadastrado.getNome().equalsIgnoreCase(plano.getNome())) {
                return false;
            }
        }

        return planos.add(plano);
    }

    public boolean removerPlano(Plano plano) {
        if (plano == null) {
            return false;
        }

        Plano planoCadastrado = buscarPlanoPorNome(plano.getNome());
        if (planoCadastrado == null || !planos.contains(planoCadastrado)) {
            throw new IllegalArgumentException("Não foi possivel remover o plano, pois ele não foi encontrado");
        }

        // Não remove um plano que ainda está associado a algum usuário.
        for (Usuario usuario : usuarios) {
            if (usuario.getPlano().getNome().equalsIgnoreCase(planoCadastrado.getNome())) {
                throw new PlanoEmUsoException(
                        "Não é possível remover um plano associado a usuários.");
            }
        }

        return planos.remove(planoCadastrado);
    }

    private Plano buscarPlanoPorNome(String nome) {
        for (Plano plano : planos) {
            if (plano.getNome().equalsIgnoreCase(nome)) {
                return plano;
            }
        }
        return null;
    }

    public ArrayList <Plano> getPlanos(){
        return new ArrayList<>(planos);
    }

    // ======================= VIAGENS =======================

    public boolean iniciarViagem(Usuario usuario, Veiculo veiculo, Estacao estacaoPartida) {
        return iniciarViagem(usuario, veiculo, estacaoPartida, LocalDateTime.now());
    }

    // Inicia a viagem na data/hora informada
    public boolean iniciarViagem(Usuario usuario, Veiculo veiculo, Estacao estacaoPartida, LocalDateTime dataInicio) {
        if (usuario == null || veiculo == null || estacaoPartida == null) {
            throw new IllegalArgumentException("Usuário, veículo e estação devem ser informados.");
        }

        if(!usuario.isContaAtiva()) {
            throw new ContaInativaException(
                    "Não é possível iniciar uma viagem com a conta inativa.");
        }

        if(!estacoes.contains(estacaoPartida)) {
            throw new IllegalArgumentException("Não foi possvíel inicar a viagem, pois a estação de partida não foi encontrada");
        }

        Usuario usuarioCadastrado = buscarUsuarioPorCpf(usuario.getCpf());
        Veiculo veiculoCadastrado = buscarVeiculoPorId(veiculo.getCodigo());
        Estacao estacaoCadastrada = buscarEstacaoPorCodigo(estacaoPartida.getCodigo());

        // Garante que os objetos recebidos são os próprios objetos administrados pela plataforma.
        if (usuarioCadastrado != usuario || veiculoCadastrado != veiculo || estacaoCadastrada != estacaoPartida) {
            return false;
        }

        return usuario.iniciarViagem(veiculo, estacaoPartida, dataInicio);
    }

    public Viagem encerrarViagem(Usuario usuario, Estacao estacaoChegada) {
        return encerrarViagem(usuario, estacaoChegada, null);
    }

    // Encerra a viagem na data/hora informada (null = agora)
    public Viagem encerrarViagem(Usuario usuario, Estacao estacaoChegada, LocalDateTime dataFim) {
        if (usuario == null || estacaoChegada == null) {
            throw new IllegalArgumentException("Usuário e estação de chegada devem ser informados.");
        }

        // Garante que são os próprios objetos administrados pela plataforma
        if (buscarUsuarioPorCpf(usuario.getCpf()) != usuario) {
            throw new IllegalArgumentException("Usuário não encontrado na plataforma.");
        }

        if (buscarEstacaoPorCodigo(estacaoChegada.getCodigo()) != estacaoChegada) {
            throw new IllegalArgumentException("A estação de chegada não foi encontrada na plataforma.");
        }

        Viagem viagem = usuario.getViagemEmAndamento();
        if (viagem == null) {
            throw new ViagemNaoEstaEmAndamentoException(
                    "O usuário não possui uma viagem em andamento para encerrar.");
        }

        if (dataFim == null) {
            viagem.encerrarViagem(estacaoChegada);
        } else {
            viagem.encerrarViagem(estacaoChegada, dataFim);
        }
        return viagem;
    }

    private boolean existeViagemEmAndamento(Veiculo veiculo) {
        for (Usuario usuario : usuarios) {
            for (Viagem viagem : usuario.getViagens()) {
                if (viagem.isEmAndamento()
                        && viagem.getVeiculo().getCodigo() == veiculo.getCodigo()) {
                    return true;
                }
            }
        }
        return false;
    }

    public ArrayList<Viagem> getViagens() {
        ArrayList<Viagem> todasAsViagens = new ArrayList<>();

        for (Usuario usuario : usuarios) {
            todasAsViagens.addAll(usuario.getViagens());
        }

        return todasAsViagens;
    }

    public RelatorioFaturamento consultarFaturamento(LocalDate dataInicial, LocalDate dataFinal) {
        if (dataInicial == null || dataFinal == null) {
            throw new PeriodoFaturamentoInvalidoException(
                    "As datas inicial e final do faturamento devem ser informadas.");
        }
        if (dataInicial.isAfter(dataFinal)) {
            throw new PeriodoFaturamentoInvalidoException(
                    "A data inicial do faturamento não pode ser posterior à data final.");
        }

        Map<TipoVeiculo, Long> quantidades = new EnumMap<>(TipoVeiculo.class);
        Map<TipoVeiculo, BigDecimal> valores = new EnumMap<>(TipoVeiculo.class);
        for (TipoVeiculo tipo : TipoVeiculo.values()) {
            quantidades.put(tipo, 0L);
            valores.put(tipo, BigDecimal.ZERO);
        }

        long quantidadeTotal = 0;
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (Viagem viagem : getViagens()) {
            if (viagem.isEmAndamento()) {
                continue;
            }

            LocalDate dataEncerramento = viagem.getDataFim().toLocalDate();
            if (dataEncerramento.isBefore(dataInicial) || dataEncerramento.isAfter(dataFinal)) {
                continue;
            }

            TipoVeiculo tipo = switch (viagem.getVeiculo().getTipo()) {
                case BicicletaMecanica.TIPO -> TipoVeiculo.BICICLETA_MECANICA;
                case BicicletaEletrica.TIPO -> TipoVeiculo.BICICLETA_ELETRICA;
                case PatineteEletrico.TIPO -> TipoVeiculo.PATINETE_ELETRICO;
                default -> throw new IllegalStateException(
                        "Tipo de veículo não reconhecido: " + viagem.getVeiculo().getTipo());
            };
            BigDecimal valorViagem = BigDecimal.valueOf(viagem.getValorTotal());

            quantidades.put(tipo, quantidades.get(tipo) + 1);
            valores.put(tipo, valores.get(tipo).add(valorViagem));
            quantidadeTotal++;
            valorTotal = valorTotal.add(valorViagem);
        }

        Map<TipoVeiculo, ResumoFaturamento> resumoPorTipo = new EnumMap<>(TipoVeiculo.class);
        for (TipoVeiculo tipo : TipoVeiculo.values()) {
            resumoPorTipo.put(tipo, new ResumoFaturamento(
                    quantidades.get(tipo), valores.get(tipo)));
        }

        return new RelatorioFaturamento(resumoPorTipo, quantidadeTotal, valorTotal);
    }
}
