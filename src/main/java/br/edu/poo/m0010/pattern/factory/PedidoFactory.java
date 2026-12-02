package br.edu.poo.m0010.pattern.factory;

import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Pedido;
import br.edu.poo.m0010.model.StatusPedido;
import br.edu.poo.m0010.pattern.strategy.CalculoFreteStrategy;
import br.edu.poo.m0010.pattern.strategy.FreteExpressoStrategy;
import br.edu.poo.m0010.pattern.strategy.FretePadraoStrategy;

public class PedidoFactory {

    private PedidoFactory() {
    }

    public static CalculoFreteStrategy criarEstrategiaFrete(String tipoFrete) {
        if (tipoFrete != null && tipoFrete.trim().equalsIgnoreCase("EXPRESSO")) {
            return new FreteExpressoStrategy();
        }
        return new FretePadraoStrategy();
    }

    public static Pedido criarPedido(Cliente cliente, String descricao, double valorItens, String tipoFrete) {
        CalculoFreteStrategy strategy = criarEstrategiaFrete(tipoFrete);
        String uf = (cliente != null && cliente.getEndereco() != null)
                ? cliente.getEndereco().getUf()
                : "";
        double valorFrete = strategy.calcular(valorItens, uf);

        return new Pedido(
                cliente,
                descricao.trim(),
                valorItens,
                valorFrete,
                strategy.getNomeTipo(),
                StatusPedido.ABERTO
        );
    }
}
