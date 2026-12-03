# Imagem da API para o Render. Construída em dois estágios:
#   1) "build": tem o JDK completo e o Maven, compila o projeto e gera o .jar;
#   2) final: só o Java necessário para RODAR o .jar. Fica menor e sem ferramentas de build.

# ---------- Estágio 1: compilar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Primeiro só o pom e o Maven Wrapper, para baixar as dependências.
# O Docker guarda esse passo em cache: se só o código mudar, as dependências não são baixadas de novo.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -q dependency:go-offline

COPY src ./src
# -DskipTests: os testes de integração precisam de Docker (Testcontainers), que não existe aqui dentro.
# Eles rodam antes, na máquina de desenvolvimento.
RUN ./mvnw -q package -DskipTests

# ---------- Estágio 2: rodar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Roda com um usuário sem privilégios de administrador (boa prática de segurança).
RUN useradd --system --no-create-home appuser
USER appuser

COPY --from=build /app/target/starbucks-api-0.0.1-SNAPSHOT.jar app.jar

# O plano grátis do Render tem 512 MB de memória.
# MaxRAMPercentage: a JVM usa no máximo 75% disso, sobrando espaço para o resto do processo.
# SerialGC: coletor de lixo mais simples, que gasta menos memória em máquinas pequenas.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+UseSerialGC"

# A porta real vem da variável PORT, que o Render define (veja server.port no application.properties).
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
