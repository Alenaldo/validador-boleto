package io.github.alenaldo.boleto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * O fator de vencimento é o número de dias desde uma data base, com 4 dígitos.
 *
 * <p>A data base original é 07/10/1997. O fator chegou a 9999 em 21/02/2025 e, pela
 * regra da FEBRABAN, voltou a 1000 em 22/02/2025. Por isso o mesmo fator aponta para
 * duas datas, com 9000 dias de distância. Esta classe escolhe a data mais próxima de
 * uma data de referência (normalmente, hoje).
 *
 * <p>O fator {@code 0000} indica boleto sem vencimento.
 */
public final class FatorVencimento {

    static final LocalDate BASE_ORIGINAL = LocalDate.of(1997, 10, 7);
    static final LocalDate INICIO_NOVO_CICLO = LocalDate.of(2025, 2, 22);
    private static final int FATOR_MINIMO = 1000;
    private static final int DIAS_POR_CICLO = 9000;

    private FatorVencimento() {
    }

    public static Optional<LocalDate> paraData(int fator, LocalDate referencia) {
        if (fator == 0) {
            return Optional.empty();
        }
        if (fator < FATOR_MINIMO || fator > 9999) {
            throw new IllegalArgumentException("fator de vencimento fora da faixa: " + fator);
        }
        LocalDate maisAntiga = BASE_ORIGINAL.plusDays(fator);
        LocalDate maisProxima = maisAntiga;
        for (LocalDate candidata = maisAntiga; ; candidata = candidata.plusDays(DIAS_POR_CICLO)) {
            if (distancia(candidata, referencia) < distancia(maisProxima, referencia)) {
                maisProxima = candidata;
            }
            if (candidata.isAfter(referencia)) {
                return Optional.of(maisProxima);
            }
        }
    }

    public static int deData(LocalDate vencimento) {
        if (vencimento.isBefore(BASE_ORIGINAL.plusDays(FATOR_MINIMO))) {
            throw new IllegalArgumentException("vencimento anterior a 03/07/2000 não tem fator: " + vencimento);
        }
        long dias = ChronoUnit.DAYS.between(BASE_ORIGINAL, vencimento);
        return (int) ((dias - FATOR_MINIMO) % DIAS_POR_CICLO + FATOR_MINIMO);
    }

    private static long distancia(LocalDate a, LocalDate b) {
        return Math.abs(ChronoUnit.DAYS.between(a, b));
    }
}
