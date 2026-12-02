package br.edu.poo.m0010.model;

public class Cliente extends Pessoa {

    private static final long serialVersionUID = 1L;

    private String email;
    private String telefone;
    private Endereco endereco;

    public Cliente() {
        super();
        this.endereco = new Endereco();
    }

    public Cliente(String nome, String cpf, String email, String telefone, Endereco endereco) {
        super(nome, cpf);
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    public Cliente(int id, String nome, String cpf, String email, String telefone, Endereco endereco) {
        this(nome, cpf, email, telefone, endereco);
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    @Override
    public String exibirResumo() {
        String endTexto = endereco != null ? endereco.formatarLinha() : "Sem endereco";
        return String.format("[%d] %s | CPF: %s | Email: %s | Tel: %s | End: %s",
                id, nome, getCpf(), email, telefone, endTexto);
    }
}
