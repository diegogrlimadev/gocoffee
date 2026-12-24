# Gocoffe

Sistema de pedidos para cafeteria: o cliente pede pelo celular, o funcionário controla a fila e o administrador gerencia cafés e vendas.

Em desenvolvimento. Requisitos, modelo de dados e API: [docs/requisitos.md](docs/requisitos.md).

## Estrutura

```text
backend/       API em Java 21 e Spring Boot
frontend/      Site em Angular e Tailwind CSS
docs/          Requisitos e decisões
compose.yaml   PostgreSQL (e, se quiser, a API) no Docker
```

## Como rodar

Você precisa de Java 21, Node.js 22.22.3+, 24.15+ ou 26+, e Docker.

1. Banco, na raiz do projeto:

   ```bash
   docker compose up -d
   ```

2. API, em `http://localhost:8080`:

   ```bash
   cd backend && ./mvnw spring-boot:run
   ```

3. Site, em `http://localhost:4200`, em outro terminal:

   ```bash
   cd frontend && npm install && npm start
   ```

O servidor do Angular encaminha as chamadas `/api` para a porta 8080.

Para rodar a API também no Docker, no lugar do passo 2:

```bash
docker compose --profile api up -d --build
```

## Testes

```bash
cd backend && ./mvnw verify
```

```bash
cd frontend && npm test
```

Os testes do backend criam um PostgreSQL temporário, por isso o Docker precisa estar ligado.
