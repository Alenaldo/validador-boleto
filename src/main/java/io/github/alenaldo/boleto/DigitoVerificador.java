package io.github.alenaldo.boleto;

/**
 * Cálculo dos dígitos verificadores usados no boleto bancário (padrão FEBRABAN).
 */
public final class DigitoVerificador {

    private DigitoVerificador() {
    }

    /**
     * Módulo 10: da direita para a esquerda, multiplica os dígitos por 2, 1, 2, 1...
     * Quando o produto passa de 9, soma os seus algarismos (12 vira 1 + 2).
     * Usado nos três primeiros campos da linha digitável.
     */
    public static int modulo10(String numero) {
        int soma = 0;
        int peso = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            int produto = digito(numero, i) * peso;
            soma += produto > 9 ? produto - 9 : produto;
            peso = peso == 2 ? 1 : 2;
        }
        return (10 - soma % 10) % 10;
    }

    /**
     * Módulo 11: da direita para a esquerda, multiplica os dígitos por 2 a 9, voltando a 2.
     * O dígito é 11 menos o resto da divisão por 11. Quando dá 0, 10 ou 11, vale 1.
     * Usado no dígito verificador geral do código de barras.
     */
    public static int modulo11(String numero) {
        int soma = 0;
        int peso = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            soma += digito(numero, i) * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int dv = 11 - soma % 11;
        return dv == 0 || dv == 10 || dv == 11 ? 1 : dv;
    }

    /**
     * Módulo 11 dos boletos de arrecadação (contas de consumo e tributos). Mesmos pesos 2 a 9,
     * mas quando o resultado dá 10 ou 11 o dígito vale 0, e não 1 como no boleto bancário.
     */
    public static int modulo11Arrecadacao(String numero) {
        int soma = 0;
        int peso = 2;
        for (int i = numero.length() - 1; i >= 0; i--) {
            soma += digito(numero, i) * peso;
            peso = peso == 9 ? 2 : peso + 1;
        }
        int dv = 11 - soma % 11;
        return dv >= 10 ? 0 : dv;
    }

    private static int digito(String numero, int posicao) {
        char c = numero.charAt(posicao);
        if (c < '0' || c > '9') {
            throw new IllegalArgumentException("não é dígito: '" + c + "'");
        }
        return c - '0';
    }
}
