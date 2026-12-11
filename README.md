# Validador de Boleto

![CI](https://github.com/Alenaldo/validador-boleto/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![JUnit](https://img.shields.io/badge/testes-JUnit%205-green)

Biblioteca e linha de comando em Java que valida a **linha digitável de boletos bancários** (47 dígitos, padrão FEBRABAN) e extrai banco, valor e vencimento.

```
$ java -jar validador-boleto.jar "23791.23454 67890.123457 67890.123457 2 16660000123456"
Boleto válido
  Linha digitável: 23791.23454 67890.123457 67890.123457 2 16660000123456
  Código de barras: 23792166600001234561234567890123456789012345
  Banco: 237
  Valor: R$ 1.234,56
  Vencimento: 20/12/2026

$ java -jar validador-boleto.jar "23791.23455 67890.123457 67890.123457 2 16660000123456"
Boleto inválido: dígito verificador do campo 1 inválido: informado 5, esperado 4
```

> Os boletos dos exemplos e dos testes são gerados pelo próprio projeto, com um campo livre fictício. Não são boletos reais.

## O que é validado

| Verificação | Regra |
|---|---|
| Tamanho | 47 dígitos. Pontos, espaços e hífens são ignorados |
| Campos 1, 2 e 3 | Dígito verificador **módulo 10** |
| Dígito geral | **Módulo 11** sobre os 43 dígitos do código de barras |
| Vencimento | Fator de vencimento convertido em data, incluindo a virada de 2025 |
| Valor | 10 dígitos em centavos, convertidos para `BigDecimal` |

### A virada do fator de vencimento

O fator de vencimento conta os dias desde 07/10/1997. Ele chegou a 9999 em 21/02/2025 e voltou a 1000 em 22/02/2025. Por isso, o mesmo fator aponta para duas datas com 9000 dias de diferença.

`FatorVencimento` resolve a ambiguidade escolhendo a data mais próxima de uma data de referência, que por padrão é hoje. Um teste confere a ida e volta data → fator → data para todos os dias de um intervalo de 10 anos.

## Como usar

Requisitos: Java 21 e Maven.

```bash
mvn verify
java -jar target/validador-boleto-1.0.0.jar "<linha digitável>"
```

Como biblioteca:

```java
Boleto boleto = new LeitorBoleto().ler("23791.23454 67890.123457 67890.123457 2 16660000123456");
boleto.valor();        // 1234.56
boleto.vencimento();   // Optional[2026-12-20]
```

`GeradorBoleto` faz o caminho inverso: monta uma linha digitável válida a partir de banco, valor, vencimento e campo livre. É útil para gerar dados de teste.

## Testes

Testes unitários com JUnit 5, quase todos parametrizados:

- vetores conhecidos de módulo 10 e módulo 11, incluindo os casos em que o dígito vira 1;
- datas nos limites da virada do fator (03/07/2000, 21/02/2025 e 22/02/2025);
- alteração de um dígito em cada campo, que precisa ser detectada;
- relógio fixo (`Clock`) para os testes não dependerem da data de hoje.

```bash
mvn test
```

## Fora do escopo

Também valida **boletos de arrecadação** (contas de consumo, tributos e multas), que começam com 8 e têm 48 dígitos. Eles usam outro layout: 4 blocos de 11 dígitos, cada um com seu DV, e o 3º dígito diz se os DVs são calculados em módulo 10 ou módulo 11. No módulo 11 de arrecadação, resultado 10 ou 11 vira 0 (no boleto bancário vira 1).

```bash
java -jar target/validador-boleto-1.0.0.jar "82620000001-4 57900001202-4 61211000000-9 00004321123-4"
```

## Licença

MIT
