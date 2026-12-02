package br.edu.poo.m0010.model;

public enum StatusPedido {
    ABERTO("Aberto"),
    PAGO("Pago"),
    ENVIADO("Enviado"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusPedido(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    public static StatusPedido fromTexto(String texto) {
        if (texto == null) {
            return ABERTO;
        }
        for (StatusPedido status : values()) {
            if (status.name().equalsIgnoreCase(texto.trim())
                    || status.descricao.equalsIgnoreCase(texto.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Status invalido: " + texto);
    }
}
