package br.edu.poo.m0010.model;

public class Pedido extends EntidadeBase {

    private static final long serialVersionUID = 1L;

    private Cliente cliente;
    private String descricao;
    private double valorItens;
    private double valorFrete;
    private String tipoFrete;
    private StatusPedido status;

    public Pedido() {
        super();
        this.status = StatusPedido.ABERTO;
    }

    public Pedido(Cliente cliente, String descricao, double valorItens,
                  double valorFrete, String tipoFrete, StatusPedido status) {
        super();
        this.cliente = cliente;
        this.descricao = descricao;
        this.valorItens = valorItens;
        this.valorFrete = valorFrete;
        this.tipoFrete = tipoFrete;
        this.status = status != null ? status : StatusPedido.ABERTO;
    }

    public double getValorTotal() {
        return valorItens + valorFrete;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getValorItens() {
        return valorItens;
    }

    public void setValorItens(double valorItens) {
        this.valorItens = valorItens;
    }

    public double getValorFrete() {
        return valorFrete;
    }

    public void setValorFrete(double valorFrete) {
        this.valorFrete = valorFrete;
    }

    public String getTipoFrete() {
        return tipoFrete;
    }

    public void setTipoFrete(String tipoFrete) {
        this.tipoFrete = tipoFrete;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    @Override
    public String exibirResumo() {
        String nomeCliente = (cliente != null) ? cliente.getNome() + " (ID " + cliente.getId() + ")" : "Desconhecido";
        return String.format("[%d] %s | Cliente: %s | Itens: R$ %.2f | Frete (%s): R$ %.2f | Total: R$ %.2f | Status: %s | Criado: %s",
                id, descricao, nomeCliente, valorItens, tipoFrete, valorFrete,
                getValorTotal(), status.getDescricao(), getDataCriacaoFormatada());
    }
}
