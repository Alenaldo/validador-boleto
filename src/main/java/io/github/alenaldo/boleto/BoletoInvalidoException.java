package io.github.alenaldo.boleto;

/** A linha digitável não é de um boleto bancário válido. */
public class BoletoInvalidoException extends RuntimeException {

    public BoletoInvalidoException(String motivo) {
        super(motivo);
    }
}
