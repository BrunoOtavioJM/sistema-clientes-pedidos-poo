package br.edu.poo.m0010.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigEnv {

    private static ConfigEnv instancia;
    private final Map<String, String> variaveis;
    private boolean arquivoEncontrado;

    private ConfigEnv() {
        this.variaveis = new HashMap<>();
        carregarArquivoEnv();
    }

    public static synchronized ConfigEnv getInstancia() {
        if (instancia == null) {
            instancia = new ConfigEnv();
        }
        return instancia;
    }

    private void carregarArquivoEnv() {
        Path caminho = Path.of(".env");
        if (!Files.exists(caminho)) {
            Path caminhoPai = Path.of("..", ".env");
            if (Files.exists(caminhoPai)) {
                caminho = caminhoPai;
            } else {
                this.arquivoEncontrado = false;
                return;
            }
        }

        this.arquivoEncontrado = true;
        try {
            List<String> linhas = Files.readAllLines(caminho, StandardCharsets.UTF_8);
            for (String linha : linhas) {
                String limpa = linha.trim();
                if (limpa.isEmpty() || limpa.startsWith("#")) {
                    continue;
                }
                int idx = limpa.indexOf('=');
                if (idx <= 0) {
                    continue;
                }
                String chave = limpa.substring(0, idx).trim();
                String valor = limparAspas(limpa.substring(idx + 1).trim());
                variaveis.put(chave, valor);
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler arquivo .env: " + e.getMessage());
        }
    }

    private String limparAspas(String valor) {
        if (valor.length() >= 2) {
            if ((valor.startsWith("\"") && valor.endsWith("\""))
                    || (valor.startsWith("'") && valor.endsWith("'"))) {
                return valor.substring(1, valor.length() - 1);
            }
        }
        return valor;
    }

    public boolean isArquivoEncontrado() {
        return arquivoEncontrado;
    }

    public String get(String chave, String padrao) {
        if (variaveis.containsKey(chave)) {
            return variaveis.get(chave);
        }
        String envSistema = System.getenv(chave);
        return envSistema != null ? envSistema : padrao;
    }

    public String getObrigatorio(String chave) {
        String valor = get(chave, null);
        if (valor == null) {
            throw new IllegalStateException(
                    "Variavel '" + chave + "' nao configurada. Copie .env.example para .env e preencha os dados.");
        }
        return valor;
    }
}
