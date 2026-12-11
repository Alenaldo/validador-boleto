package io.github.alenaldo.boleto;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Linha de comando: {@code java -jar validador-boleto.jar "<linha digitável>"}. */
public final class App {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("uso: java -jar validador-boleto.jar \"<linha digitável>\"");
            System.exit(2);
        }

        try {
            Boleto boleto = new LeitorBoleto().ler(String.join(" ", args));
            NumberFormat reais = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
            DateTimeFormatter dataBr = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            System.out.println("Boleto válido");
            System.out.println("  Linha digitável: " + boleto.linhaDigitavelFormatada());
            System.out.println("  Código de barras: " + boleto.codigoDeBarras());
            System.out.println("  Banco: " + boleto.banco());
            System.out.println("  Valor: " + reais.format(boleto.valor()));
            System.out.println("  Vencimento: " + boleto.vencimento().map(dataBr::format).orElse("sem vencimento"));
        } catch (BoletoInvalidoException e) {
            System.out.println("Boleto inválido: " + e.getMessage());
            System.exit(1);
        }
    }
}
