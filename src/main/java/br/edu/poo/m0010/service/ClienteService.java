package br.edu.poo.m0010.service;

import br.edu.poo.m0010.dao.ClienteDAO;
import br.edu.poo.m0010.exception.ValidacaoException;
import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.util.ValidacaoUtil;

import java.util.List;

public class ClienteService {

    private final ClienteDAO clienteDAO;

    public ClienteService() {
        this.clienteDAO = new ClienteDAO();
    }

    public Cliente cadastrar(Cliente cliente) throws ValidacaoException {
        ValidacaoUtil.validarCliente(cliente);
        return clienteDAO.inserir(cliente);
    }

    public Cliente buscarPorId(int id) throws ValidacaoException {
        if (id <= 0) {
            throw new ValidacaoException("ID do cliente deve ser maior que zero.");
        }
        return clienteDAO.buscarPorId(id);
    }

    public Cliente buscarPorCpf(String cpf) throws ValidacaoException {
        String cpfFormatado = ValidacaoUtil.normalizarCpf(cpf);
        return clienteDAO.buscarPorCpf(cpfFormatado);
    }

    public List<Cliente> listarTodos() {
        return clienteDAO.listarTodos();
    }

    public boolean atualizar(Cliente cliente) throws ValidacaoException {
        if (cliente.getId() <= 0) {
            throw new ValidacaoException("ID do cliente invalido para atualizacao.");
        }
        ValidacaoUtil.validarCliente(cliente);
        return clienteDAO.atualizar(cliente);
    }

    public boolean remover(int id) throws ValidacaoException {
        if (id <= 0) {
            throw new ValidacaoException("ID do cliente invalido.");
        }
        return clienteDAO.deletar(id);
    }
}
