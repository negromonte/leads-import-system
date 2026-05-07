# Leads Import System

Sistema de importação de leads via CSV com processamento em background e notificações em tempo real.

## Stack

- **Backend:** Java 17, Spring Boot 3.x, Spring Data JPA, Spring Kafka, Flyway, Lombok, MapStruct
- **Frontend:** React 18, TypeScript, TailwindCSS, Axios
- **Banco:** PostgreSQL 15
- **Broker:** Apache Kafka
- **Infra:** Docker + Docker Compose

## 🚀 Como rodar

### 📋 Pré-requisitos

Certifique-se de ter as seguintes ferramentas instaladas em sua máquina:
- [Docker](https://www.docker.com/get-started)
- [Docker Compose](https://docs.docker.com/compose/install/)

### ⚙️ Configuração Inicial

1. Clone o repositório para sua máquina local:
```bash
git clone <url-do-repositorio>
cd leads-import-system
```

2. O projeto utiliza um arquivo `.env` na raiz para as variáveis de ambiente (Banco de dados, Kafka, etc.). Se não houver, crie um baseado no `.env.example` ou verifique se os valores padrões do `.env` atual são adequados para sua execução local.

### 🐳 Executando com Docker (Recomendado)

Para subir todos os serviços (Banco de Dados PostgreSQL, Apache Kafka, Backend e Frontend) de uma só vez, utilize o Docker Compose:

1. Construa as imagens e inicie os containers em segundo plano (detached mode):
```bash
docker compose up -d --build
```

2. Acompanhe os logs se necessário:
```bash
docker compose logs -f
```

3. Para parar a aplicação e remover os containers:
```bash
docker compose down
```

### 🌐 Acessando a Aplicação

Com os containers em execução, você pode acessar:
- **Frontend (Painel React):** [http://localhost](http://localhost)
- **Backend API (Spring Boot):** [http://localhost:8080/api](http://localhost:8080/api)

### 🛠️ Rodando Localmente (Modo Desenvolvimento)

Caso queira rodar os serviços individualmente para desenvolvimento (sem usar a imagem Docker para a aplicação em si):

1. **Suba apenas a infraestrutura (PostgreSQL e Kafka):**
```bash
docker compose up -d postgres zookeeper kafka
```

2. **Rodando o Backend (Java/Spring Boot):**
```bash
cd backend
./mvnw spring-boot:run
```

3. **Rodando o Frontend (React):**
```bash
cd frontend
npm install
npm run dev
```

## Endpoints

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST   | /api/lotes | Upload de CSV (retorna 202) |
| GET    | /api/lotes/{id}/status | SSE do progresso do lote |
| GET    | /api/leads?nome=&email=&origem=&page=0&size=20 | Busca paginada de leads |
| GET    | /api/dashboard | Métricas do sistema |

## Formato do CSV

```csv
nome,email,telefone,origem,data_cadastro
João Silva,joao@email.com,11999999999,website,2024-01-15
```
