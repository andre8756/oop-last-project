package model.Exceptions;

public class SaldoInsuficienteException extends RegraNegocioException {
    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
