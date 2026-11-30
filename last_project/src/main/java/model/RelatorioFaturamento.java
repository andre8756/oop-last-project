package model;

import model.Enums.TipoVeiculo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class RelatorioFaturamento implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<TipoVeiculo, ResumoFaturamento> resumoPorTipo;
    private final long quantidadeTotal;
    private final BigDecimal valorTotal;

    public RelatorioFaturamento(Map<TipoVeiculo, ResumoFaturamento> resumoPorTipo,
                                long quantidadeTotal,
                                BigDecimal valorTotal) {
        if (resumoPorTipo == null) {
            throw new IllegalArgumentException("O resumo por tipo não pode ser nulo.");
        }
        if (quantidadeTotal < 0) {
            throw new IllegalArgumentException("A quantidade total não pode ser negativa.");
        }
        if (valorTotal == null || valorTotal.signum() < 0) {
            throw new IllegalArgumentException("O valor total não pode ser nulo ou negativo.");
        }

        EnumMap<TipoVeiculo, ResumoFaturamento> copia =
                new EnumMap<>(TipoVeiculo.class);
        copia.putAll(resumoPorTipo);
        this.resumoPorTipo = Collections.unmodifiableMap(copia);
        this.quantidadeTotal = quantidadeTotal;
        this.valorTotal = valorTotal;
    }

    public Map<TipoVeiculo, ResumoFaturamento> getResumoPorTipo() {
        return resumoPorTipo;
    }

    public long getQuantidadeTotal() {
        return quantidadeTotal;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }
}
