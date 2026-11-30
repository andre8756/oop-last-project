package model;

import java.io.Serializable;
import java.math.BigDecimal;

public final class ResumoFaturamento implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long quantidadeViagens;
    private final BigDecimal valorArrecadado;

    public ResumoFaturamento(long quantidadeViagens, BigDecimal valorArrecadado) {
        if (quantidadeViagens < 0) {
            throw new IllegalArgumentException("A quantidade de viagens não pode ser negativa.");
        }
        if (valorArrecadado == null || valorArrecadado.signum() < 0) {
            throw new IllegalArgumentException("O valor arrecadado não pode ser nulo ou negativo.");
        }

        this.quantidadeViagens = quantidadeViagens;
        this.valorArrecadado = valorArrecadado;
    }

    public long getQuantidadeViagens() {
        return quantidadeViagens;
    }

    public BigDecimal getValorArrecadado() {
        return valorArrecadado;
    }
}
