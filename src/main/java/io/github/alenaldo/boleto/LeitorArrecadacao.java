package io.github.alenaldo.boleto;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Valida a linha digitável de um boleto de arrecadação (48 dígitos, começa com 8).
 *
 * <p>A linha tem 4 blocos de 11 dígitos do código de barras, cada um seguido do seu DV.
 * Layout do código de barras (44 dígitos):
 * <pre>
 * 8 segmento(1) identificador(1) DV geral(1) valor(11) empresa e campo livre(29)
 * </pre>
 * O identificador diz o módulo dos dígitos verificadores (6 ou 7: módulo 10; 8 ou 9: módulo 11)
 * e se o valor é em reais (6 ou 8) ou uma quantidade de referência (7 ou 9).
 */
public final class LeitorArrecadacao {

    public ContaArrecadacao ler(String entrada) {
        String linha = entrada.replaceAll("[\\s.\\-]", "");
        if (!linha.matches("\\d{48}")) {
            throw new BoletoInvalidoException(
                    "a linha de arrecadação tem 48 dígitos, mas foram informados " + linha.length());
        }
        if (linha.charAt(0) != '8') {
            throw new BoletoInvalidoException("boleto de arrecadação começa com 8");
        }

        char identificador = linha.charAt(2);
        boolean modulo10 = switch (identificador) {
            case '6', '7' -> true;
            case '8', '9' -> false;
            default -> throw new BoletoInvalidoException("identificador de valor inválido: " + identificador);
        };

        StringBuilder codigo = new StringBuilder(44);
        for (int bloco = 0; bloco < 4; bloco++) {
            String numeros = linha.substring(bloco * 12, bloco * 12 + 11);
            int informado = linha.charAt(bloco * 12 + 11) - '0';
            int esperado = calcular(numeros, modulo10);
            if (informado != esperado) {
                throw new BoletoInvalidoException("dígito verificador do bloco " + (bloco + 1)
                        + " inválido: informado " + informado + ", esperado " + esperado);
            }
            codigo.append(numeros);
        }

        String codigoDeBarras = codigo.toString();
        int dvGeral = codigoDeBarras.charAt(3) - '0';
        int dvCalculado = calcular(codigoDeBarras.substring(0, 3) + codigoDeBarras.substring(4), modulo10);
        if (dvGeral != dvCalculado) {
            throw new BoletoInvalidoException(
                    "dígito verificador geral inválido: informado " + dvGeral + ", esperado " + dvCalculado);
        }

        ContaArrecadacao.Segmento segmento = ContaArrecadacao.Segmento.deCodigo(codigoDeBarras.charAt(1) - '0');
        Optional<BigDecimal> valor = identificador == '6' || identificador == '8'
                ? Optional.of(new BigDecimal(codigoDeBarras.substring(4, 15)).movePointLeft(2))
                : Optional.empty();
        return new ContaArrecadacao(codigoDeBarras, segmento, valor);
    }

    private static int calcular(String numeros, boolean modulo10) {
        return modulo10 ? DigitoVerificador.modulo10(numeros) : DigitoVerificador.modulo11Arrecadacao(numeros);
    }
}
