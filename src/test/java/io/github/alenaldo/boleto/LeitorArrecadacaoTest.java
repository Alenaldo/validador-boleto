package io.github.alenaldo.boleto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

// Os códigos abaixo são fictícios, montados com o layout FEBRABAN de arrecadação.
class LeitorArrecadacaoTest {

    private static final String SANEAMENTO_MODULO_10 = "82620000001-4 57900001202-4 61211000000-9 00004321123-4";
    private static final String CARNE_MODULO_11 = "86850000001-8 23451234567-5 82026122000-0 00000009876-0";

    private final LeitorArrecadacao leitor = new LeitorArrecadacao();

    @Test
    void leContaComDigitosEmModulo10() {
        ContaArrecadacao conta = leitor.ler(SANEAMENTO_MODULO_10);

        assertEquals("82620000001579000012026121100000000004321123", conta.codigoDeBarras());
        assertEquals(ContaArrecadacao.Segmento.SANEAMENTO, conta.segmento());
        assertEquals(new BigDecimal("157.90"), conta.valor().orElseThrow());
    }

    @Test
    void leContaComDigitosEmModulo11() {
        ContaArrecadacao conta = leitor.ler(CARNE_MODULO_11);

        assertEquals(ContaArrecadacao.Segmento.CARNES_E_ASSEMELHADOS, conta.segmento());
        assertEquals(new BigDecimal("123.45"), conta.valor().orElseThrow());
    }

    @Test
    void modulo11DeArrecadacaoTrocaDezPorZero() {
        // 6 × 2 = 12, resto 1, 11 - 1 = 10: no boleto bancário seria 1, aqui é 0
        assertEquals(0, DigitoVerificador.modulo11Arrecadacao("00000000006"));
        assertEquals(1, DigitoVerificador.modulo11("00000000006"));
        // 5 × 2 = 10, resto 10, 11 - 10 = 1
        assertEquals(1, DigitoVerificador.modulo11Arrecadacao("00000000005"));
    }

    @Test
    void recusaDigitoDeBlocoErrado() {
        var e = assertThrows(BoletoInvalidoException.class,
                () -> leitor.ler(SANEAMENTO_MODULO_10.replace("57900001202-4", "57900001202-5")));
        assertEquals("dígito verificador do bloco 2 inválido: informado 5, esperado 4", e.getMessage());
    }

    @Test
    void recusaValorAlteradoMesmoComDigitosDosBlocosRefeitos() {
        // troca o valor e recalcula o DV do bloco 1: só o DV geral denuncia a fraude
        String bloco1 = "82620000002";
        String linha = bloco1 + "-" + DigitoVerificador.modulo10(bloco1) + SANEAMENTO_MODULO_10.substring(13);

        var e = assertThrows(BoletoInvalidoException.class, () -> leitor.ler(linha));
        assertTrue(e.getMessage().startsWith("dígito verificador geral inválido"));
    }

    @Test
    void recusaTamanhoErradoEIdentificadorInvalido() {
        assertThrows(BoletoInvalidoException.class, () -> leitor.ler("8262000000"));
        assertThrows(BoletoInvalidoException.class,
                () -> leitor.ler("8250" + "0".repeat(44)));
    }
}
