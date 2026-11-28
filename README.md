# ☕ Starbucks Landing Page (Clone) — Portfólio

Landing page inspirada no site da Starbucks, desenvolvida como projeto de portfólio, com sistema de pedidos integrado a um back-end e a um banco de dados.

O back-end existe em **duas versões com o mesmo contrato de API**: uma em **Python (FastAPI)** e outra em **Java (Spring Boot)**. O front-end funciona com qualquer uma das duas, sem nenhuma alteração.

> ⚠️ Este é um projeto de estudo/portfólio, sem relação com a Starbucks Corporation e sem fins comerciais. Não é um projeto de cliente/produção.

## 🎯 Objetivo

Praticar e demonstrar habilidades de desenvolvimento full stack através da recriação de uma landing page visualmente rica, com front-end (HTML, CSS e JavaScript) contendo animações e interações elaboradas, integrado a um back-end e a um banco de dados **PostgreSQL**.

A segunda versão do back-end, em Java, foi criada migrando a versão em Python camada por camada, mantendo as mesmas rotas, os mesmos campos JSON e os mesmos status codes.

## 🚀 Tecnologias utilizadas

**Front-end**
- **HTML5**
- **CSS3** (variáveis CSS, Flexbox, animações com `@keyframes`, transições, media queries para responsividade)
- **JavaScript** (Vanilla JS — `fetch`, `IntersectionObserver`, `requestAnimationFrame`)
- **Font Awesome** (ícones)
- **Google Fonts** (Poppins, Mulish, Open Sans)

**Back-end — versão Python** (`src/Back-end/`)
- **Python**
- **FastAPI** (API REST)
- **SQLAlchemy** (ORM)
- **Pydantic** (validação de dados)

**Back-end — versão Java** (`backend-java/`)
- **Java 21**
- **Spring Boot 3.5** (Spring Web, Spring Data JPA com Hibernate, Bean Validation)
- **Maven** (via Maven Wrapper, sem precisar instalar o Maven)
- **JUnit 5, Mockito, MockMvc e Testcontainers** (testes)

**Banco de dados**
- **PostgreSQL** (o mesmo banco para as duas versões)

## ✨ Funcionalidades

**Front-end / UX**
- Scroll Reveal (fade-in/out ao entrar na tela)
- Smooth Scroll com easing customizado
- Scrollspy (destaque do item de menu conforme a seção visível)
- Back to Top Button com fade e slide-in
- Micro-interações em botões (hover lift / press)
- Elevação de cards no hover
- Zoom suave em imagens no hover
- Animação de flutuação (float) em loop
- Menu mobile com slide toggle / accordion

**Sistema de pedidos (full stack)**
- Listagem de produtos carregada dinamicamente do banco de dados via API
- Criação de pedidos, calculando preço por tamanho (Pequeno/Médio/Grande) e quantidade
- Exclusão de pedidos, refletindo tanto na interface quanto no banco de dados
- Consulta de pedidos com nome do produto e preço unitário/total via `JOIN` (view `orders_detalhado`)

## 🗄️ Modelagem do banco de dados

- **`products`**: catálogo de produtos, com preços por tamanho (`price_small`, `price_medium`, `price_large`)
- **`orders`**: pedidos realizados, referenciando o produto via chave estrangeira (`product_id`)
- **`orders_detalhado`** (view): junta `orders` e `products` para exibir nome do produto, preço unitário e preço total sem duplicar dados

## 🔌 Endpoints da API

As duas versões respondem exatamente da mesma forma.

| Método | Rota | Corpo da requisição | Sucesso | Erros |
|--------|------|---------------------|---------|-------|
| GET | `/products` | — | `200` lista de produtos | — |
| POST | `/orders` | `{"customer_name", "product_id", "size", "quantity"}` (`quantity` é opcional, padrão 1) | `200` pedido criado, com `id` e `created_at` | `404` produto não encontrado · `422` dados inválidos |
| DELETE | `/orders/{order_id}` | — | `200` `{"detail": "Pedido removido com sucesso"}` | `404` pedido não encontrado · `422` id não numérico |

