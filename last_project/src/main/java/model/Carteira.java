package model;

import model.Exceptions.SaldoInsuficienteException;

import java.io.Serializable;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Carteira implements Extratavel, Serializable {
    private static final long serialVersionUID = 1L;

    private double saldo;
    private ArrayList<Operacao> operacoes;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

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
        operacoes.add(new Operacao(valor, true, saldo));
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
        operacoes.add(new Operacao(valor, false, saldo));
        return true;
    }

    public double getSaldo() {
        return saldo;
    }

    @Override
    public List<String> gerarExtrato() {
        List<String> extrato = new ArrayList<>();
        int indice = 0;
        for (Operacao operacao : operacoes){
            indice+=1;
            extrato.add(new StringBuilder()
                    .append(indice).append("- ID: ")
                    .append(operacao.getId())
                    .append(" - Data: ")
                    .append(operacao.getData().format(FORMATO_DATA))
                    .append(" - Hora: ")
                    .append(operacao.getData().format(FORMATO_HORA))
                    .append(" - Tipo: ")
                    .append(operacao.isEntrada() ? "Entrada" : "Saída")
                    .append(" - Valor: ")
                    .append(operacao.getValor())
                    .append(" - Valor após: ")
                    .append(operacao.getSaldoApos())
                    .toString());
        }
        return extrato;
    }
}

