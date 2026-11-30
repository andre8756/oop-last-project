package model;

import model.Enums.TipoVeiculo;

public class BicicletaMecanica extends Veiculo {
    private static final long serialVersionUID = 1L;

    public static final double TAXA_DESBLOQUEIO = 1.00;
    public static final double VALOR_MINUTO = 0.15;
    public static final String TIPO = "Bicicleta mecânica";

    public BicicletaMecanica(String modelo) {
        super(modelo);
    }

    @Override
    public double taxaDesbloqueio() {
        return TAXA_DESBLOQUEIO;
    }

    @Override
    public double valorMinuto() {
        return VALOR_MINUTO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public TipoVeiculo getCategoria() {
        return TipoVeiculo.BICICLETA_MECANICA;
    }

}
