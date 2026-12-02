# Sistema de Gestao de Clientes e Pedidos (POO 2026.2)

Aplicacao Java de linha de comando desenvolvida para o Desafio Extra da disciplina de Programacao Orientada a Objetos (`br.edu.poo.m0010`), integrando CRUD completo de duas entidades relacionadas (`Cliente` e `Pedido`), persistencia em banco MySQL via JDBC e consulta automatica de enderecos pela API publica ViaCEP.

## Funcionalidades

- **Clientes (CRUD completo):** cadastro, listagem, busca por ID ou CPF, atualizacao e remocao com validacao de nome, CPF (digitos verificadores), e-mail, telefone e endereco.
- **Pedidos (CRUD completo):** cadastro vinculado a um cliente existente, listagem geral e por cliente, busca por ID, atualizacao de itens/frete/status e remocao.
- **Integracao com ViaCEP:** preenchimento automatico de logradouro, bairro, cidade e UF ao informar o CEP no cadastro/edicao de cliente, alem de consulta avulsa no menu. Caso a API esteja indisponivel ou o CEP seja generico, o sistema permite preencher manualmente.
- **Backup serializado:** exportacao e leitura de snapshot local (`dados/backup_sistema.ser`) em thread separada.

## Tecnologias e Dependencias

- Java 17 ou superior (target 17; testado no JDK 21)
- Maven 3.9+ (opcional — o projeto ja inclui o Maven Wrapper `./mvnw` e `mvnw.cmd`)
- MySQL Server 8.0+ (testado no MySQL 8.0.46)
- `com.mysql:mysql-connector-j` (9.7.0)
- `com.google.code.gson:gson` (2.13.2)

## Configuracao do Ambiente

1. Copie o arquivo `.env.example` para `.env` na raiz do projeto:

   **macOS / Linux:**
   ```bash
   cp .env.example .env
   ```

   **Windows (PowerShell):**
   ```powershell
   Copy-Item .env.example .env
   ```

2. Edite o `.env` com o usuario e senha do seu MySQL local:
   ```env
   DB_HOST=localhost
   DB_PORT=3306
   DB_NAME=aesa_pedidos_m0010
   DB_USER=root
   DB_PASSWORD=root
   VIACEP_URL=https://viacep.com.br/ws
   ```

## Banco de Dados

Certifique-se de que o servico do MySQL esteja ativo. Na primeira execucao, o sistema cria automaticamente o banco configurado no `.env` e as tabelas `clientes` e `pedidos`.

Se preferir criar manualmente antes de rodar, execute o script em [sql/schema.sql](sql/schema.sql):

```bash
mysql -u root -p < sql/schema.sql
```

## Como Executar

### Pelo terminal com Maven Wrapper (sem precisar ter Maven instalado)

**macOS / Linux:**
```bash
chmod +x mvnw
./mvnw compile exec:java
```

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd compile exec:java
```

### Se ja tiver o Maven instalado globalmente

```bash
mvn compile exec:java
```

### Pelo IntelliJ IDEA

1. Abra a pasta do projeto selecionando o arquivo `pom.xml` (Open as Project).
2. Aguarde o IntelliJ baixar as dependencias do Maven.
3. Confirme se o `.env` esta na raiz do projeto e execute `br.edu.poo.m0010.Main`.
