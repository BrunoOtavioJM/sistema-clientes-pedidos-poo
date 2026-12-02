package br.edu.poo.m0010.dao;

import br.edu.poo.m0010.config.ConexaoBanco;
import br.edu.poo.m0010.exception.PersistenciaException;
import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Endereco;
import br.edu.poo.m0010.model.Pedido;
import br.edu.poo.m0010.model.StatusPedido;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements Repositorio<Pedido> {

    private static final String SELECT_COM_CLIENTE = """
            SELECT p.id AS p_id, p.descricao, p.valor_itens, p.valor_frete, p.tipo_frete,
                   p.status, p.data_criacao AS p_data_criacao, p.ativo AS p_ativo,
                   c.id AS c_id, c.nome, c.cpf, c.email, c.telefone,
                   c.cep, c.logradouro, c.numero, c.complemento, c.bairro, c.cidade, c.uf
            FROM pedidos p
            INNER JOIN clientes c ON p.cliente_id = c.id
            """;

    private final ConexaoBanco conexaoBanco = ConexaoBanco.getInstancia();

    @Override
    public Pedido inserir(Pedido pedido) {
        String sql = """
                INSERT INTO pedidos
                (cliente_id, descricao, valor_itens, valor_frete, tipo_frete, status, data_criacao, ativo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, pedido.getCliente().getId());
            ps.setString(2, pedido.getDescricao());
            ps.setDouble(3, pedido.getValorItens());
            ps.setDouble(4, pedido.getValorFrete());
            ps.setString(5, pedido.getTipoFrete());
            ps.setString(6, pedido.getStatus().name());
            ps.setTimestamp(7, Timestamp.valueOf(pedido.getDataCriacao()));
            ps.setBoolean(8, pedido.isAtivo());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    pedido.setId(rs.getInt(1));
                }
            }
            return pedido;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao inserir pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public Pedido buscarPorId(int id) {
        String sql = SELECT_COM_CLIENTE + " WHERE p.id = ?";
        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPedido(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar pedido por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Pedido> listarTodos() {
        String sql = SELECT_COM_CLIENTE + " ORDER BY p.id";
        return executarConsultaLista(sql, null);
    }

    public List<Pedido> listarPorCliente(int clienteId) {
        String sql = SELECT_COM_CLIENTE + " WHERE p.cliente_id = ? ORDER BY p.id";
        return executarConsultaLista(sql, clienteId);
    }

    @Override
    public boolean atualizar(Pedido pedido) {
        String sql = """
                UPDATE pedidos
                SET cliente_id = ?, descricao = ?, valor_itens = ?, valor_frete = ?, tipo_frete = ?, status = ?
                WHERE id = ?
                """;

        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pedido.getCliente().getId());
            ps.setString(2, pedido.getDescricao());
            ps.setDouble(3, pedido.getValorItens());
            ps.setDouble(4, pedido.getValorFrete());
            ps.setString(5, pedido.getTipoFrete());
            ps.setString(6, pedido.getStatus().name());
            ps.setInt(7, pedido.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar pedido: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deletar(int id) {
        String sql = "DELETE FROM pedidos WHERE id = ?";
        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao deletar pedido: " + e.getMessage(), e);
        }
    }

    private List<Pedido> executarConsultaLista(String sql, Integer clienteId) {
        List<Pedido> lista = new ArrayList<>();
        try (Connection conn = conexaoBanco.abrirConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (clienteId != null) {
                ps.setInt(1, clienteId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPedido(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar pedidos: " + e.getMessage(), e);
        }
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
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
                rs.getInt("c_id"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("email"),
                rs.getString("telefone"),
                endereco
        );

        Pedido pedido = new Pedido(
                cliente,
                rs.getString("descricao"),
                rs.getDouble("valor_itens"),
                rs.getDouble("valor_frete"),
                rs.getString("tipo_frete"),
                StatusPedido.fromTexto(rs.getString("status"))
        );
        pedido.setId(rs.getInt("p_id"));
        Timestamp ts = rs.getTimestamp("p_data_criacao");
        if (ts != null) {
            pedido.setDataCriacao(ts.toLocalDateTime());
        }
        pedido.setAtivo(rs.getBoolean("p_ativo"));
        return pedido;
    }
}
