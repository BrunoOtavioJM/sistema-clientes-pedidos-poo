package br.edu.poo.m0010.service;

import br.edu.poo.m0010.dao.ClienteDAO;
import br.edu.poo.m0010.dao.PedidoDAO;
import br.edu.poo.m0010.exception.ValidacaoException;
import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Pedido;
import br.edu.poo.m0010.model.StatusPedido;
import br.edu.poo.m0010.pattern.factory.PedidoFactory;
import br.edu.poo.m0010.pattern.observer.HistoricoObserver;
import br.edu.poo.m0010.pattern.observer.PedidoObserver;
import br.edu.poo.m0010.pattern.strategy.CalculoFreteStrategy;

import java.util.ArrayList;
import java.util.List;

public class PedidoService {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;
    private final List<PedidoObserver> observadores;

    public PedidoService() {
        this.pedidoDAO = new PedidoDAO();
        this.clienteDAO = new ClienteDAO();
        this.observadores = new ArrayList<>();
        this.observadores.add(new HistoricoObserver());
    }

    public Pedido criarPedido(int clienteId, String descricao, double valorItens, String tipoFrete)
            throws ValidacaoException {
        Cliente cliente = validarClienteExistente(clienteId);
        validarDadosPedido(descricao, valorItens);

        Pedido novo = PedidoFactory.criarPedido(cliente, descricao, valorItens, tipoFrete);
        Pedido salvo = pedidoDAO.inserir(novo);
        notificar("CRIACAO", salvo);
        return salvo;
    }

    public Pedido buscarPorId(int id) throws ValidacaoException {
        if (id <= 0) {
            throw new ValidacaoException("ID do pedido deve ser maior que zero.");
        }
        return pedidoDAO.buscarPorId(id);
    }

    public List<Pedido> listarTodos() {
        return pedidoDAO.listarTodos();
    }

    public List<Pedido> listarPorCliente(int clienteId) throws ValidacaoException {
        validarClienteExistente(clienteId);
        return pedidoDAO.listarPorCliente(clienteId);
    }

    public boolean atualizarPedido(int pedidoId, String novaDescricao, double novoValorItens,
                                   String novoTipoFrete, StatusPedido novoStatus) throws ValidacaoException {
        Pedido existente = pedidoDAO.buscarPorId(pedidoId);
        if (existente == null) {
            throw new ValidacaoException("Pedido nao encontrado.");
        }
        validarDadosPedido(novaDescricao, novoValorItens);

        CalculoFreteStrategy strategy = PedidoFactory.criarEstrategiaFrete(novoTipoFrete);
        String uf = existente.getCliente().getEndereco() != null
                ? existente.getCliente().getEndereco().getUf()
                : "";

        existente.setDescricao(novaDescricao.trim());
        existente.setValorItens(novoValorItens);
        existente.setTipoFrete(strategy.getNomeTipo());
        existente.setValorFrete(strategy.calcular(novoValorItens, uf));
        if (novoStatus != null) {
            existente.setStatus(novoStatus);
        }

        boolean atualizado = pedidoDAO.atualizar(existente);
        if (atualizado) {
            notificar("ATUALIZACAO", existente);
        }
        return atualizado;
    }

    public boolean remover(int id) throws ValidacaoException {
        if (id <= 0) {
            throw new ValidacaoException("ID do pedido invalido.");
        }
        Pedido existente = pedidoDAO.buscarPorId(id);
        boolean removido = pedidoDAO.deletar(id);
        if (removido && existente != null) {
            notificar("REMOCAO", existente);
        }
        return removido;
    }

    private Cliente validarClienteExistente(int clienteId) throws ValidacaoException {
        if (clienteId <= 0) {
            throw new ValidacaoException("ID do cliente invalido.");
        }
        Cliente cliente = clienteDAO.buscarPorId(clienteId);
        if (cliente == null) {
            throw new ValidacaoException("Cliente com ID " + clienteId + " nao encontrado.");
        }
        return cliente;
    }

    private void validarDadosPedido(String descricao, double valorItens) throws ValidacaoException {
        if (descricao == null || descricao.trim().length() < 3) {
            throw new ValidacaoException("Descricao do pedido deve ter pelo menos 3 caracteres.");
        }
        if (valorItens <= 0) {
            throw new ValidacaoException("Valor dos itens deve ser maior que zero.");
        }
    }

    private void notificar(String evento, Pedido pedido) {
        for (PedidoObserver observer : observadores) {
            observer.onPedidoAtualizado(evento, pedido);
        }
    }
}
