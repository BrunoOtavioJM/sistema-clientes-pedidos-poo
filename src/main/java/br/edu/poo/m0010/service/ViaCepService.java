package br.edu.poo.m0010.service;

import br.edu.poo.m0010.config.ConfigEnv;
import br.edu.poo.m0010.exception.ValidacaoException;
import br.edu.poo.m0010.model.Endereco;
import br.edu.poo.m0010.pattern.adapter.ViaCepAdapter;
import br.edu.poo.m0010.pattern.adapter.ViaCepResponse;
import br.edu.poo.m0010.util.ValidacaoUtil;
import com.google.gson.Gson;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class ViaCepService {

    private final HttpClient httpClient;
    private final Gson gson;
    private final ViaCepAdapter adapter;
    private final String baseUrl;

    public ViaCepService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.gson = new Gson();
        this.adapter = new ViaCepAdapter();
        this.baseUrl = ConfigEnv.getInstancia().get("VIACEP_URL", "https://viacep.com.br/ws");
    }

    public Endereco buscarEnderecoPorCep(String cepInformado, String numero, String complemento)
            throws ValidacaoException {
        String cepLimpo = ValidacaoUtil.normalizarCep(cepInformado);
        String url = String.format("%s/%s/json/", baseUrl, cepLimpo);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(6))
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(
                    request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                throw new ValidacaoException("ViaCEP retornou status HTTP " + response.statusCode() + ".");
            }

            ViaCepResponse dados = gson.fromJson(response.body(), ViaCepResponse.class);
            if (dados == null || dados.temErro() || dados.getLocalidade() == null) {
                throw new ValidacaoException("CEP " + cepLimpo + " nao encontrado na base do ViaCEP.");
            }
            return adapter.converter(dados, numero, complemento);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ValidacaoException("Consulta ao ViaCEP interrompida.");
        } catch (IOException e) {
            throw new ValidacaoException("Nao foi possivel acessar a API ViaCEP: " + e.getMessage());
        }
    }

    public boolean testarDisponibilidade() {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/01001000/json/"))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();
            HttpResponse<Void> resp = httpClient.send(req, HttpResponse.BodyHandlers.discarding());
            return resp.statusCode() == 200;
        } catch (Exception e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }
}