Os erros seguem o formato do FastAPI: `{"detail": "Pedido não encontrado"}`.

**Diferença intencional na versão Java:** ela valida mais o pedido. Recusa com `422` nome vazio ou com mais de 50 caracteres, quantidade menor que 1 e tamanho diferente de `Pequeno`, `Médio` ou `Grande`. O corpo do erro lista cada campo:

```json
{"detail": [{"field": "quantity", "message": "A quantidade deve ser pelo menos 1"}]}
```

## 🔄 Python × Java: equivalência das peças

| Papel | Python | Java |
|-------|--------|------|
| Framework web / rotas | FastAPI (`@app.get`, `@app.post`) | Spring Web (`@RestController`, `@GetMapping`, `@PostMapping`) |
| Servidor | Uvicorn | Tomcat embutido no Spring Boot |
| ORM | SQLAlchemy | Spring Data JPA (Hibernate) |
| Mapeamento das tabelas | `models.py` (`class Product(Base)`) | `entity/` (`@Entity class Product`) |
| Consultas ao banco | `db.query(models.Product)` | `ProductRepository extends JpaRepository` |
| Schemas de entrada e saída | Pydantic (`BaseModel`) | DTOs em `record` (`dto/`) |
| Validação | tipos do Pydantic | Bean Validation (`@NotBlank`, `@Min`, `@Pattern`) |
| Sessão do banco por requisição | `Depends(get_db)` | injeção de dependência pelo construtor |
| Commit / rollback | `db.commit()` | `@Transactional` no service |
| Erros HTTP | `raise HTTPException(404, ...)` | exceção própria + `@RestControllerAdvice` |
| CORS | `CORSMiddleware` | `WebMvcConfigurer` (`config/CorsConfig`) |
| Variáveis de ambiente | `python-dotenv` (`load_dotenv()`) | `spring.config.import` lendo o mesmo `.env` |
| Dependências | `pip install ...` | `pom.xml` (Maven) |

## 📁 Estrutura do projeto

```
LanginPage_Starbucks_BC_PY/
├── index.html
├── .env                      ← credenciais do banco (não versionado)
├── src/
│   ├── css/
│   ├── js/
│   │   └── script.js
│   ├── images/
│   └── Back-end/             ← versão Python (FastAPI)
│       ├── main.py
│       ├── database.py
│       ├── models.py
│       └── schemas.py
└── backend-java/             ← versão Java (Spring Boot)
    ├── pom.xml
    ├── mvnw / mvnw.cmd       ← Maven Wrapper
    └── src/
        ├── main/java/com/murillo/starbucks/
        │   ├── controller/   ← rotas HTTP
        │   ├── service/      ← regras de negócio
        │   ├── repository/   ← acesso ao banco
        │   ├── entity/       ← tabelas mapeadas (JPA)
        │   ├── dto/          ← JSON de entrada e saída
        │   ├── exception/    ← tratamento de erros centralizado
        │   └── config/       ← CORS e formatação de datas
        ├── main/resources/application.properties
        └── test/             ← testes unitários, de contrato e de integração
```

## 🗺️ Status do projeto

- [x] Landing page front-end (HTML/CSS/JS)
- [x] Back-end em Python (FastAPI)
- [x] Banco de dados PostgreSQL
- [x] Integração front-end + back-end (CRUD de pedidos)
- [x] Back-end em Java (Spring Boot) com o mesmo contrato de API
- [ ] Deploy (front-end e back-end hospedados)

**Próximo passo:** publicar o projeto online. O front-end pode ser hospedado na Vercel; o back-end e o banco (PostgreSQL) precisam de um serviço como Render ou Railway.

## 💻 Como rodar localmente

