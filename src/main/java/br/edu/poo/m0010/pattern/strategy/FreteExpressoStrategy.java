package br.edu.poo.m0010.pattern.strategy;

public class FreteExpressoStrategy implements CalculoFreteStrategy {

    private static final double TAXA_EXPRESSA = 32.0;
    private static final double PERCENTUAL_ADICIONAL = 0.03;

    @Override
    public String getNomeTipo() {
        return "EXPRESSO";
    }

    @Override
    public double calcular(double valorItens, String ufDestino) {
        double adicional = valorItens * PERCENTUAL_ADICIONAL;
        if (ufDestino != null && ufDestino.trim().equalsIgnoreCase("PE")) {
            return 22.0 + adicional;
        }
        return TAXA_EXPRESSA + adicional;
    }
}
