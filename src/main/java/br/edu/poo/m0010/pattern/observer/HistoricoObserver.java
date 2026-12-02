package br.edu.poo.m0010.pattern.observer;

import br.edu.poo.m0010.model.Pedido;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoricoObserver implements PedidoObserver {

    private static final Path ARQUIVO_LOG = Path.of("dados", "eventos_pedidos.log");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void onPedidoAtualizado(String evento, Pedido pedido) {
        String linha = String.format("[%s] %s -> Pedido #%d (%s) | Status: %s | Total: R$ %.2f%n",
                LocalDateTime.now().format(FORMATTER),
                evento,
                pedido.getId(),
                pedido.getDescricao(),
                pedido.getStatus().getDescricao(),
                pedido.getValorTotal());

        try {
            Files.createDirectories(ARQUIVO_LOG.getParent());
            Files.writeString(ARQUIVO_LOG, linha, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.err.println("Aviso: nao foi possivel gravar historico de pedido: " + e.getMessage());
        }
    }
}
