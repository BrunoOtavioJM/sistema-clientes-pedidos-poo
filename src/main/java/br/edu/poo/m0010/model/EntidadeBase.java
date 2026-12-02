package br.edu.poo.m0010.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class EntidadeBase implements Serializable {

    private static final long serialVersionUID = 1L;
    protected static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    protected int id;
    protected LocalDateTime dataCriacao;
    protected boolean ativo;

    protected EntidadeBase() {
        this.dataCriacao = LocalDateTime.now();
        this.ativo = true;
    }

    protected EntidadeBase(int id) {
        this();
        this.id = id;
    }

    public abstract String exibirResumo();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public String getDataCriacaoFormatada() {
        if (dataCriacao == null) {
            return "-";
        }
        return dataCriacao.format(FORMATADOR_DATA);
    }
}
