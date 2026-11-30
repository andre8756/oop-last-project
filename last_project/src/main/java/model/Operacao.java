package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

public class Operacao implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final LocalDateTime data;
    private final double valor;
    private final boolean entrada;
    private final double saldoApos;
    private final String descricao;
    private final int codigoViagem;

    public Operacao(double valor, boolean entrada, double saldoApos) {
        this(valor, entrada, saldoApos, LocalDateTime.now(),
                entrada ? "Recarga" : "Débito", 0);
        if (valor <= 0) {
            throw new IllegalArgumentException("Erro: Valor da operação inválido");
        }
    }

    Operacao(double valor, boolean entrada, double saldoApos, LocalDateTime data,
             String descricao, int codigoViagem) {
        if (valor < 0 || data == null || descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Dados da operação inválidos.");
        }
        this.id = UUID.randomUUID();
        this.data = data;
        this.valor = valor;
        this.entrada = entrada;
        this.saldoApos = saldoApos;
        this.descricao = descricao;
        this.codigoViagem = codigoViagem;
    }

    public UUID getId() {
        return id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public double getValor() {
        return valor;
    }

    public boolean isEntrada() {
        return entrada;
    }

    public double getSaldoApos() {
        return saldoApos;
    }

    public String getDescricao() {
        if (descricao == null) {
            return entrada ? "Recarga" : "Débito";
        }
        return descricao;
    }

    public int getCodigoViagem() {
        return codigoViagem;
    }
}
