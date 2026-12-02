package br.edu.poo.m0010.ui;

import br.edu.poo.m0010.exception.PersistenciaException;
import br.edu.poo.m0010.exception.ValidacaoException;
import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Endereco;
import br.edu.poo.m0010.model.Pedido;
import br.edu.poo.m0010.model.StatusPedido;
import br.edu.poo.m0010.service.BackupService;
import br.edu.poo.m0010.service.ClienteService;
import br.edu.poo.m0010.service.PedidoService;
import br.edu.poo.m0010.service.ViaCepService;
import br.edu.poo.m0010.util.EntradaUtil;

import java.nio.file.Path;
import java.util.List;

public class MenuPrincipal {

    private final EntradaUtil entrada;
    private final ClienteService clienteService;
    private final PedidoService pedidoService;
    private final ViaCepService viaCepService;
    private final BackupService backupService;

    public MenuPrincipal() {
        this.entrada = new EntradaUtil();
        this.clienteService = new ClienteService();
        this.pedidoService = new PedidoService();
        this.viaCepService = new ViaCepService();
        this.backupService = new BackupService();
    }

    public void iniciar() {
        boolean executando = true;
        while (executando) {
            System.out.println("\n=== Sistema de Gestao de Clientes e Pedidos ===");
            System.out.println("1 - Clientes");
            System.out.println("2 - Pedidos");
            System.out.println("3 - Consultar CEP (ViaCEP)");
            System.out.println("4 - Backup local (.ser)");
            System.out.println("0 - Sair");

            int opcao = entrada.lerInteiro("Escolha uma opcao: ");
            switch (opcao) {
                case 1 -> menuClientes();
                case 2 -> menuPedidos();
                case 3 -> consultarCepAvulso();
                case 4 -> menuBackup();
                case 0 -> {
                    System.out.println("Encerrando sistema...");
                    executando = false;
                }
                default -> System.out.println("Opcao invalida.");
            }
        }
        entrada.fechar();
    }

    private void menuClientes() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n--- Clientes ---");
            System.out.println("1 - Cadastrar cliente");
            System.out.println("2 - Listar clientes");
            System.out.println("3 - Buscar cliente (ID ou CPF)");
            System.out.println("4 - Atualizar cliente");
            System.out.println("5 - Remover cliente");
            System.out.println("0 - Voltar");

            int op = entrada.lerInteiro("Opcao: ");
            try {
                switch (op) {
                    case 1 -> cadastrarCliente();
                    case 2 -> listarClientes();
                    case 3 -> buscarCliente();
                    case 4 -> atualizarCliente();
                    case 5 -> removerCliente();
                    case 0 -> voltar = true;
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (ValidacaoException | PersistenciaException e) {
                System.out.println("[Erro] " + e.getMessage());
            }
        }
    }

    private void cadastrarCliente() throws ValidacaoException {
        System.out.println("\nNovo cliente:");
        String nome = entrada.lerTexto("Nome completo: ");
        String cpf = entrada.lerTexto("CPF (11 digitos): ");
        String email = entrada.lerTexto("E-mail: ");
        String telefone = entrada.lerTexto("Telefone com DDD: ");
        Endereco endereco = montarEnderecoViaCepOuManual(null);

        Cliente cliente = new Cliente(nome, cpf, email, telefone, endereco);
        Cliente salvo = clienteService.cadastrar(cliente);
        System.out.println("[OK] Cliente cadastrado com ID " + salvo.getId() + ".");
    }

    private Endereco montarEnderecoViaCepOuManual(Endereco atual) throws ValidacaoException {
        String cepInicial = atual != null
                ? entrada.lerTextoComPadrao("CEP (8 digitos)", atual.getCep())
                : entrada.lerTexto("CEP (8 digitos): ");
        String numero = atual != null
                ? entrada.lerTextoComPadrao("Numero", atual.getNumero())
                : entrada.lerTexto("Numero: ");
        String complemento = atual != null
                ? entrada.lerTextoComPadrao("Complemento", atual.getComplemento() != null ? atual.getComplemento() : "")
                : entrada.lerTextoOpcional("Complemento (opcional): ");

        try {
            System.out.println("Consultando ViaCEP...");
            Endereco endApi = viaCepService.buscarEnderecoPorCep(cepInicial, numero, complemento);
            if (endApi.getLogradouro().isBlank()) {
                endApi.setLogradouro(entrada.lerTexto("Logradouro (CEP generico, informe a rua): "));
            }
            if (endApi.getBairro().isBlank()) {
                endApi.setBairro(entrada.lerTexto("Bairro: "));
            }
            System.out.println("Endereco encontrado: " + endApi.formatarLinha());
            return endApi;
        } catch (ValidacaoException e) {
            System.out.println("Aviso ViaCEP: " + e.getMessage());
            if (!entrada.confirmar("Deseja preencher o endereco manualmente?")) {
                throw e;
            }
            String logradouro = entrada.lerTexto("Logradouro: ");
            String bairro = entrada.lerTexto("Bairro: ");
            String cidade = entrada.lerTexto("Cidade: ");
            String uf = entrada.lerTexto("UF (2 letras): ");
            return new Endereco(cepInicial, logradouro, numero, complemento, bairro, cidade, uf);
        }
    }

