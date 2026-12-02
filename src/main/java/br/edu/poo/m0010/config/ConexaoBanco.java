package br.edu.poo.m0010.config;

import br.edu.poo.m0010.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBanco {

    private static ConexaoBanco instancia;

    private final String host;
    private final String porta;
    private final String nomeBanco;
    private final String usuario;
    private final String senha;

    private ConexaoBanco() {
        ConfigEnv env = ConfigEnv.getInstancia();
        if (!env.isArquivoEncontrado()) {
            System.out.println("Aviso: arquivo .env nao encontrado. Usando variaveis de ambiente ou padrao.");
        }
        this.host = env.get("DB_HOST", "localhost");
        this.porta = env.get("DB_PORT", "3306");
        this.nomeBanco = env.get("DB_NAME", "aesa_pedidos_m0010");
        this.usuario = env.get("DB_USER", "root");
        this.senha = env.get("DB_PASSWORD", "");
    }

    public static synchronized ConexaoBanco getInstancia() {
        if (instancia == null) {
            instancia = new ConexaoBanco();
        }
        return instancia;
    }

    public String getNomeBanco() {
        return nomeBanco;
    }

    public Connection abrirConexaoServidor() throws SQLException {
        String url = String.format(
                "jdbc:mysql://%s:%s/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8",
                host, porta);
        return DriverManager.getConnection(url, usuario, senha);
    }

    public Connection abrirConexao() {
        String url = String.format(
                "jdbc:mysql://%s:%s/%s?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8",
                host, porta, nomeBanco);
        try {
            return DriverManager.getConnection(url, usuario, senha);
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "Falha ao conectar ao MySQL (" + host + ":" + porta + "/" + nomeBanco + "): " + e.getMessage(), e);
        }
    }
}
