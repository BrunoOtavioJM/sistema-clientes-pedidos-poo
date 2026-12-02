package br.edu.poo.m0010.util;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class EntradaUtil {

    private final Scanner scanner;

    public EntradaUtil() {
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public String lerTexto(String label) {
        while (true) {
            System.out.print(label);
            String linha = scanner.nextLine().trim();
            if (!linha.isEmpty()) {
                return linha;
            }
            System.out.println("Campo obrigatorio. Tente novamente.");
        }
    }

    public String lerTextoOpcional(String label) {
        System.out.print(label);
        return scanner.nextLine().trim();
    }

    public String lerTextoComPadrao(String label, String valorAtual) {
        System.out.print(label + " [" + valorAtual + "]: ");
        String linha = scanner.nextLine().trim();
        return linha.isEmpty() ? valorAtual : linha;
    }

    public int lerInteiro(String label) {
        while (true) {
            System.out.print(label);
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero inteiro valido.");
            }
        }
    }

    public double lerDecimal(String label) {
        while (true) {
            System.out.print(label);
            String linha = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor numerico valido (ex: 120.50).");
            }
        }
    }

    public double lerDecimalComPadrao(String label, double valorAtual) {
        while (true) {
            System.out.print(label + String.format(" [%.2f]: ", valorAtual));
            String linha = scanner.nextLine().trim().replace(",", ".");
            if (linha.isEmpty()) {
                return valorAtual;
            }
            try {
                return Double.parseDouble(linha);
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor numerico valido.");
            }
        }
    }

    public boolean confirmar(String label) {
        System.out.print(label + " (s/n): ");
        String resp = scanner.nextLine().trim();
        return resp.equalsIgnoreCase("s") || resp.equalsIgnoreCase("sim");
    }

    public void fechar() {
        scanner.close();
    }
}
