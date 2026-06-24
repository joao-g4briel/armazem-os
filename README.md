# 🏗️ ArmazémOS

**SaaS de Controle de Estoque para Armazéns de Materiais de Construção**

> Stack: Java 21 · Spring Boot 3.3 · Thymeleaf · AdminLTE 3 · PostgreSQL · Flyway · Spring Security

---

## 📋 Funcionalidades (MVP)

### ✅ Implementado
| Módulo | Funcionalidades |
|---|---|
| **Dashboard** | KPIs em tempo real, alertas de estoque crítico, últimas movimentações |
| **Produtos** | CRUD completo, busca com filtros, paginação, inativação |
| **Estoque** | Posição atual de todos os produtos, indicadores visuais (normal/crítico/zerado) |
| **Movimentações** | Entrada, Saída, Ajuste e Devolução com histórico completo |
| **Categorias** | Cadastro de categorias para organização dos produtos |
| **Fornecedores** | Cadastro com CNPJ, contato e vínculo com produtos |
| **Segurança** | Login/logout, perfis (ADMIN, OPERADOR, VISUALIZADOR) |

### 🚀 Próximas Evoluções (arquitetura já preparada)
- [ ] **Vendas** — Ordens de venda, PDV, integração com estoque
- [ ] **Orçamentos** — Geração de PDF, validade, conversão em venda
- [ ] **Clientes** — CRM básico, histórico de compras
- [ ] **Relatórios** — Curva ABC, giro de estoque, exportação Excel/PDF
- [ ] **API REST** — Endpoints para integração com apps mobile
- [ ] **Multi-tenant** — Suporte a múltiplas filiais/empresas

---

## 🚀 Como Rodar

### Pré-requisitos
- Java 21+
- Maven 3.9+
- Docker Desktop

### 1. Suba o banco de dados
```bash
docker-compose up -d
```

### 2. Execute o projeto
```bash
./mvnw spring-boot:run
```

### 3. Acesse
- **Aplicação:** http://localhost:8080
- **Login:** `admin@armazem.com` / `admin123`
- **pgAdmin:** http://localhost:5050

> ⚠️ Troque a senha do admin em produção!

---

## 🗂️ Estrutura do Projeto

```
armazem-os/
├── src/main/java/com/armazemos/armazem/
│   ├── config/             # Configurações gerais
│   ├── controller/         # Controllers MVC
│   ├── dto/                # Data Transfer Objects
│   ├── entity/             # Entidades JPA
│   ├── enums/              # Enumerações
│   ├── repository/         # Interfaces JPA Repository
│   ├── security/           # Spring Security config
│   └── service/            # Regras de negócio
│
├── src/main/resources/
│   ├── db/migration/       # Migrações Flyway
│   ├── templates/          # Templates Thymeleaf + AdminLTE
│   │   ├── auth/           # Login
│   │   ├── dashboard/      # Dashboard principal
│   │   ├── estoque/        # Posição e movimentações
│   │   ├── layout/         # Layout base
│   │   └── produto/        # CRUD de produtos
│   └── application.yml     # Configuração por perfil
│
└── docker-compose.yml      # PostgreSQL + pgAdmin
```

---

## 🏗️ Entidades

```
Produto ─── Categoria
   │
   ├── Fornecedor
   │
   └── Estoque (1:1, saldo atual)
         │
         └── MovimentacaoEstoque (N movimentações)
                   │
                   └── Usuario (quem registrou)
```

---

## 🔐 Perfis de Acesso

| Perfil | Acesso |
|---|---|
| **ADMIN** | Tudo, incluindo gerenciar usuários |
| **OPERADOR** | Produtos, estoque, movimentações |
| **VISUALIZADOR** | Somente leitura |

---

## 🧩 Tecnologias

| Tecnologia | Versão | Uso |
|---|---|---|
| Java | 21 | Linguagem principal |
| Spring Boot | 3.3 | Framework web |
| Spring Security | 6 | Autenticação e autorização |
| Spring Data JPA | 3.3 | Persistência |
| Hibernate | 6 | ORM |
| PostgreSQL | 16 | Banco de dados |
| Flyway | 10 | Migrations |
| Thymeleaf | 3.1 | Template engine |
| AdminLTE | 3.2 | UI Framework |
| Lombok | latest | Redução de boilerplate |

---

## 📦 Comandos Úteis

```bash
# Build
./mvnw clean package -DskipTests

# Rodar com perfil prod
java -jar target/armazem-os-1.0.0.jar --spring.profiles.active=prod

# Parar banco
docker-compose down

# Ver logs do banco
docker logs armazem_os_db
```

---

*Desenvolvido com Java 21 + Spring Boot 3 · Pronto para evoluir para vendas* 🏗️
