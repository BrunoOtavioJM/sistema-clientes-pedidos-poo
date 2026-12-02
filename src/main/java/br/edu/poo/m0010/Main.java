package br.edu.poo.m0010;

import br.edu.poo.m0010.config.InicializadorBanco;
import br.edu.poo.m0010.exception.PersistenciaException;
import br.edu.poo.m0010.service.ViaCepService;
import br.edu.poo.m0010.ui.MenuPrincipal;

public class Main {

    public static void main(String[] args) {
        Thread checagemViaCep = new Thread(() -> {
            ViaCepService viaCep = new ViaCepService();
            boolean online = viaCep.testarDisponibilidade();
            if (!online) {
                System.out.println("Aviso: API ViaCEP indisponivel no momento (modo manual ativo se necessario).");
            }
        }, "thread-check-viacep");
        checagemViaCep.setDaemon(true);
        checagemViaCep.start();

        try {
            InicializadorBanco.inicializar();
        } catch (PersistenciaException e) {
            System.err.println("[Erro de Banco de Dados] " + e.getMessage());
            System.err.println("Confira se o MySQL esta ativo e se o arquivo .env esta configurado corretamente.");
            return;
        }

        MenuPrincipal menu = new MenuPrincipal();
        menu.iniciar();
    }
}
