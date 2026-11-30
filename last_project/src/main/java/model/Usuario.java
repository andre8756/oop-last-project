package model;

import model.Enums.StatusVeiculo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Usuario implements Extratavel, Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private String cpf;
    private String nome;
    private String email;
    private String telefone;
    private Carteira carteira;
    private Plano plano;
    private ArrayList<Viagem> viagens;
    private boolean contaAtiva;

    public Usuario(String cpf, String nome, String email, String telefone, Plano plano) {
        if (plano == null) {
            throw new IllegalArgumentException("Erro: model.Plano não pode ser nulo");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("Erro: CPF não pode ser nulo");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Erro: Nome não pode ser vazio");
        }
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Erro: E-mail inválido");
        }
        if (!telefoneValido(telefone)) {
            throw new IllegalArgumentException("Erro: Telefone inválido");
        }

        this.cpf = cpf;
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.carteira = new Carteira();
        this.plano = plano;
        this.viagens = new ArrayList<>();
        this.contaAtiva = true;
    }

    private static boolean telefoneValido(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            return true;
        }
        if (!telefone.matches("[0-9() .-]+")) {
            return false;
        }
        int quantidadeDigitos = telefone.replaceAll("\\D", "").length();
        return quantidadeDigitos == 10 || quantidadeDigitos == 11;
    }

    public boolean mudarPlano(Plano plano) {
        if (contaAtiva == false){
            throw new IllegalArgumentException("Não é possível mudar de plano com a conta do usuário inativa");
        }

        if(plano == this.plano){
            return false;
        }
        if (plano.getValor() > carteira.getSaldo()){
            return false;
        }
        if (plano.getValor() > 0) {
            if (!carteira.debitar(plano.getValor())) {
                return false;
            }
        }
        setPlano(plano);
        return true;
    }

    // traz a viagem que está em andamento atual
    public Viagem getViagemEmAndamento() {
        for (Viagem viagem : viagens) {
            if (viagem.isEmAndamento()) {
                return viagem;
            }
        }
        return null;
    }

    public boolean possuiViagemEmAndamento() {
        return getViagemEmAndamento() != null;
    }

    public boolean iniciarViagem(Veiculo veiculo, Estacao estacaoPartida) {
        return iniciarViagem(veiculo, estacaoPartida, LocalDateTime.now());
    }

    // Inicia a viagem na data/hora informada
    public boolean iniciarViagem(Veiculo veiculo, Estacao estacaoPartida, LocalDateTime dataInicio) {

        if (contaAtiva == false){
            throw new IllegalArgumentException("Não é possível inicar uma viagem com a conta do usuário inativa");
        }

        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo para iniciar uma viagem.");
        }
        if (estacaoPartida == null) {
            throw new IllegalArgumentException("Estação de partida não pode ser nula para iniciar uma viagem.");
        }
        if (carteira.getSaldo() < 5 || possuiViagemEmAndamento() || veiculo.getStatus() != StatusVeiculo.DISPONIVEL || (veiculo instanceof Eletrico eletrico && eletrico.getCargaBateria() < 20)) {
            return false;
        }

        Viagem viagem = new Viagem(this, veiculo, estacaoPartida, dataInicio);
        addViagem(viagem);
        return true;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Carteira getCarteira() {
        return carteira;
    }

    public Plano getPlano() {
        return plano;
    }

    public void setPlano(Plano plano) {
        if (plano == null) {
            throw new IllegalArgumentException("Erro: model.Plano não pode ser nulo");
        }
        this.plano = plano;
    }

    public ArrayList<Viagem> getViagens() {
        return new ArrayList<Viagem>(viagens);
    }

    @Override
    public List<String> gerarExtrato() {
        List<String> extrato = new ArrayList<>();
        int indice = 0;

        for (Viagem viagem : viagens) {
            indice++;
            boolean emAndamento = viagem.isEmAndamento();
            String dataFim = emAndamento
                    ? "Em andamento"
                    : viagem.getDataFim().format(FORMATO_DATA_HORA);
            String estacaoChegada = emAndamento
                    ? "Em andamento"
                    : viagem.getEstacaoChegada().getNome();
            String duracao = emAndamento
                    ? "Em andamento"
                    : viagem.calcularDuracao() + " minutos";
            String valorTotal = emAndamento
                    ? "Em andamento"
                    : String.valueOf(viagem.getValorTotal());

            extrato.add(new StringBuilder()
                    .append(indice).append("- Código: ")
                    .append(viagem.getCodigo())
                    .append(" - Início: ")
                    .append(viagem.getDataInicio().format(FORMATO_DATA_HORA))
                    .append(" - Fim: ")
                    .append(dataFim)
                    .append(" - Veículo: ")
                    .append(viagem.getVeiculo().getModelo())
                    .append(" (Código: ")
                    .append(viagem.getVeiculo().getCodigo())
                    .append(") - Partida: ")
                    .append(viagem.getEstacaoPartida().getNome())
                    .append(" - Chegada: ")
                    .append(estacaoChegada)
                    .append(" - Duração: ")
                    .append(duracao)
                    .append(" - Valor total: ")
                    .append(valorTotal)
                    .toString());
        }

        return extrato;
    }

    public void addViagem(Viagem viagem) {
        if(viagem == null){
            throw new IllegalArgumentException("Erro: model.Viagem inválida");
        }
        this.viagens.add(viagem);
    }

    public boolean isContaAtiva(){
        return contaAtiva;
    }

    public void setContaAtiva(boolean contaAtiva) {
        this.contaAtiva = contaAtiva;
    }

    /**
     * Atualiza os dados cadastrais do usuário (nome, e-mail e telefone),
     * validando antes de alterar qualquer atributo. O CPF e o plano não são
     * alterados por aqui: o CPF é a identidade do usuário (assim como o
     * código da {@link Estacao} não muda na edição) e a troca de plano é
     * tratada por {@link #mudarPlano(Plano)}, que tem regras próprias.
     *
     * @param nome      novo nome, não pode ser vazio
     * @param email     novo e-mail, opcional (pode ser nulo/vazio), mas se
     *                  informado precisa conter "@"
     * @param telefone  novo telefone, opcional, mas se informado precisa ter
     *                  10 ou 11 dígitos
     */
    public void atualizarDados(String nome, String email, String telefone) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Erro: Nome não pode ser vazio");
        }
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Erro: E-mail inválido");
        }
        if (!telefoneValido(telefone)) {
            throw new IllegalArgumentException("Erro: Telefone inválido");
        }

        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
    }
}