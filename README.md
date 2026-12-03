# ☕ Starbucks Landing Page (Clone) — Portfólio

Landing page inspirada no site da Starbucks, desenvolvida como projeto de portfólio, com sistema de pedidos integrado a um back-end em **Java (Spring Boot)** e a um banco de dados **PostgreSQL**.

> ⚠️ Este é um projeto de estudo/portfólio, sem relação com a Starbucks Corporation e sem fins comerciais. Não é um projeto de cliente/produção.

## 🎯 Objetivo

Praticar e demonstrar habilidades de desenvolvimento full stack através da recriação de uma landing page visualmente rica, com front-end (HTML, CSS e JavaScript) contendo animações e interações elaboradas, integrado a uma API REST em Spring Boot e a um banco de dados PostgreSQL.

O back-end começou em Python (FastAPI) e foi migrado para Java mantendo o mesmo contrato de API. Veja o [histórico da migração](#-histórico-da-migração).

## 🌐 Projeto online

- **Site:** https://coffee-clone-murillo.netlify.app
- **API:** https://coffee-clone-api.onrender.com/products

> A API roda no plano gratuito do Render, que "dorme" depois de 15 minutos sem uso. No primeiro acesso, o cardápio pode levar até 2 minutos para carregar. A página mostra um aviso enquanto isso.

## 🚀 Tecnologias utilizadas

**Front-end**
- **HTML5**
- **CSS3** (variáveis CSS, Flexbox, animações com `@keyframes`, transições, media queries para responsividade)
- **JavaScript** (Vanilla JS — `fetch`, `IntersectionObserver`, `requestAnimationFrame`)
- **Font Awesome** (ícones)
- **Google Fonts** (Poppins, Mulish, Open Sans)

**Back-end** (`backend-java/`)
- **Java 21**
- **Spring Boot 3.5** (Spring Web, Spring Data JPA com Hibernate, Bean Validation)
- **Maven** (via Maven Wrapper, sem precisar instalar o Maven)
- **JUnit 5, Mockito, MockMvc e Testcontainers** (testes)

**Banco de dados**
- **PostgreSQL**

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

| Método | Rota | Corpo da requisição | Sucesso | Erros |
|--------|------|---------------------|---------|-------|
| GET | `/products` | — | `200` lista de produtos | — |
| POST | `/orders` | `{"customer_name", "product_id", "size", "quantity"}` (`quantity` é opcional, padrão 1) | `200` pedido criado, com `id` e `created_at` | `404` produto não encontrado · `422` dados inválidos |
| DELETE | `/orders/{order_id}` | — | `200` `{"detail": "Pedido removido com sucesso"}` | `404` pedido não encontrado · `422` id não numérico |

Erros simples seguem o formato `{"detail": "Pedido não encontrado"}`.

Regras de validação do pedido (`422` se alguma falhar):
- `customer_name` obrigatório, com no máximo 50 caracteres
- `quantity` maior ou igual a 1
- `size` igual a `Pequeno`, `Médio` ou `Grande`

O corpo do erro de validação lista cada campo:

```json
{"detail": [{"field": "quantity", "message": "A quantidade deve ser pelo menos 1"}]}
```

## 📁 Estrutura do projeto

```
starbucks-order-app/
├── index.html
├── .env                      ← credenciais do banco (não versionado)
├── src/
│   ├── css/
│   ├── js/
│   │   └── script.js         ← API_URL: local (localhost) ou publicada (Render)
│   └── images/
└── backend-java/
    ├── Dockerfile            ← imagem usada no deploy do Render
    ├── pom.xml
    ├── mvnw / mvnw.cmd       ← Maven Wrapper
    └── src/
        ├── main/java/com/murillo/starbucks/
        │   ├── controller/   ← rotas HTTP
        │   ├── service/      ← regras de negócio
        │   ├── dao/          ← acesso ao banco (ProdutoDAO, PedidoDAO)
        │   ├── model/        ← entidades mapeadas nas tabelas (Produto, Pedido)
        │   ├── dto/          ← JSON de entrada e saída
        │   ├── exception/    ← tratamento de erros centralizado
        │   └── config/       ← CORS e formatação de datas
        ├── main/resources/application.properties
        └── test/             ← testes unitários, de contrato e de integração
```

## 🗺️ Status do projeto

- [x] Landing page front-end (HTML/CSS/JS)
- [x] Banco de dados PostgreSQL
- [x] Back-end em Java (Spring Boot), migrado da versão em Python
- [x] Integração front-end + back-end (CRUD de pedidos)
- [ ] Migração para Spring Boot 4.x
- [x] Deploy: front-end na Netlify, API no Render e banco no Neon

## 💻 Como rodar localmente

### Pré-requisitos
- **JDK 21**
- **PostgreSQL** instalado e rodando
- **Docker** (só para rodar os testes de integração)

O Maven não precisa estar instalado: o Maven Wrapper (`mvnw`) baixa a versão certa sozinho.

### 1. Clone o repositório
```bash
git clone https://github.com/MurilloMoya/starbucks-order-app.git
cd starbucks-order-app
```

### 2. Configure o banco de dados
Crie o banco:
```sql
CREATE DATABASE starbucks_db;
```

Depois crie as tabelas e cadastre os produtos. O script [`backend-java/src/test/resources/db/schema.sql`](backend-java/src/test/resources/db/schema.sql) cria as duas tabelas e cadastra os 7 produtos. A view `orders_detalhado` é opcional: a API não depende dela.

### 3. Crie o arquivo `.env` na raiz do projeto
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
| `DB_HOST` | não | `localhost` | endereço do banco |
| `DB_PORT` | não | `5432` | porta do banco |
| `PORT` | não | `8080` | porta da API |
| `DB_SSLMODE` | não | `prefer` | modo SSL da conexão (`require` em bancos na nuvem, como o Neon) |
| `CORS_ALLOWED_ORIGINS` | não | `http://localhost:*,http://127.0.0.1:*` | sites que podem chamar a API pelo navegador, separados por vírgula |

> O `.env` está no `.gitignore`. Nunca coloque credenciais direto no código. Variáveis de ambiente definidas no sistema têm prioridade sobre o `.env`.

O Spring lê o `.env` no formato `.properties` do Java, que é diferente do formato `dotenv`:
- escreva os valores **sem aspas** (`DB_PASSWORD="abc"` faria as aspas virarem parte da senha);
- evite `\` nos valores, porque ela é tratada como caractere de escape (`ab\cd` vira `abcd`);
- não use `export` antes das variáveis.

A API encontra o `.env` quando é iniciada **da raiz do repositório** (ex.: pela IDE) ou **de dentro de `backend-java/`** (ex.: `./mvnw spring-boot:run`). Se iniciar de outra pasta, defina as variáveis no sistema.

### 4. Rode a API
```bash
cd backend-java

# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (cmd ou PowerShell)
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. Se você tiver mais de um JDK instalado, aponte o `JAVA_HOME` para o JDK 21 antes de rodar.

A configuração fica em [`application.properties`](backend-java/src/main/resources/application.properties). O Hibernate roda com `ddl-auto=validate`: ele só confere se as entidades batem com as tabelas e nunca altera o schema.

### 5. Abra o front-end
Com a API rodando, abra o `index.html` pela extensão *Live Server* do VSCode (ou outro servidor local, como `python -m http.server 5500`).

Abrir o arquivo direto (duplo clique, `file://`) não funciona: o navegador envia a origem `null`, e o CORS da API só libera `localhost` e `127.0.0.1`.

O endereço da API fica na constante `API_URL`, no topo de [`src/js/script.js`](src/js/script.js). Ela é escolhida automaticamente: em `localhost`/`127.0.0.1` o front usa `http://localhost:8080`; publicado, usa a API do Render. Se mudar a porta local da API, atualize essa constante também.

## 🧪 Testes

```bash
cd backend-java
./mvnw test
```

Os testes estão divididos em três níveis:
- **Unitários** (`service/`): regras de negócio com JUnit 5 e Mockito, sem banco.
- **Contrato da API** (`ApiContractWebTest`): MockMvc conferindo rotas, nomes dos campos JSON, status codes, erros e CORS.
- **Integração** (`OrderApiIntegrationTest`): a aplicação inteira contra um PostgreSQL real, criado pelo Testcontainers e descartado no fim do teste.

O teste de integração precisa do **Docker** rodando. Ele não usa o seu banco nem o `.env`.

## 📜 Histórico da migração

O back-end foi escrito primeiro em **Python (FastAPI + SQLAlchemy + Pydantic)** e depois migrado para **Java (Spring Boot)**, camada por camada, mantendo as mesmas rotas, os mesmos campos JSON e os mesmos status codes. O front-end não precisou de mudanças para trocar de back-end.

A versão em Python está preservada na tag [`v1-python`](https://github.com/MurilloMoya/starbucks-order-app/tree/v1-python). Para consultar:

```bash
git checkout v1-python
```

Equivalência entre as peças das duas versões:

| Papel | Python | Java |
|-------|--------|------|
| Framework web / rotas | FastAPI (`@app.get`, `@app.post`) | Spring Web (`@RestController`, `@GetMapping`, `@PostMapping`) |
| Servidor | Uvicorn | Tomcat embutido no Spring Boot |
| ORM | SQLAlchemy | Spring Data JPA (Hibernate) |
| Mapeamento das tabelas | `models.py` (`class Product(Base)`) | `model/` (`@Entity class Produto`) |
| Consultas ao banco | `db.query(models.Product)` | `ProdutoDAO extends JpaRepository` |
| Schemas de entrada e saída | Pydantic (`BaseModel`) | DTOs em `record` (`dto/`) |
| Validação | tipos do Pydantic | Bean Validation (`@NotBlank`, `@Min`, `@Pattern`) |
| Sessão do banco por requisição | `Depends(get_db)` | injeção de dependência pelo construtor |
| Commit / rollback | `db.commit()` | `@Transactional` no service |
| Erros HTTP | `raise HTTPException(404, ...)` | exceção própria + `@RestControllerAdvice` |
| CORS | `CORSMiddleware` | `WebMvcConfigurer` (`config/CorsConfig`) |
| Variáveis de ambiente | `python-dotenv` (`load_dotenv()`) | `spring.config.import` lendo o `.env` |
| Dependências | `pip install ...` | `pom.xml` (Maven) |

O que mudou de propósito na migração:
- **Validação mais rígida:** a versão Python aceitava nome vazio, quantidade 0 e qualquer tamanho; a versão Java recusa com `422`.
- **Formato do erro de validação:** o FastAPI devolvia a lista de erros do Pydantic (`type`, `loc`, `msg`); a versão Java devolve `{"field", "message"}`, com mensagens em português. O status continua `422`.
- **Porta:** a API passou de `8000` para `8080`.

## ☁️ Deploy

| Parte | Serviço | Como é publicada |
|-------|---------|------------------|
| Front-end | Netlify | a cada push na `main`, direto do GitHub (só arquivos versionados, então o `.env` nunca sobe) |
| API | Render (plano gratuito) | a cada push na `main`, construindo a imagem do [`backend-java/Dockerfile`](backend-java/Dockerfile) |
| Banco | Neon (PostgreSQL 18) | tabelas criadas com o mesmo DDL de [`schema.sql`](backend-java/src/test/resources/db/schema.sql) |

As credenciais do banco ficam **só nas variáveis de ambiente do Render**: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` e `DB_SSLMODE=require`. Lá também fica `CORS_ALLOWED_ORIGINS` com o domínio da Netlify, então nenhum outro site consegue chamar a API pelo navegador.

O `Dockerfile` compila o projeto com o JDK e roda o `.jar` numa imagem só com o JRE, com um usuário sem privilégios e a JVM ajustada para os 512 MB do plano gratuito. Os testes não rodam dentro do Docker, porque os de integração precisam do próprio Docker (Testcontainers). Eles rodam antes, com `./mvnw test`.

## ⚠️ Limitações conhecidas

- **Primeiro acesso lento:** no plano gratuito do Render, a API desliga depois de 15 minutos sem uso e leva até 2 minutos para voltar (o Spring Boot sozinho leva cerca de 90 segundos para subir no CPU do plano gratuito).
- **Fotos com a marca:** o logo foi trocado por texto, mas as fotos das bebidas ainda mostram a marca impressa nos copos.

- **Spring Boot 3.5 fora do suporte gratuito:** a linha 3.x deixou de receber correções gratuitas (a 3.5.16, de junho de 2026, foi a última). A migração para o **Spring Boot 4.x** está planejada.
- **`quantity: null` vira 1:** enviar `"quantity": null` explicitamente tem o mesmo efeito de não enviar o campo (vale o padrão 1), em vez de ser recusado com `422`.
- **Número em `customer_name` vira texto:** o Jackson converte automaticamente um número para texto, então `"customer_name": 123` é aceito como `"123"` em vez de ser recusado.

## 🙌 Créditos

- **Base do front-end (HTML/CSS/JS) e animações**: desenvolvida a partir de conteúdo de [**Larissa Kich**](https://www.youtube.com/watch?v=ik-njdH5Q5c&t=1626s).
- **Melhorias e ajustes no front-end**: autoria própria (Murillo).
- **Back-end (Python/FastAPI e depois Java/Spring Boot) e banco de dados (PostgreSQL)**: autoria própria (Murillo).

## 👤 Autor

**Murillo Moya Martins**

---

*Projeto desenvolvido com fins de estudo e portfólio.*
