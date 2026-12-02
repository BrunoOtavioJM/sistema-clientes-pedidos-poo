package br.edu.poo.m0010.model;

public abstract class Pessoa extends EntidadeBase {

    private static final long serialVersionUID = 1L;

    protected String nome;
    private String cpf;

    protected Pessoa() {
        super();
    }

    protected Pessoa(String nome, String cpf) {
        super();
        this.nome = nome;
        this.cpf = cpf;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
}