    private void listarClientes() {
        List<Cliente> clientes = clienteService.listarTodos();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        System.out.println("\nClientes cadastrados (" + clientes.size() + "):");
        for (Cliente c : clientes) {
            System.out.println(c.exibirResumo());
        }
    }

    private void buscarCliente() throws ValidacaoException {
        System.out.println("1 - Buscar por ID | 2 - Buscar por CPF");
        int tipo = entrada.lerInteiro("Tipo de busca: ");
        Cliente encontrado;
        if (tipo == 1) {
            int id = entrada.lerInteiro("ID do cliente: ");
            encontrado = clienteService.buscarPorId(id);
        } else if (tipo == 2) {
            String cpf = entrada.lerTexto("CPF: ");
            encontrado = clienteService.buscarPorCpf(cpf);
        } else {
            System.out.println("Tipo de busca invalido.");
            return;
        }

        if (encontrado == null) {
            System.out.println("Cliente nao encontrado.");
        } else {
            System.out.println(encontrado.exibirResumo());
        }
    }

    private void atualizarCliente() throws ValidacaoException {
        int id = entrada.lerInteiro("ID do cliente a atualizar: ");
        Cliente existente = clienteService.buscarPorId(id);
        if (existente == null) {
            System.out.println("Cliente nao encontrado.");
            return;
        }
        System.out.println("Atual: " + existente.exibirResumo());
        System.out.println("(Pressione Enter para manter o valor atual)");

        existente.setNome(entrada.lerTextoComPadrao("Nome", existente.getNome()));
        existente.setCpf(entrada.lerTextoComPadrao("CPF", existente.getCpf()));
        existente.setEmail(entrada.lerTextoComPadrao("E-mail", existente.getEmail()));
        existente.setTelefone(entrada.lerTextoComPadrao("Telefone", existente.getTelefone()));

        if (entrada.confirmar("Deseja atualizar o endereco?")) {
            existente.setEndereco(montarEnderecoViaCepOuManual(existente.getEndereco()));
        }

        if (clienteService.atualizar(existente)) {
            System.out.println("[OK] Cliente atualizado.");
        } else {
            System.out.println("Nenhum registro alterado.");
        }
    }

    private void removerCliente() throws ValidacaoException {
        int id = entrada.lerInteiro("ID do cliente a remover: ");
        Cliente existente = clienteService.buscarPorId(id);
        if (existente == null) {
            System.out.println("Cliente nao encontrado.");
            return;
        }
        System.out.println("Selecionado: " + existente.exibirResumo());
        if (!entrada.confirmar("Confirma a exclusao?")) {
            System.out.println("Operacao cancelada.");
            return;
        }
        if (clienteService.remover(id)) {
            System.out.println("[OK] Cliente removido.");
        }
    }

    private void menuPedidos() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n--- Pedidos ---");
            System.out.println("1 - Cadastrar pedido");
            System.out.println("2 - Listar todos os pedidos");
            System.out.println("3 - Listar pedidos por cliente");
            System.out.println("4 - Buscar pedido por ID");
            System.out.println("5 - Atualizar pedido");
            System.out.println("6 - Remover pedido");
            System.out.println("0 - Voltar");

