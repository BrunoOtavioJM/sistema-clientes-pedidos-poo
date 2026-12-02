package br.edu.poo.m0010.config;

import br.edu.poo.m0010.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class InicializadorBanco {

    private InicializadorBanco() {
    }

    public static void inicializar() {
        ConexaoBanco conexaoBanco = ConexaoBanco.getInstancia();
        String nomeBanco = conexaoBanco.getNomeBanco();

        if (!nomeBanco.matches("[a-zA-Z0-9_]+")) {
            throw new PersistenciaException("Nome de banco invalido no .env: " + nomeBanco);
        }

        try (Connection connServer = conexaoBanco.abrirConexaoServidor();
             Statement stmtServer = connServer.createStatement()) {
            stmtServer.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + nomeBanco + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Nao foi possivel conectar ao servidor MySQL. Verifique se o MySQL esta rodando e confira o .env: "
                            + e.getMessage(), e);
        }

        String sqlClientes = """
                CREATE TABLE IF NOT EXISTS clientes (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nome VARCHAR(120) NOT NULL,
                    cpf VARCHAR(14) NOT NULL UNIQUE,
                    email VARCHAR(120) NOT NULL,
                    telefone VARCHAR(20) NOT NULL,
                    cep VARCHAR(8) NOT NULL,
                    logradouro VARCHAR(150) NOT NULL,
                    numero VARCHAR(20) NOT NULL,
                    complemento VARCHAR(80),
                    bairro VARCHAR(100) NOT NULL,
                    cidade VARCHAR(100) NOT NULL,
                    uf CHAR(2) NOT NULL,
                    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    ativo TINYINT(1) NOT NULL DEFAULT 1
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """;

        String sqlPedidos = """
                CREATE TABLE IF NOT EXISTS pedidos (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    cliente_id INT NOT NULL,
                    descricao VARCHAR(200) NOT NULL,
                    valor_itens DECIMAL(10, 2) NOT NULL,
                    valor_frete DECIMAL(10, 2) NOT NULL,
                    tipo_frete VARCHAR(20) NOT NULL,
                    status VARCHAR(20) NOT NULL,
                    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    ativo TINYINT(1) NOT NULL DEFAULT 1,
                    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id)
                        ON UPDATE CASCADE ON DELETE RESTRICT
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                """;

        try (Connection conn = conexaoBanco.abrirConexao();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sqlClientes);
            stmt.executeUpdate(sqlPedidos);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao criar tabelas no MySQL: " + e.getMessage(), e);
        }
    }
}
