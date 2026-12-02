package br.edu.poo.m0010.dao;

import br.edu.poo.m0010.config.ConexaoBanco;
import br.edu.poo.m0010.exception.PersistenciaException;
import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Endereco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO implements Repositorio<Cliente> {

    private final ConexaoBanco conexaoBanco = ConexaoBanco.getInstancia();

    @Override
    public Cliente inserir(Cliente cliente) {
        String sql = """
                INSERT INTO clientes
                (nome, cpf, email, telefone, cep, logradouro, numero, complemento, bairro, cidade, uf, data_criacao, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            preencherParametros(ps, cliente);
            ps.setTimestamp(12, Timestamp.valueOf(cliente.getDataCriacao()));
            ps.setBoolean(13, cliente.isAtivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setId(rs.getInt(1));
                }
            }
            return cliente;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("Ja existe um cliente cadastrado com o CPF " + cliente.getCpf() + ".", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Cliente buscarPorId(int id) {
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar cliente por ID: " + e.getMessage(), e);
        }
    }

    public Cliente buscarPorCpf(String cpfFormatado) {
        String sql = "SELECT * FROM clientes WHERE cpf = ?";
        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cpfFormatado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar cliente por CPF: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listarTodos() {
        String sql = "SELECT * FROM clientes ORDER BY id";
        List<Cliente> lista = new ArrayList<>();

        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar clientes: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean atualizar(Cliente cliente) {
        String sql = """
                UPDATE clientes
                SET nome = ?, cpf = ?, email = ?, telefone = ?,
                    cep = ?, logradouro = ?, numero = ?, complemento = ?, bairro = ?, cidade = ?, uf = ?
                WHERE id = ?
                """;

        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            preencherParametros(ps, cliente);
            ps.setInt(12, cliente.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException("CPF " + cliente.getCpf() + " ja pertence a outro cliente.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deletar(int id) {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new PersistenciaException(
                    "Nao e possivel remover este cliente porque ele possui pedidos vinculados.", e);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover cliente: " + e.getMessage(), e);
        }
    }

    private void preencherParametros(PreparedStatement ps, Cliente c) throws SQLException {
        Endereco end = c.getEndereco();
        ps.setString(1, c.getNome());
        ps.setString(2, c.getCpf());
        ps.setString(3, c.getEmail());
        ps.setString(4, c.getTelefone());
        ps.setString(5, end.getCep());
        ps.setString(6, end.getLogradouro());
        ps.setString(7, end.getNumero());
        ps.setString(8, end.getComplemento());
        ps.setString(9, end.getBairro());
        ps.setString(10, end.getCidade());
        ps.setString(11, end.getUf());
    }

    public static Cliente mapearCliente(ResultSet rs) throws SQLException {
        Endereco endereco = new Endereco(
                rs.getString("cep"),
                rs.getString("logradouro"),
                rs.getString("numero"),
                rs.getString("complemento"),
                rs.getString("bairro"),
                rs.getString("cidade"),
                rs.getString("uf")
        );

        Cliente cliente = new Cliente(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("email"),
                rs.getString("telefone"),
                endereco
        );
        Timestamp ts = rs.getTimestamp("data_criacao");
        if (ts != null) {
            cliente.setDataCriacao(ts.toLocalDateTime());
        }
        cliente.setAtivo(rs.getBoolean("ativo"));
        return cliente;
    }
}
