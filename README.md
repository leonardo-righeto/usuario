# 👤 Usuário — Microsserviço de Usuários e Autenticação

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)

Microsserviço responsável pelo **cadastro de usuários, endereços e telefones** e pela **autenticação com JWT** do sistema **Agendador de Tarefas**.

É o serviço que emite o token usado por todos os outros microsserviços: quem faz login aqui recebe um `Bearer token` válido por 1 hora.

> Faz parte de uma arquitetura de microsserviços. Veja o projeto completo no [BFF Agendador de Tarefas](https://github.com/leonardo-righeto/bff-agendador-tarefas).

---

## 🧩 Onde ele se encaixa

```mermaid
flowchart LR
    C[Cliente] --> BFF[BFF<br/>:8083]
    BFF --> U[Usuário<br/>:8080]
    BFF --> T[Agendador de Tarefas<br/>:8081]
    T -. valida usuário .-> U
    U --> PG[(PostgreSQL)]
    style U fill:#6DB33F,color:#fff
```

---

## ✨ Funcionalidades

- Cadastro de usuário com **senha criptografada (BCrypt)**
- **Login** com Spring Security e geração de **token JWT** (expira em 1 hora)
- Validação do token em todas as rotas protegidas, com um filtro JWT próprio (`JwtRequestFilter`)
- Cadastro e atualização de **endereços** e **telefones** vinculados ao usuário
- O e-mail do usuário é lido **direto do token**: não precisa ser enviado no corpo da requisição
- **Tratamento global de exceções** (`@ControllerAdvice`) com respostas 404, 409 e 401
- API **stateless**: nenhuma sessão é guardada no servidor

---

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2 (Spring Web MVC) |
| Segurança | Spring Security + JWT (jjwt 0.13) + BCrypt |
| Persistência | Spring Data JPA + Hibernate |
| Banco de dados | PostgreSQL |
| Produtividade | Lombok |
| Build | Gradle |
| Infra | Docker + Docker Compose |
| CI | GitHub Actions (build a cada Pull Request para `master`) |

---

## 📁 Estrutura do projeto

```
src/main/java/com/leonardorigheto/usuario
├── controller/          # UsuarioController + GlobalExceptionHandler
├── business/            # UsuarioService (regras de negócio)
│   ├── converter/       # Conversão entre Entity e DTO
│   └── dto/             # UsuarioDTO, EnderecoDTO, TelefoneDTO
└── infrastructure/
    ├── entity/          # Usuario, Endereco, Telefone (JPA)
    ├── repository/      # Repositórios Spring Data
    ├── security/        # SecurityConfig, JwtUtil, JwtRequestFilter
    └── exceptions/      # Conflict, ResourceNotFound, Unauthorized
```

A organização separa **controller → business → infrastructure**, deixando as regras de negócio isoladas do acesso a dados e da segurança.

---

## 🔌 Endpoints

Base URL: `http://localhost:8080`

| Método | Rota | Autenticação | Descrição |
|---|---|:---:|---|
| `POST` | `/usuarios` | ❌ | Cadastra um novo usuário |
| `POST` | `/usuarios/login` | ❌ | Faz login e devolve o token `Bearer` |
| `GET` | `/usuarios?email={email}` | ✅ | Busca um usuário pelo e-mail |
| `PUT` | `/usuarios` | ✅ | Atualiza os dados do usuário logado |
| `DELETE` | `/usuarios/{email}` | ✅ | Remove um usuário |
| `POST` | `/usuarios/endereco` | ✅ | Cadastra um endereço para o usuário logado |
| `PUT` | `/usuarios/endereco?id={id}` | ✅ | Atualiza um endereço |
| `POST` | `/usuarios/telefone` | ✅ | Cadastra um telefone para o usuário logado |
| `PUT` | `/usuarios/telefone?id={id}` | ✅ | Atualiza um telefone |

Nas rotas protegidas, envie o header `Authorization: Bearer <token>`.

### Exemplo: cadastro

```http
POST /usuarios
Content-Type: application/json

{
  "nome": "Maria Silva",
  "email": "maria@email.com",
  "senha": "minhaSenha123",
  "enderecos": [
    { "rua": "Rua das Flores", "numero": 100, "complemento": "Apto 12",
      "cidade": "Bauru", "estado": "SP", "cep": "17000-000" }
  ],
  "telefones": [
    { "ddd": "14", "numero": "999998888" }
  ]
}
```

### Exemplo: login

```http
POST /usuarios/login
Content-Type: application/json

{ "email": "maria@email.com", "senha": "minhaSenha123" }
```

Resposta:

```
Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## ▶️ Como rodar

### Pré-requisitos
- Java 21
- Docker (ou um PostgreSQL rodando localmente)

### Com Docker Compose

```bash
docker compose up --build
```

Sobe a aplicação na porta `8080` e um PostgreSQL na porta `5432`.

Para subir o sistema inteiro (os 4 microsserviços e os bancos) com um único comando, veja o [Docker Compose do BFF](https://github.com/leonardo-righeto/bff-agendador-tarefas), na seção "Como rodar o sistema completo".

### Localmente

1. Crie um banco PostgreSQL chamado `db_usuario`.
2. Ajuste as configurações (veja abaixo).
3. Rode:

```bash
./gradlew bootRun
```

### Configuração

| Propriedade | Variável de ambiente | Descrição |
|---|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | Usuário do banco |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | Senha do banco |
| `secret.key` | `SECRET_KEY` | Chave em Base64 usada para assinar o JWT (precisa ser **a mesma** no Agendador de Tarefas) |

---

## 📚 O que eu aprendi neste projeto

- Configurar o **Spring Security** do zero em uma API stateless
- Gerar e validar **tokens JWT** e criar um filtro de autenticação próprio
- Modelar relacionamentos **um-para-muitos** com JPA (usuário → endereços e telefones)
- Separar responsabilidades com **DTOs, converters e services**
- Padronizar erros da API com um **handler global de exceções**
- Containerizar a aplicação com **Dockerfile multi-stage** e **Docker Compose**

---

## 🔗 Projetos relacionados

| Serviço | Papel |
|---|---|
| [bff-agendador-tarefas](https://github.com/leonardo-righeto/bff-agendador-tarefas) | Porta de entrada única e agendamento das notificações |
| **usuario** (este) | Usuários e autenticação JWT |
| [agendador-tarefas](https://github.com/leonardo-righeto/agendador-tarefas) | Cadastro e consulta de tarefas (MongoDB) |
| [notificacao](https://github.com/leonardo-righeto/notificacao) | Envio de e-mails de lembrete |

---

## 👨‍💻 Autor

**Leonardo Righeto**, Desenvolvedor Back-End Java

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/leonardo-righeto/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/leonardo-righeto)
