package br.edu.poo.m0010.util;

import br.edu.poo.m0010.exception.ValidacaoException;
import br.edu.poo.m0010.model.Cliente;
import br.edu.poo.m0010.model.Endereco;

public final class ValidacaoUtil {

    public static final int TAMANHO_MIN_NOME = 3;
    public static final int TAMANHO_CPF = 11;
    public static final int TAMANHO_CEP = 8;

    private ValidacaoUtil() {
    }

    public static String limparSomenteDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.trim()
                .replace(".", "")
                .replace("-", "")
                .replace("(", "")
                .replace(")", "")
                .replace(" ", "");
    }

    public static String normalizarCpf(String cpf) throws ValidacaoException {
        String digitos = limparSomenteDigitos(cpf);
        if (digitos.length() != TAMANHO_CPF || !digitos.chars().allMatch(Character::isDigit)) {
            throw new ValidacaoException("CPF deve conter exatamente 11 digitos numericos.");
        }
        if (todosDigitosIguais(digitos)) {
            throw new ValidacaoException("CPF invalido.");
        }
        if (!validarDigitosCpf(digitos)) {
            throw new ValidacaoException("CPF com digito verificador invalido.");
        }
        return formatarCpf(digitos);
    }

    public static String formatarCpf(String digitos) {
        if (digitos == null || digitos.length() != TAMANHO_CPF) {
            return digitos;
        }
        return digitos.substring(0, 3) + "."
                + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-"
                + digitos.substring(9, 11);
    }

    public static String normalizarCep(String cep) throws ValidacaoException {
        String digitos = limparSomenteDigitos(cep);
        if (digitos.length() != TAMANHO_CEP || !digitos.chars().allMatch(Character::isDigit)) {
            throw new ValidacaoException("CEP deve conter exatamente 8 digitos numericos.");
        }
        return digitos;
    }

    public static void validarCliente(Cliente cliente) throws ValidacaoException {
        if (cliente == null) {
            throw new ValidacaoException("Cliente nao pode ser nulo.");
        }
        if (cliente.getNome() == null || cliente.getNome().trim().length() < TAMANHO_MIN_NOME) {
            throw new ValidacaoException("Nome do cliente deve ter pelo menos " + TAMANHO_MIN_NOME + " caracteres.");
        }
        cliente.setNome(cliente.getNome().trim());
        cliente.setCpf(normalizarCpf(cliente.getCpf()));

        String email = cliente.getEmail() != null ? cliente.getEmail().trim().toLowerCase() : "";
        if (email.isEmpty() || !email.contains("@") || !email.contains(".") || email.indexOf('@') > email.lastIndexOf('.')) {
            throw new ValidacaoException("E-mail invalido.");
        }
        cliente.setEmail(email);

        String tel = limparSomenteDigitos(cliente.getTelefone());
        if (tel.length() < 10 || tel.length() > 11 || !tel.chars().allMatch(Character::isDigit)) {
            throw new ValidacaoException("Telefone deve ter 10 ou 11 digitos (DDD + numero).");
        }
        cliente.setTelefone(tel);

        validarEndereco(cliente.getEndereco());
    }

    public static void validarEndereco(Endereco end) throws ValidacaoException {
        if (end == null) {
            throw new ValidacaoException("Endereco obrigatorio.");
        }
        end.setCep(normalizarCep(end.getCep()));
        if (end.getLogradouro() == null || end.getLogradouro().isBlank()) {
            throw new ValidacaoException("Logradouro obrigatorio.");
        }
        if (end.getNumero() == null || end.getNumero().isBlank()) {
            throw new ValidacaoException("Numero do endereco obrigatorio.");
        }
        if (end.getBairro() == null || end.getBairro().isBlank()) {
            throw new ValidacaoException("Bairro obrigatorio.");
        }
        if (end.getCidade() == null || end.getCidade().isBlank()) {
            throw new ValidacaoException("Cidade obrigatoria.");
        }
        if (end.getUf() == null || end.getUf().trim().length() != 2) {
            throw new ValidacaoException("UF deve ter 2 letras.");
        }
        end.setLogradouro(end.getLogradouro().trim());
        end.setNumero(end.getNumero().trim());
        end.setBairro(end.getBairro().trim());
        end.setCidade(end.getCidade().trim());
        end.setUf(end.getUf().trim().toUpperCase());
    }

    private static boolean todosDigitosIguais(String digitos) {
        char primeiro = digitos.charAt(0);
        for (int i = 1; i < digitos.length(); i++) {
            if (digitos.charAt(i) != primeiro) {
                return false;
            }
        }
        return true;
    }

    private static boolean validarDigitosCpf(String cpf) {
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += (cpf.charAt(i) - '0') * (10 - i);
        }
        int resto = 11 - (soma % 11);
        int digito1 = (resto >= 10) ? 0 : resto;
        if ((cpf.charAt(9) - '0') != digito1) {
            return false;
        }

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += (cpf.charAt(i) - '0') * (11 - i);
        }
        resto = 11 - (soma % 11);
        int digito2 = (resto >= 10) ? 0 : resto;
        return (cpf.charAt(10) - '0') == digito2;
    }
}
