# Usuário · Serviço de cadastro e autenticação

Microsserviço responsável pelo **cadastro de usuários**, pela **autenticação com JWT** e pelos dados de **endereço** e **telefone**. Faz parte do sistema **Agendador de Tarefas** e é consumido pelo [BFF](https://github.com/BrunoSBelli/bff-agendador-tarefas).

🔗 **Sistema completo:** [BFF](https://github.com/BrunoSBelli/bff-agendador-tarefas) · **usuario** (este) · [agendador_de_tarefas](https://github.com/BrunoSBelli/agendador_de_tarefas) · [notificacao](https://github.com/BrunoSBelli/notificacao)

---

## ✨ O que ele faz

- Cadastro, consulta, atualização e remoção de usuários
- Login com e-mail e senha, devolvendo um **token JWT**
- Cadastro e atualização de **endereço** e **telefone**
- Consulta de endereço por CEP, integrada à API pública **ViaCEP**

## 🧰 Tecnologias

Java 21 · Spring Boot 4 · Spring Security + JWT · Spring Data JPA · PostgreSQL · Gradle · JUnit 5 · Mockito · AssertJ · Swagger/OpenAPI · Docker · GitHub Actions

## 🔌 Endpoints

Base: `/usuario`

| Método | Rota | Descrição | Exige token |
|---|---|---|---|
| `POST` | `/usuario` | Cadastra um novo usuário | Não |
| `POST` | `/usuario/login` | Autentica e retorna o token JWT | Não |
| `GET` | `/usuario?email=` | Busca um usuário pelo e-mail | Sim |
| `PUT` | `/usuario` | Atualiza os dados do usuário do token | Sim |
| `DELETE` | `/usuario/{email}` | Remove o usuário pelo e-mail | Sim |
| `POST` | `/usuario/endereco` | Cadastra um endereço para o usuário do token | Sim |
| `PUT` | `/usuario/endereco?id=` | Atualiza um endereço | Sim |
| `POST` | `/usuario/telefone` | Cadastra um telefone para o usuário do token | Sim |
| `PUT` | `/usuario/telefone?id=` | Atualiza um telefone | Sim |
| `GET` | `/usuario/endereco/{cep}` | Consulta o endereço de um CEP (ViaCEP) | Não |

Os campos de cada requisição e resposta estão documentados no **Swagger**.

## 🔐 Autenticação

1. Cadastre um usuário em `POST /usuario`
2. Faça o login em `POST /usuario/login` e guarde o token retornado
3. Envie o token no cabeçalho `Authorization` das rotas protegidas:

```
Authorization: Bearer <token>
```

Exemplo de login:

```bash
curl -X POST http://localhost:8080/usuario/login \
  -H "Content-Type: application/json" \
  -d '{"email":"usuario@email.com","senha":"123456"}'
```

## ⚙️ Configuração

| Variável | Exemplo | Descrição |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/db_usuario` | Endereço do banco PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | `admin` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | `admin` | Senha do banco |

> ⚠️ Os valores acima são **apenas para desenvolvimento local**. Em produção, use credenciais próprias e não as publique no repositório.

## ▶️ Como rodar

### Opção 1: com o sistema completo (recomendado)

Use o **Docker Compose do BFF**, que sobe este serviço junto com o PostgreSQL e os demais serviços: [instruções no README do BFF](https://github.com/BrunoSBelli/bff-agendador-tarefas#%EF%B8%8F-como-rodar-docker-compose).

### Opção 2: somente este serviço

1. Suba um PostgreSQL com o banco `db_usuario`:

```bash
docker run --name postgres-usuario \
  -e POSTGRES_DB=db_usuario -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=admin \
  -p 5432:5432 -d postgres:17
```

2. Rode a aplicação (use o comando que corresponde ao arquivo de build do projeto, `pom.xml` ou `build.gradle`):

```bash
./mvnw spring-boot:run      # Maven
./gradlew bootRun           # Gradle
./gradlew bootRun
```

3. Acesse o Swagger: http://localhost:8080/swagger-ui/index.html

## 🔗 Serviços relacionados

- [BFF Agendador de Tarefas](https://github.com/BrunoSBelli/bff-agendador-tarefas): ponto de entrada do sistema
- [agendador_de_tarefas](https://github.com/BrunoSBelli/agendador_de_tarefas): tarefas por usuário
- [notificacao](https://github.com/BrunoSBelli/notificacao): envio de e-mails

## 🧪 Testes

O projeto tem testes para as três partes principais:

| Camada | O que é verificado | Ferramentas |
|---|---|---|
| Converter | Conversão e atualização entre DTOs e entidades | JUnit 5, AssertJ |
| Service | Regras de negócio, com dependências simuladas | JUnit 5, Mockito |
| Controller | Rotas, parâmetros e status HTTP | MockMvc, Mockito |

Há também um teste que sobe a aplicação (`contextLoads`) e **precisa do PostgreSQL rodando**.

```bash
./gradlew test
```

No Windows (PowerShell), use `.\gradlew test`.

## 🔄 Integração contínua

A cada pull request para a `master`, o **GitHub Actions** sobe um PostgreSQL temporário, compila o projeto e roda os testes.

## 👤 Autor

**Bruno Souza Belli**: [GitHub](https://github.com/BrunoSBelli)
