# Etapa 1: compila o projeto (precisa do JDK)
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
# Baixa as dependências antes do código, para o Docker reaproveitar esta camada
RUN ./mvnw -B dependency:go-offline
COPY src src
RUN ./mvnw -B package -DskipTests

# Etapa 2: só executa (o JRE é menor que o JDK)
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system gocoffe
# O usuário gocoffe precisa ser dono da pasta para gravar as fotos
RUN mkdir -p /app/uploads/photos && chown -R gocoffe /app/uploads
USER gocoffe
COPY --from=build /app/target/gocoffe-api-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
