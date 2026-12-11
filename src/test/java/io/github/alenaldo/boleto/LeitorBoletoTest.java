package io.github.alenaldo.boleto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LeitorBoletoTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 11);
    private static final String CAMPO_LIVRE = "1234567890123456789012345";

    private final LeitorBoleto leitor = new LeitorBoleto(
            Clock.fixed(HOJE.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void leBoletoGerado() {
        String linha = GeradorBoleto.linhaDigitavel("237", new BigDecimal("1234.56"), LocalDate.of(2026, 12, 20), CAMPO_LIVRE);

        Boleto boleto = leitor.ler(linha);

        assertEquals("237", boleto.banco());
        assertEquals(9, boleto.moeda());
        assertEquals(new BigDecimal("1234.56"), boleto.valor());
        assertEquals(LocalDate.of(2026, 12, 20), boleto.vencimento().orElseThrow());
        assertEquals(CAMPO_LIVRE, boleto.campoLivre());
        assertEquals(44, boleto.codigoDeBarras().length());
    }

    @Test
    void aceitaLinhaComPontosEEspacos() {
        String linha = GeradorBoleto.linhaDigitavel("001", new BigDecimal("10.00"), LocalDate.of(2027, 1, 5), CAMPO_LIVRE);
        Boleto boleto = leitor.ler(linha);

        assertEquals(linha, leitor.ler(boleto.linhaDigitavelFormatada()).linhaDigitavel());
    }

    @Test
    void boletoSemVencimentoESemValor() {
        String linha = GeradorBoleto.linhaDigitavel("341", BigDecimal.ZERO, null, CAMPO_LIVRE);

        Boleto boleto = leitor.ler(linha);

        assertTrue(boleto.vencimento().isEmpty());
        assertEquals(0, boleto.valor().signum());
    }

    @ParameterizedTest
    @CsvSource({
            "9,  campo 1",
            "20, campo 2",
            "31, campo 3",
            "32, geral",
            "40, geral"
    })
    void detectaQualquerDigitoAlterado(int posicao, String trechoDaMensagem) {
        String valida = GeradorBoleto.linhaDigitavel("104", new BigDecimal("99.90"), LocalDate.of(2026, 12, 30), CAMPO_LIVRE);
        char trocado = valida.charAt(posicao) == '9' ? '0' : (char) (valida.charAt(posicao) + 1);
        String alterada = valida.substring(0, posicao) + trocado + valida.substring(posicao + 1);

        var erro = assertThrows(BoletoInvalidoException.class, () -> leitor.ler(alterada));
        assertTrue(erro.getMessage().contains(trechoDaMensagem), erro.getMessage());
    }

    @Test
    void codigoDeBarrasMontadoNaOrdemCerta() {
        String linha = GeradorBoleto.linhaDigitavel("237", new BigDecimal("1.00"), LocalDate.of(2026, 12, 11), CAMPO_LIVRE);

        String barras = leitor.ler(linha).codigoDeBarras();

        assertEquals("2379", barras.substring(0, 4));
        assertEquals("1657", barras.substring(5, 9));
        assertEquals("0000000100", barras.substring(9, 19));
        assertEquals(CAMPO_LIVRE, barras.substring(19));
    }

    @Test
    void recusaTamanhoErrado() {
        var erro = assertThrows(BoletoInvalidoException.class, () -> leitor.ler("1234"));
        assertEquals("a linha digitável tem 47 dígitos, mas foram informados 4", erro.getMessage());
    }

    @Test
    void recusaLetras() {
        assertThrows(BoletoInvalidoException.class, () -> leitor.ler("ABC"));
    }
}
