package io.github.alenaldo.boleto;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Valida a linha digitável de um boleto bancário (cobrança, 47 dígitos) e extrai os dados.
 *
 * <p>Layout da linha digitável:
 * <pre>
 * Campo 1: banco(3) moeda(1) livre[0..5]   DV  -> 10 dígitos
 * Campo 2: livre[5..15]                    DV  -> 11 dígitos
 * Campo 3: livre[15..25]                   DV  -> 11 dígitos
 * Campo 4: DV geral do código de barras        ->  1 dígito
 * Campo 5: fator de vencimento(4) valor(10)    -> 14 dígitos
 * </pre>
 *
 * Layout do código de barras (44 dígitos):
 * <pre>
 * banco(3) moeda(1) DV(1) fator(4) valor(10) livre(25)
 * </pre>
 */
public final class LeitorBoleto {

    private final Clock relogio;

    public LeitorBoleto() {
        this(Clock.systemDefaultZone());
    }

    /** O relógio define a data de referência para interpretar o fator de vencimento. */
    public LeitorBoleto(Clock relogio) {
        this.relogio = relogio;
    }

    public Boleto ler(String entrada) {
        String linha = somenteDigitos(entrada);
        if (linha.length() != 47) {
            throw new BoletoInvalidoException(
                    "a linha digitável tem 47 dígitos, mas foram informados " + linha.length());
        }

        verificarCampo(linha, 1, 0, 9);
        verificarCampo(linha, 2, 10, 20);
        verificarCampo(linha, 3, 21, 31);

        String codigoDeBarras = paraCodigoDeBarras(linha);
        int dvGeral = codigoDeBarras.charAt(4) - '0';
        int dvCalculado = DigitoVerificador.modulo11(codigoDeBarras.substring(0, 4) + codigoDeBarras.substring(5));
        if (dvGeral != dvCalculado) {
            throw new BoletoInvalidoException(
                    "dígito verificador geral inválido: informado " + dvGeral + ", esperado " + dvCalculado);
        }

        int fator = Integer.parseInt(codigoDeBarras.substring(5, 9));
        BigDecimal valor = new BigDecimal(codigoDeBarras.substring(9, 19)).movePointLeft(2);
        Optional<LocalDate> vencimento;
        try {
            vencimento = FatorVencimento.paraData(fator, LocalDate.now(relogio));
        } catch (IllegalArgumentException e) {
            throw new BoletoInvalidoException(e.getMessage());
        }

        return new Boleto(
                codigoDeBarras.substring(0, 3),
                codigoDeBarras.charAt(3) - '0',
                valor,
                vencimento,
                codigoDeBarras.substring(19),
                codigoDeBarras,
                linha);
    }

    /** Monta os 44 dígitos do código de barras a partir dos 47 da linha digitável. */
    static String paraCodigoDeBarras(String linha) {
        return linha.substring(0, 4)       // banco + moeda
                + linha.charAt(32)         // DV geral
                + linha.substring(33, 47)  // fator + valor
                + linha.substring(4, 9)    // campo livre, parte 1
                + linha.substring(10, 20)  // campo livre, parte 2
                + linha.substring(21, 31); // campo livre, parte 3
    }

    private static void verificarCampo(String linha, int campo, int inicio, int posicaoDv) {
        int informado = linha.charAt(posicaoDv) - '0';
        int calculado = DigitoVerificador.modulo10(linha.substring(inicio, posicaoDv));
        if (informado != calculado) {
            throw new BoletoInvalidoException("dígito verificador do campo " + campo
                    + " inválido: informado " + informado + ", esperado " + calculado);
        }
    }

    private static String somenteDigitos(String entrada) {
        if (entrada == null) {
            throw new BoletoInvalidoException("linha digitável vazia");
        }
        String semSeparadores = entrada.replaceAll("[\\s.\\-]", "");
        if (!semSeparadores.chars().allMatch(Character::isDigit)) {
            throw new BoletoInvalidoException("a linha digitável só pode ter números, pontos e espaços");
        }
        return semSeparadores;
    }
}
