import java.util.ArrayList;
import java.util.List;

public class Plataforma {

    private ArrayList<Veiculo> veiculos;
    private ArrayList<Usuario> usuarios;
    private ArrayList<Estacao> estacoes = new ArrayList<>();
    private ArrayList<Plano> planos = new ArrayList<>();

    Plataforma(){
        veiculos = new ArrayList<>();
        usuarios = new ArrayList<>();
        estacoes = new ArrayList<>();
        planos = new ArrayList<>();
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

    public Veiculo buscarVeiculoPorId(int codigo) {
        for (Veiculo veiculo : veiculos) {
            if (veiculo.getCodigo() == codigo) {
                return veiculo;
            }
        }
        return null;
    }

    public List getVeiculos(){
        return List.copyOf(veiculos);
    }

    // ======================= USUARIOS =======================

    public boolean cadastrarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }

        if (buscarUsuarioPorCpf(usuario.getCpf()) != null) {
            return false;
        }

        return usuarios.add(usuario);
    }

    public boolean removerUsuario(Usuario usuario) {
        if (usuario == null) {
            return false;
        }

        Usuario usuarioCadastrado = buscarUsuarioPorCpf(usuario.getCpf());
        if (usuarioCadastrado == null
                || usuarioCadastrado != usuario
                || usuarioCadastrado.possuiViagemEmAndamento()) {
            return false;
        }

        return usuarios.remove(usuarioCadastrado);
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


    public List getUsuarios(){
        return List.copyOf(usuarios);
    }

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

    public List getEstacaos(){
        return List.copyOf(estacoes);
    }

    // ======================= PLANOS =======================

    public boolean cadastrarPlano(Plano plano) {
        if (plano == null) {
            throw new IllegalArgumentException("Plano não pode ser nulo.");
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
        if (planoCadastrado == null) {
            return false;
        }

        // Não remove um plano que ainda está associado a algum usuário.
        for (Usuario usuario : usuarios) {
            if (usuario.getPlano().getNome().equalsIgnoreCase(planoCadastrado.getNome())) {
                return false;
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


    public List <Plano> getPlanos(){
        return List.copyOf(planos);
    }

    // ======================= VIAGENS =======================

    public boolean iniciarViagem(Usuario usuario, Veiculo veiculo, Estacao estacaoPartida) {
        if (usuario == null || veiculo == null || estacaoPartida == null) {
            throw new IllegalArgumentException("Usuário, veículo e estação devem ser informados.");
        }

        Usuario usuarioCadastrado = buscarUsuarioPorCpf(usuario.getCpf());
        Veiculo veiculoCadastrado = buscarVeiculoPorId(veiculo.getCodigo());
        Estacao estacaoCadastrada = buscarEstacaoPorCodigo(estacaoPartida.getCodigo());

        // Garante que os objetos recebidos são os próprios objetos administrados pela plataforma.
        if (usuarioCadastrado != usuario || veiculoCadastrado != veiculo || estacaoCadastrada != estacaoPartida) {
            return false;
        }

        return usuario.iniciarViagem(veiculo, estacaoPartida);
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

}
