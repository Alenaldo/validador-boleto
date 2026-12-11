package io.github.alenaldo.boleto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FatorVencimentoTest {

    @ParameterizedTest
    @CsvSource({
            "2000-07-03, 1000",
            "2025-02-21, 9999",
            // o fator voltou a 1000 em 22/02/2025
            "2025-02-22, 1000",
            "2026-12-11, 1657"
    })
    void calculaFatorDaData(LocalDate data, int fator) {
        assertEquals(fator, FatorVencimento.deData(data));
    }

    @Test
    void mesmoFatorEscolheODoCicloMaisProximoDaReferencia() {
        assertEquals(LocalDate.of(2000, 7, 3),
                FatorVencimento.paraData(1000, LocalDate.of(2000, 6, 1)).orElseThrow());
        assertEquals(LocalDate.of(2025, 2, 22),
                FatorVencimento.paraData(1000, LocalDate.of(2025, 1, 10)).orElseThrow());
        assertEquals(LocalDate.of(2025, 2, 21),
                FatorVencimento.paraData(9999, LocalDate.of(2025, 1, 10)).orElseThrow());
    }

    @Test
    void idaEVoltaParaTodosOsDiasDoNovoCiclo() {
        LocalDate referencia = LocalDate.of(2026, 12, 11);
        for (LocalDate d = referencia.minusYears(5); d.isBefore(referencia.plusYears(5)); d = d.plusDays(1)) {
            assertEquals(d, FatorVencimento.paraData(FatorVencimento.deData(d), referencia).orElseThrow());
        }
    }

    @Test
    void fatorZeroEhBoletoSemVencimento() {
        assertTrue(FatorVencimento.paraData(0, LocalDate.now()).isEmpty());
    }

    @Test
    void recusaFatorForaDaFaixa() {
        assertThrows(IllegalArgumentException.class, () -> FatorVencimento.paraData(999, LocalDate.now()));
    }
}
