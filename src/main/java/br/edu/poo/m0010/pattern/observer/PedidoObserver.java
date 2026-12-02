package br.edu.poo.m0010.pattern.observer;

import br.edu.poo.m0010.model.Pedido;

public interface PedidoObserver {
    void onPedidoAtualizado(String evento, Pedido pedido);
}