            int op = entrada.lerInteiro("Opcao: ");
            try {
                switch (op) {
                    case 1 -> cadastrarPedido();
                    case 2 -> listarPedidos();
                    case 3 -> listarPedidosPorCliente();
                    case 4 -> buscarPedido();
                    case 5 -> atualizarPedido();
                    case 6 -> removerPedido();
                    case 0 -> voltar = true;
                    default -> System.out.println("Opcao invalida.");
                }
            } catch (ValidacaoException | PersistenciaException e) {
                System.out.println("[Erro] " + e.getMessage());
            }
        }
    }

    private void cadastrarPedido() throws ValidacaoException {
        listarClientes();
        int clienteId = entrada.lerInteiro("ID do cliente para o pedido: ");
        String descricao = entrada.lerTexto("Descricao dos itens: ");
        double valorItens = entrada.lerDecimal("Valor dos itens (R$): ");
        String tipoFrete = escolherTipoFrete();

        Pedido salvo = pedidoService.criarPedido(clienteId, descricao, valorItens, tipoFrete);
        System.out.println("[OK] Pedido criado:");
        System.out.println(salvo.exibirResumo());
    }

    private String escolherTipoFrete() {
        System.out.println("Tipo de frete: 1 - Padrao | 2 - Expresso");
        int op = entrada.lerInteiro("Opcao de frete: ");
        return op == 2 ? "EXPRESSO" : "PADRAO";
    }

    private void listarPedidos() {
        List<Pedido> pedidos = pedidoService.listarTodos();
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido cadastrado.");
            return;
        }
        System.out.println("\nPedidos (" + pedidos.size() + "):");
        for (Pedido p : pedidos) {
            System.out.println(p.exibirResumo());
        }
    }

    private void listarPedidosPorCliente() throws ValidacaoException {
        int clienteId = entrada.lerInteiro("ID do cliente: ");
        List<Pedido> pedidos = pedidoService.listarPorCliente(clienteId);
        if (pedidos.isEmpty()) {
            System.out.println("Esse cliente ainda nao possui pedidos.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.println(p.exibirResumo());
        }
    }

    private void buscarPedido() throws ValidacaoException {
        int id = entrada.lerInteiro("ID do pedido: ");
        Pedido p = pedidoService.buscarPorId(id);
        if (p == null) {
            System.out.println("Pedido nao encontrado.");
        } else {
            System.out.println(p.exibirResumo());
        }
    }

    private void atualizarPedido() throws ValidacaoException {
        int id = entrada.lerInteiro("ID do pedido a atualizar: ");
        Pedido existente = pedidoService.buscarPorId(id);
        if (existente == null) {
            System.out.println("Pedido nao encontrado.");
            return;
        }
        System.out.println("Atual: " + existente.exibirResumo());

        String novaDesc = entrada.lerTextoComPadrao("Descricao", existente.getDescricao());
        double novoValor = entrada.lerDecimalComPadrao("Valor dos itens", existente.getValorItens());
        String novoFrete = entrada.confirmar("Alterar tipo de frete?")
                ? escolherTipoFrete()
                : existente.getTipoFrete();

        System.out.println("Status disponiveis: ABERTO, PAGO, ENVIADO, CANCELADO");
        String statusTexto = entrada.lerTextoComPadrao("Status", existente.getStatus().name());
        StatusPedido novoStatus;
        try {
            novoStatus = StatusPedido.fromTexto(statusTexto);
        } catch (IllegalArgumentException e) {
            throw new ValidacaoException(e.getMessage());
        }

        if (pedidoService.atualizarPedido(id, novaDesc, novoValor, novoFrete, novoStatus)) {
            System.out.println("[OK] Pedido atualizado.");
        }
    }

    private void removerPedido() throws ValidacaoException {
        int id = entrada.lerInteiro("ID do pedido a remover: ");
        Pedido existente = pedidoService.buscarPorId(id);
        if (existente == null) {
            System.out.println("Pedido nao encontrado.");
            return;
        }
        System.out.println("Selecionado: " + existente.exibirResumo());
        if (!entrada.confirmar("Confirma a exclusao?")) {
            System.out.println("Operacao cancelada.");
            return;
        }
        if (pedidoService.remover(id)) {
            System.out.println("[OK] Pedido removido.");
        }
    }

    private void consultarCepAvulso() {
        String cep = entrada.lerTexto("Informe o CEP (8 digitos): ");
        try {
            Endereco end = viaCepService.buscarEnderecoPorCep(cep, "S/N", "");
            System.out.println("Resultado ViaCEP:");
            System.out.println("Logradouro: " + end.getLogradouro());
            System.out.println("Bairro: " + end.getBairro());
            System.out.println("Cidade/UF: " + end.getCidade() + "/" + end.getUf());
        } catch (ValidacaoException e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }

    private void menuBackup() {
        System.out.println("\n--- Backup Serializado ---");
        System.out.println("1 - Exportar backup agora");
        System.out.println("2 - Ler resumo do ultimo backup");
        int op = entrada.lerInteiro("Opcao: ");
        try {
            if (op == 1) {
                List<Cliente> clientes = clienteService.listarTodos();
                List<Pedido> pedidos = pedidoService.listarTodos();
                Path arquivo = backupService.exportarEmSegundoPlano(clientes, pedidos);
                System.out.println("[OK] Backup salvo em: " + arquivo.toAbsolutePath());
            } else if (op == 2) {
                BackupService.DadosBackup dados = backupService.importarUltimoBackup();
                if (dados == null) {
                    System.out.println("Nenhum arquivo de backup encontrado em dados/backup_sistema.ser.");
                } else {
                    System.out.println(backupService.formatarResumoBackup(dados));
                }
            } else {
                System.out.println("Opcao invalida.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[Erro] Backup interrompido.");
        } catch (Exception e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }
}
