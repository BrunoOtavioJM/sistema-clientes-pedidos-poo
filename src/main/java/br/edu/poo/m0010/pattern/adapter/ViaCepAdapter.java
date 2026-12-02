package br.edu.poo.m0010.pattern.adapter;

import br.edu.poo.m0010.model.Endereco;

public class ViaCepAdapter {

    public Endereco converter(ViaCepResponse resposta, String numero, String complementoManual) {
        Endereco endereco = new Endereco();
        String cepLimpo = resposta.getCep() != null ? resposta.getCep().replace("-", "").trim() : "";
        endereco.setCep(cepLimpo);
        endereco.setLogradouro(textoOuVazio(resposta.getLogradouro()));
        endereco.setBairro(textoOuVazio(resposta.getBairro()));
        endereco.setCidade(textoOuVazio(resposta.getLocalidade()));
        endereco.setUf(textoOuVazio(resposta.getUf()).toUpperCase());
        endereco.setNumero(numero != null ? numero.trim() : "S/N");

        String comp = (complementoManual != null && !complementoManual.isBlank())
                ? complementoManual.trim()
                : textoOuVazio(resposta.getComplemento());
        endereco.setComplemento(comp);
        return endereco;
    }

    private String textoOuVazio(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