### 1. Clone o repositório
```bash
git clone https://github.com/MurilloMoya/starbucks-order-app.git
cd starbucks-order-app
```

### 2. Configure o banco de dados
Com o PostgreSQL instalado e rodando, crie o banco:
```sql
CREATE DATABASE starbucks_db;
```

Depois crie as tabelas `products` e `orders` e cadastre os produtos. O script em [`backend-java/src/test/resources/db/schema.sql`](backend-java/src/test/resources/db/schema.sql) cria as duas tabelas e cadastra os 7 produtos. A view `orders_detalhado` é opcional: a API não depende dela.

### 3. Crie o arquivo `.env` na raiz do projeto
As duas versões do back-end leem este mesmo arquivo:
```env
DB_USER=seu_usuario
DB_PASSWORD=sua_senha
DB_HOST=localhost
DB_PORT=5432
DB_NAME=starbucks_db
```

| Variável | Obrigatória | Padrão | Descrição |
|----------|-------------|--------|-----------|
| `DB_USER` | sim | — | usuário do PostgreSQL |
| `DB_PASSWORD` | sim | — | senha do PostgreSQL |
| `DB_NAME` | sim | — | nome do banco |
| `DB_HOST` | não (Java) | `localhost` | endereço do banco |
| `DB_PORT` | não (Java) | `5432` | porta do banco |
| `PORT` | não (só Java) | `8080` | porta da API Java |

> O `.env` está no `.gitignore`. Nunca coloque credenciais direto no código.

### 4. Rode UMA das versões do back-end

O front-end chama a API em `http://localhost:8080` (constante `API_URL` no topo de `src/js/script.js`), a porta padrão da versão Java.

#### Opção A — Python (FastAPI)

Pré-requisito: Python 3.10+
```bash
cd src/Back-end
pip install fastapi uvicorn sqlalchemy psycopg2-binary python-dotenv
uvicorn main:app --reload
```
Documentação interativa em `http://localhost:8000/docs`.

#### Opção B — Java (Spring Boot)

Pré-requisito: **JDK 21**. O Maven não precisa estar instalado: o Maven Wrapper (`mvnw`) baixa a versão certa sozinho.

```bash
cd backend-java

# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (cmd ou PowerShell)
mvnw.cmd spring-boot:run
```

Se você tiver mais de um JDK instalado, aponte o `JAVA_HOME` para o JDK 21 antes de rodar.

A configuração fica em [`application.properties`](backend-java/src/main/resources/application.properties). O Hibernate roda com `ddl-auto=validate`: ele só confere se as entities batem com as tabelas e nunca altera o schema.

### 5. Abra o front-end
Abra o `index.html` no navegador (ou use a extensão *Live Server* no VSCode) com a API já rodando.

## 🧪 Testes (versão Java)

```bash
cd backend-java
./mvnw test
```

São 26 testes, em três níveis:
- **Unitários** (`service/`): regras de negócio com JUnit 5 e Mockito, sem banco.
- **Contrato da API** (`ApiContractWebTest`): MockMvc conferindo rotas, nomes dos campos JSON, status codes, erros e CORS.
- **Integração** (`OrderApiIntegrationTest`): a aplicação inteira contra um PostgreSQL real, criado pelo Testcontainers e descartado no fim do teste.

O teste de integração precisa do **Docker** rodando. Ele não usa o seu banco nem o `.env`.

## 🙌 Créditos

- **Base do front-end (HTML/CSS/JS) e animações**: desenvolvida a partir de conteúdo de [**Larissa Kich**](https://www.youtube.com/watch?v=ik-njdH5Q5c&t=1626s).
- **Melhorias e ajustes no front-end**: autoria própria (Murillo).
- **Back-end (Python/FastAPI e Java/Spring Boot) e banco de dados (PostgreSQL)**: autoria própria (Murillo).

## 👤 Autor

**Murillo Moya Martins**

---

*Projeto desenvolvido com fins de estudo e portfólio.*
