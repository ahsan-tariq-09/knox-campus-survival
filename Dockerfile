FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /build

COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/
COPY client/build.gradle client/build.gradle
COPY server/build.gradle server/build.gradle
COPY server/src/ server/src/

RUN sh ./gradlew --no-daemon :server:bootJar

FROM eclipse-temurin:21-jre-noble
WORKDIR /app

RUN groupadd --system game && useradd --system --gid game game \
    && install -d -o game -g game /app/saved-games
COPY --from=build /build/server/build/libs/server-1.0.0.jar /app/server.jar

USER game
ENV PORT=8080
EXPOSE 8080
CMD ["sh", "-c", "exec java -jar /app/server.jar --server.address=0.0.0.0 --server.port=\"$PORT\""]
