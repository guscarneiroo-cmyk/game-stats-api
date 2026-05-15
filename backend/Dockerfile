# --- Stage 1: Build ---
# Usa uma imagem Maven completa para compilar e empacotar a aplicação.
# O cache de dependências Maven é separado em uma camada anterior para acelerar builds.
FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /app

# Copia só o pom.xml primeiro para aproveitar o cache de layers do Docker.
# As dependências só são re-baixadas se o pom.xml mudar.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Copia o restante do código e compila, pulando os testes
# (os testes já rodaram no job de CI antes desse passo)
COPY src ./src
RUN mvn package -DskipTests -q

# --- Stage 2: Runtime ---
# Usa uma imagem JRE mínima (Alpine) para a imagem final.
# Resultado: imagem muito menor (~180MB vs ~600MB+)
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copia somente o JAR gerado no stage de build
COPY --from=builder /app/target/*.jar app.jar

# Porta exposta pela aplicação Spring Boot
EXPOSE 8080

# Comando de inicialização
ENTRYPOINT ["java", "-jar", "app.jar"]
