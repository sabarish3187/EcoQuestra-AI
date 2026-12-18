services:
  postgis:
    image: postgis/postgis:16-3.4
    environment:
      POSTGRES_DB: ecoquestra
      POSTGRES_USER: ${POSTGRES_USER}
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - postgis_data:/var/lib/postgresql/data

volumes:
  postgis_data:
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/ecoquestra-backend-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
