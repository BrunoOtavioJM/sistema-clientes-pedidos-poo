package br.edu.poo.m0010.pattern.strategy;

public interface CalculoFreteStrategy {
    String getNomeTipo();
    double calcular(double valorItens, String ufDestino);
}
