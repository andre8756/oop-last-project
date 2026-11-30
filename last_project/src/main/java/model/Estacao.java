package model;

import model.Enums.StatusVeiculo;
import model.Exceptions.EstacaoSemVagasException;

import java.io.Serializable;
import java.util.ArrayList;

public class Estacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private int codigo;
    private static int contadorEstacao = 0;
    private String nome;
    private int quantidadeVagas;
    private String cep;
    private String rua;
    private String numero;
    private String bairro;
    private String cidade;
    private String estado;
    private ArrayList<Veiculo> frota = new ArrayList<>();

    public Estacao(String nome, int quantidadeVagas, String cep, String rua,
                   String numero, String bairro, String cidade, String estado) {
        setNome(nome);
        setQuantidadeVagas(quantidadeVagas);
        setCep(cep);
        setRua(rua);
        setNumero(numero);
        setBairro(bairro);
        setCidade(cidade);
        setEstado(estado);

        contadorEstacao++;
        codigo = contadorEstacao;
    }

    public boolean estacionarVeiculo(Veiculo veiculo) {
        if (veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser nulo!");
        }

        if (frota.contains(veiculo)) {
            return false;
        }

        if (!possuiVagaDisponivel()) {
            throw new EstacaoSemVagasException(
                    "A estação não possui vagas disponíveis.");
        }

        veiculo.disponibilizarVeiculo();
        return frota.add(veiculo);
    }

    public Veiculo procurarVeiculo(int codigo) {
        for (Veiculo veiculo : frota) {
            if (veiculo.getCodigo() == codigo) {
                return veiculo;
            }
        }
        return null;
    }

    // Remove o veículo da estação quando uma viagem é iniciada.
    public boolean removerVeiculo(Veiculo veiculo) {
        if (veiculo == null || !frota.contains(veiculo)) {
            throw new IllegalArgumentException(
                    "Veículo não pode ser removido pois não foi encontrado.");
        }

        veiculo.utilizarVeiculo();
        frota.remove(veiculo);
        return true;
    }

    // Desativa um veículo, removendo-o da estação.
    public boolean desativarVeiculo(Veiculo veiculo) {
        if (veiculo == null || !frota.contains(veiculo)) {
            throw new IllegalArgumentException(
                    "Veículo não pode ser removido pois não foi encontrado.");
        }

        frota.remove(veiculo);
        return true;
    }

    public boolean removerVeiculo(int codigo) {
        Veiculo veiculo = procurarVeiculo(codigo);
        return removerVeiculo(veiculo);
    }

    public boolean desativarVeiculo(int codigo) {
        Veiculo veiculo = procurarVeiculo(codigo);
        return desativarVeiculo(veiculo);
    }

    public int getCodigo() {
        return codigo;
    }

    public static int getContadorEstacao() {
        return contadorEstacao;
    }

    public static void atualizarContador(int codigo) {
        contadorEstacao = Math.max(contadorEstacao, codigo);
    }

    public String getNome() {
        return nome;
    }

    private void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo Nome da model.Estacao não pode estar vazio!");
        }
        this.nome = nome;
    }

    public int getQuantidadeVagas() {
        return quantidadeVagas;
    }

    private void setQuantidadeVagas(int quantidadeVagas) {
        if (quantidadeVagas <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade de vagas em uma estacao precisa ser maior que zero!");
        }
        this.quantidadeVagas = quantidadeVagas;
    }

    public String getCep() {
        return cep;
    }

    private void setCep(String cep) {
        if (cep == null || cep.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo CEP da model.Estacao não pode estar vazio!");
        }

        String cepLimpo = cep.replace("-", "").trim();
        if (!cepLimpo.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "O CEP deve conter exatamente 8 dígitos numéricos!");
        }
        this.cep = cepLimpo;
    }

    public String getRua() {
        return rua;
    }

    private void setRua(String rua) {
        if (rua == null || rua.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo Rua da model.Estacao não pode estar vazio!");
        }
        this.rua = rua;
    }

    public String getNumero() {
        return numero;
    }

    private void setNumero(String numero) {
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo Numero da model.Estacao não pode estar vazio!");
        }
        this.numero = numero;
    }

    public String getBairro() {
        return bairro;
    }

    private void setBairro(String bairro) {
        if (bairro == null || bairro.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo Bairro da model.Estacao não pode estar vazio!");
        }
        this.bairro = bairro;
    }

    public String getCidade() {
        return cidade;
    }

    private void setCidade(String cidade) {
        if (cidade == null || cidade.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo Cidade da model.Estacao não pode estar vazio!");
        }
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    private void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            throw new IllegalArgumentException(
                    "O campo Estado da model.Estacao não pode estar vazio!");
        }

        if (!estado.trim().matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException(
                    "O Estado deve ser informado como sigla de 2 letras (ex.: SC)!");
        }
        this.estado = estado.trim().toUpperCase();
    }

    public ArrayList<Veiculo> getFrota() {
        return new ArrayList<>(frota);
    }

    // Mantido da implementação do fork: lista apenas veículos disponíveis.
    public ArrayList<Veiculo> getVeiculosDisponiveis() {
        ArrayList<Veiculo> disponiveis = new ArrayList<>();
        for (Veiculo veiculo : frota) {
            if (veiculo.getStatus() == StatusVeiculo.DISPONIVEL) {
                disponiveis.add(veiculo);
            }
        }
        return disponiveis;
    }

    public boolean possuiVeiculo(int codigo) {
        return procurarVeiculo(codigo) != null;
    }

    public boolean possuiVagaDisponivel() {
        return frota.size() < quantidadeVagas;
    }

    public int getQuantidadeVeiculos() {
        return frota.size();
    }

    public String getEndereco() {
        return String.format("%s, %s - %s, %s/%s - CEP %s",
                rua, numero, bairro, cidade, estado, formatarCep());
    }

    public void atualizarDados(
            String nome,
            int quantidadeVagas,
            String cep,
            String rua,
            String numero,
            String bairro,
            String cidade,
            String estado) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome inválido!");
        }

        if (quantidadeVagas <= 0) {
            throw new IllegalArgumentException("Quantidade de vagas inválida!");
        }

        if (quantidadeVagas < frota.size()) {
            throw new IllegalArgumentException(
                    "Não é possível reduzir as vagas abaixo da quantidade de veículos estacionados!");
        }

        if (cep == null || cep.isBlank()
                || !cep.replace("-", "").trim().matches("\\d{8}")) {
            throw new IllegalArgumentException("CEP inválido!");
        }

        if (rua == null || rua.isBlank()
                || numero == null || numero.isBlank()
                || bairro == null || bairro.isBlank()
                || cidade == null || cidade.isBlank()) {
            throw new IllegalArgumentException("Preencha todos os campos do endereço!");
        }

        if (estado == null || !estado.trim().matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException("Estado inválido!");
        }

        setNome(nome);
        setQuantidadeVagas(quantidadeVagas);
        setCep(cep);
        setRua(rua);
        setNumero(numero);
        setBairro(bairro);
        setCidade(cidade);
        setEstado(estado);
    }

    private String formatarCep() {
        return cep.substring(0, 5) + "-" + cep.substring(5);
    }
}
