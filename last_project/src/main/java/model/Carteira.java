package model;

import model.Exceptions.SaldoInsuficienteException;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class Carteira implements Extratavel, Serializable {
    private static final long serialVersionUID = 1L;

    private double saldo;
    private ArrayList<Operacao> operacoes;
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    public Carteira() {
        this.saldo = 0;
        this.operacoes = new ArrayList<>();
    }

    public Carteira(double saldoInicial) {
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("Erro: Saldo inicial inválido");
        }
        this.saldo = saldoInicial;
        this.operacoes = new ArrayList<>();
    }

    public boolean recarregar(double valor){
        if (valor <= 0){
            throw new IllegalArgumentException("Erro: Valor de recarga inválido");
        }
        saldo += valor;
        operacoes.add(new Operacao(valor, true, saldo, LocalDateTime.now(),
                "Recarga", 0));
        return true;
    }

    public boolean debitar(double valor){
        if (valor <= 0){
            throw new IllegalArgumentException("Erro: Valor de debito inválido");
        }
        if (valor > saldo) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente para realizar o débito.");
        }
        saldo-= valor;
        operacoes.add(new Operacao(valor, false, saldo, LocalDateTime.now(),
                "Débito", 0));
        return true;
    }

    public void debitar(double valor, LocalDateTime data, String descricao) {
        if (valor <= 0) {
            throw new IllegalArgumentException("Erro: Valor de debito inválido");
        }
        if (valor > saldo) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente para realizar o débito.");
        }
        if (data == null || descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Data e descrição do débito são obrigatórias.");
        }
        saldo -= valor;
        operacoes.add(new Operacao(valor, false, saldo, data, descricao, 0));
    }

    public void registrarViagem(double valor, LocalDateTime data,
                                int codigoViagem, String descricao) {
        if (valor < 0 || data == null || codigoViagem <= 0
                || descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Dados do débito de viagem inválidos.");
        }
        if (valor > saldo) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente para realizar o débito.");
        }
        saldo -= valor;
        operacoes.add(new Operacao(valor, false, saldo, data, descricao, codigoViagem));
    }

    public ArrayList<Operacao> getOperacoes() {
        return new ArrayList<>(operacoes);
    }

    public double getSaldo() {
        return saldo;
    }

    @Override
    public List<String> gerarExtrato() {
        ArrayList<Operacao> ordenadas = new ArrayList<>(operacoes);
        ordenadas.sort(Comparator.comparing(Operacao::getData));

        double saldoInicial = saldo;
        for (Operacao operacao : operacoes) {
            saldoInicial -= operacao.isEntrada()
                    ? operacao.getValor()
                    : -operacao.getValor();
        }

        List<String> extrato = new ArrayList<>();
        double saldoCalculado = saldoInicial;
        for (int i = 0; i < ordenadas.size(); i++) {
            Operacao operacao = ordenadas.get(i);
            saldoCalculado += operacao.isEntrada()
                    ? operacao.getValor()
                    : -operacao.getValor();
            String tipoLancamento = operacao.isEntrada()
                    ? operacao.getDescricao() + " - Crédito"
                    : operacao.getDescricao().equals("Débito")
                    ? "Débito" : operacao.getDescricao() + " - Débito";
            extrato.add(String.format(Locale.forLanguageTag("pt-BR"),
                    "%d - %s - %s R$ %.2f - Saldo: R$ %.2f",
                    i + 1,
                    operacao.getData().format(FORMATO_DATA_HORA),
                    tipoLancamento,
                    operacao.getValor(),
                    saldoCalculado));
        }
        return extrato;
    }
}

