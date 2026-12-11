package io.github.alenaldo.boleto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Monta a linha digitável a partir dos dados do boleto, calculando todos os dígitos verificadores.
 * Útil para gerar dados de teste.
 */
public final class GeradorBoleto {

    private GeradorBoleto() {
    }

    /**
     * @param banco      código do banco com 3 dígitos
     * @param valor      valor do documento, até 99.999.999,99
     * @param vencimento data de vencimento, ou {@code null} para boleto sem vencimento
     * @param campoLivre 25 dígitos definidos pelo banco
     */
    public static String linhaDigitavel(String banco, BigDecimal valor, LocalDate vencimento, String campoLivre) {
        exigirDigitos(banco, 3, "banco");
        exigirDigitos(campoLivre, 25, "campo livre");
        if (valor.signum() < 0) {
            throw new IllegalArgumentException("valor negativo: " + valor);
        }

        String fator = vencimento == null ? "0000" : "%04d".formatted(FatorVencimento.deData(vencimento));
        String centavos = valor.setScale(2, RoundingMode.UNNECESSARY).movePointRight(2).toBigIntegerExact().toString();
        if (centavos.length() > 10) {
            throw new IllegalArgumentException("valor acima do limite do boleto: " + valor);
        }
        String valor10 = "0".repeat(10 - centavos.length()) + centavos;

        String semDv = banco + "9" + fator + valor10 + campoLivre;
        int dvGeral = DigitoVerificador.modulo11(semDv);

        String campo1 = banco + "9" + campoLivre.substring(0, 5);
        String campo2 = campoLivre.substring(5, 15);
        String campo3 = campoLivre.substring(15, 25);
        return campo1 + DigitoVerificador.modulo10(campo1)
                + campo2 + DigitoVerificador.modulo10(campo2)
                + campo3 + DigitoVerificador.modulo10(campo3)
                + dvGeral
                + fator + valor10;
    }

    private static void exigirDigitos(String texto, int tamanho, String nome) {
        if (texto == null || texto.length() != tamanho || !texto.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException(nome + " deve ter " + tamanho + " dígitos");
        }
    }
}
