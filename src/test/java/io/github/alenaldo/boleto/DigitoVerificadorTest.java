package io.github.alenaldo.boleto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DigitoVerificadorTest {

    @ParameterizedTest
    @CsvSource({
            // 9×2=18 (1+8=9), 8×1=8, 7×2=14 (1+4=5) -> 22 -> 10 - 2 = 8
            "789,      8",
            // soma múltipla de 10 -> dígito 0
            "0,        0",
            "001905009, 5",
            "4014481606, 9",
            "0680935031, 4"
    })
    void modulo10(String numero, int esperado) {
        assertEquals(esperado, DigitoVerificador.modulo10(numero));
    }

    @ParameterizedTest
    @CsvSource({
            // 3×2 + 2×3 + 1×4 = 16 -> 16 % 11 = 5 -> 11 - 5 = 6
            "123, 6",
            // resto 0 -> 11 - 0 = 11 -> vale 1
            "0,   1",
            // 5×2 = 10 -> resto 10 -> 11 - 10 = 1
            "5,   1",
            // 6×2 = 12 -> resto 1 -> 11 - 1 = 10 -> vale 1
            "6,   1"
    })
    void modulo11(String numero, int esperado) {
        assertEquals(esperado, DigitoVerificador.modulo11(numero));
    }

    @Test
    void recusaCaractereQueNaoEhDigito() {
        assertThrows(IllegalArgumentException.class, () -> DigitoVerificador.modulo10("12a"));
    }
}
