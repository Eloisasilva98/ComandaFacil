<div align="center">

# 🐧 ComandaFácil: Guia de Execução

### `ComandaFacil_v3_DAO_MVC`

![Java](https://img.shields.io/badge/Java_17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL_Server-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![Linux](https://img.shields.io/badge/Linux-FCC624?style=for-the-badge&logo=linux&logoColor=black)
![Windows](https://img.shields.io/badge/Windows-0078D6?style=for-the-badge&logo=windows&logoColor=white)

</div>

---

## 🗄️ 1. Preparação do Banco de Dados (SQL Server)

Antes de iniciar a aplicação, certifique-se de que o serviço do **SQL Server** está ativo e execute o script SQL do projeto (`SQLQuery.PROJETO.sql`) no seu gerenciador de banco de dados (SSMS, Azure Data Studio, DBeaver, etc.).

O script cria:

- 🏛️ O banco `BD_ComandaFacil`
- 📋 As tabelas
- ⚙️ As procedures
- 🌱 Os dados iniciais

---

## 💻 2. Executar pelo Código-Fonte (Avaliação / Testes Locais)

Ideal para abrir o projeto no **VS Code** (ou outra IDE) e rodar direto pelo terminal integrado, **sem precisar ter o Maven instalado**.

### ⚙️ Passo 2.1: Configurar a conexão no `application.properties`

No VS Code, abra o arquivo `src/main/resources/application.properties` e ajuste o endereço, a porta e as credenciais conforme o seu ambiente:

```properties
spring.datasource.url=jdbc:sqlserver://localhost:52726;databaseName=BD_ComandaFacil;encrypt=true;trustServerCertificate=true
spring.datasource.username=nomedoservidor
spring.datasource.password=suasenha
```

| Campo | O que fazer |
|---|---|
| 🌐 **IP / Host** | Substitua `localhost` pelo IP ou nome do host onde o SQL Server está rodando (ex.: `127.0.0.1` ou `localhost`). |
| 🔌 **Porta** | Substitua `52726` pela porta TCP ativa da sua instância (ex.: `1433` ou a porta dinâmica configurada). |
| 🔑 **Credenciais** | Se usar o administrador padrão (`sa`), atualize `username` e `password`, ou crie o login `comandafacil` no banco. |

### ▶️ Passo 2.2: Rodar usando o Maven Wrapper

O projeto já inclui o **Maven Wrapper** (`mvnw`, `mvnw.cmd` e a pasta `.mvn`), dispensando a instalação global do Maven ou configuração de variáveis PATH. Basta ter o **Java (JDK 17+)** instalado.

**🪟 No Windows** (cmd ou terminal do VS Code):

```bash
mvnw.cmd clean spring-boot:run
```

**🐧 No Linux / 🍎 macOS** (terminal):

```bash
chmod +x mvnw
./mvnw clean spring-boot:run
```

---

## 📦 3. Executar pelo Arquivo `.jar` (Apresentação / Laboratório)

Para rodar a versão já compilada (`comandafacil-1.0.0.jar`) sem compilar o código-fonte:

1. 🔍 Descubra a porta ativa do SQL Server (se necessário, execute no banco):

   ```sql
   EXEC xp_readerrorlog 0, 1, N'Server is listening on';
   ```

2. 📂 Abra o terminal na pasta onde está o arquivo `comandafacil-1.0.0.jar`.
3. 🔧 Exporte as variáveis de ambiente com os dados do seu banco e inicie a aplicação:

**🐧 No Linux / 🍎 macOS:**

```bash
export DB_URL="jdbc:sqlserver://localhost:1433;databaseName=BD_ComandaFacil;encrypt=true;trustServerCertificate=true"
export DB_USER="sa"
export DB_PASSWORD="SUA_SENHA_AQUI"
java -jar comandafacil-1.0.0.jar
```

**🪟 No Windows (cmd):**

```bat
set DB_URL=jdbc:sqlserver://localhost:1433;databaseName=BD_ComandaFacil;encrypt=true;trustServerCertificate=true
set DB_USER=sa
set DB_PASSWORD=SUA_SENHA_AQUI
java -jar comandafacil-1.0.0.jar
```

---

## 🌍 4. Acessar a aplicação

Depois de iniciar, abra no navegador:

```
http://localhost:8080
```

---

> ⚠️ **Atenção:** nunca suba sua senha real do banco de dados para o GitHub. No `application.properties`, deixe valores de exemplo (como `suasenha`) antes de fazer o `commit`.
