package br.edu.poo.m0010.pattern.strategy;

public class FretePadraoStrategy implements CalculoFreteStrategy {

    private static final double FRETE_GRATIS_MINIMO = 300.0;
    private static final double TAXA_BASE = 18.0;

    @Override
    public String getNomeTipo() {
        return "PADRAO";
    }

    @Override
    public double calcular(double valorItens, String ufDestino) {
        if (valorItens >= FRETE_GRATIS_MINIMO) {
            return 0.0;
        }
        if (ufDestino != null && ufDestino.trim().equalsIgnoreCase("PE")) {
            return 12.0;
        }
        return TAXA_BASE;
    }
}
