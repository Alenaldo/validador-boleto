package io.github.alenaldo.boleto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Os dados de um boleto bancário lidos da linha digitável.
 *
 * @param banco          código do banco com 3 dígitos (001 = Banco do Brasil, 237 = Bradesco...)
 * @param moeda          código da moeda (9 = Real)
 * @param valor          valor do documento; zero quando o boleto não traz valor
 * @param vencimento     data de vencimento, vazia quando o fator é 0000
 * @param campoLivre     os 25 dígitos definidos por cada banco
 * @param codigoDeBarras os 44 dígitos do código de barras
 * @param linhaDigitavel os 47 dígitos da linha digitável
 */
public record Boleto(
        String banco,
        int moeda,
        BigDecimal valor,
        Optional<LocalDate> vencimento,
        String campoLivre,
        String codigoDeBarras,
        String linhaDigitavel) {

    /** A linha digitável no formato impresso: {@code AAAAA.AAAAA BBBBB.BBBBBB CCCCC.CCCCCC D EEEEEEEEEEEEEE}. */
    public String linhaDigitavelFormatada() {
        String l = linhaDigitavel;
        return l.substring(0, 5) + "." + l.substring(5, 10) + " "
                + l.substring(10, 15) + "." + l.substring(15, 21) + " "
                + l.substring(21, 26) + "." + l.substring(26, 32) + " "
                + l.charAt(32) + " "
                + l.substring(33);
    }
}
