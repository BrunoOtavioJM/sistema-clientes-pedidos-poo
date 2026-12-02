package br.edu.poo.m0010.service;

import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Pedido;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BackupService {

    private static final Path ARQUIVO_BACKUP = Path.of("dados", "backup_sistema.ser");

    public static class DadosBackup implements Serializable {
        private static final long serialVersionUID = 1L;
        private final LocalDateTime geradoEm;
        private final List<Cliente> clientes;
        private final List<Pedido> pedidos;

        public DadosBackup(List<Cliente> clientes, List<Pedido> pedidos) {
            this.geradoEm = LocalDateTime.now();
            this.clientes = new ArrayList<>(clientes);
            this.pedidos = new ArrayList<>(pedidos);
        }

        public LocalDateTime getGeradoEm() {
            return geradoEm;
        }

        public List<Cliente> getClientes() {
            return clientes;
        }

        public List<Pedido> getPedidos() {
            return pedidos;
        }
    }

    public Path exportarEmSegundoPlano(List<Cliente> clientes, List<Pedido> pedidos) throws InterruptedException {
        final Exception[] erroThread = new Exception[1];

        Runnable tarefa = () -> {
            try {
                Files.createDirectories(ARQUIVO_BACKUP.getParent());
                DadosBackup dados = new DadosBackup(clientes, pedidos);
                try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(ARQUIVO_BACKUP))) {
                    oos.writeObject(dados);
                }
            } catch (IOException e) {
                erroThread[0] = e;
            }
        };

        Thread threadBackup = new Thread(tarefa, "thread-backup-serializacao");
        threadBackup.start();
        threadBackup.join();

        if (erroThread[0] != null) {
            throw new RuntimeException("Falha ao gerar backup serializado: " + erroThread[0].getMessage(), erroThread[0]);
        }
        return ARQUIVO_BACKUP;
    }

    public DadosBackup importarUltimoBackup() throws IOException, ClassNotFoundException {
        if (!Files.exists(ARQUIVO_BACKUP)) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(ARQUIVO_BACKUP))) {
            return (DadosBackup) ois.readObject();
        }
    }

    public String formatarResumoBackup(DadosBackup backup) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("Backup gerado em %s | Clientes: %d | Pedidos: %d",
                backup.getGeradoEm().format(fmt),
                backup.getClientes().size(),
                backup.getPedidos().size());
    }
}
