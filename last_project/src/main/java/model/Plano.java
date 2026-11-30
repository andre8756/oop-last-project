package model;

import java.io.Serializable;

public abstract class Plano implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private double valor;

    public Plano(String nome, double valor) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Erro: Nome do plano inválido");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("Erro: Valor do plano inválido");
        }
        this.nome = nome;
        this.valor = valor;
    }

    public double calcularMensalidade(){
        return getValor();
    }

    public abstract double calcularViagem(Veiculo veiculo, Long minutos);

    public String getNome() {
        return nome;
    }

    public double getValor() {
        return valor;
    }

    /**
     * Usado pelos componentes de tela (ex.: JComboBox) para exibir o nome
     * do plano em vez da referência padrão do objeto.
     */
    @Override
    public String toString() {
        return nome;
    }
}