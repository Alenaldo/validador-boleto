package io.github.alenaldo.boleto;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Dados de um boleto de arrecadação (conta de consumo, tributo, multa).
 *
 * @param valor vazio quando o código traz uma quantidade de referência em vez de valor em reais
 */
public record ContaArrecadacao(String codigoDeBarras, Segmento segmento, Optional<BigDecimal> valor) {

    /** Segmento informado no 2º dígito do código de barras. */
    public enum Segmento {
        PREFEITURAS(1), SANEAMENTO(2), ENERGIA_E_GAS(3), TELECOMUNICACOES(4), ORGAOS_GOVERNAMENTAIS(5),
        CARNES_E_ASSEMELHADOS(6), MULTAS_DE_TRANSITO(7), USO_EXCLUSIVO_DO_BANCO(9);

        private final int codigo;

        Segmento(int codigo) {
            this.codigo = codigo;
        }

        static Segmento deCodigo(int codigo) {
            for (Segmento s : values()) {
                if (s.codigo == codigo) {
                    return s;
                }
            }
            throw new BoletoInvalidoException("segmento de arrecadação desconhecido: " + codigo);
        }
    }
}
