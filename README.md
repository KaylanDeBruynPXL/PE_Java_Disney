# Disney Appearance API - Java Advanced PE

## 1. Beschrijving
Spring Boot REST API waarmee gebruikers Disney-figuren kunnen spotten en koppelen aan
attractieparken via de externe Disney API (`https://api.disneyapi.dev/`). Opgebouwd volgens
de 3-lagen architectuur (API, Service, Persistence) met Spring Security (Basic Auth).

## 2. Bonus 1: MySQL Database opstarten met Docker
1. Zorg dat Docker Desktop actief is.
2. Start de MySQL-container vanuit de hoofdmap van het project:
```bash
docker compose -f src/main/docker/docker-compose.yml up -d
```
3. De applicatie verbindt automatisch via `src/main/resources/application.properties`:
- **URL:** `jdbc:mysql://localhost:3306/disneydb`
- **Username:** `user`
- **Password:** `password`

## 3. Applicatie starten & API Documentatie
- Start `ActivityApplication` in IntelliJ (of via `./mvnw spring-boot:run`).
- Open Swagger UI in de browser: `http://localhost:8080/api/swagger-ui.html`
- OpenAPI specificatie (JSON): `http://localhost:8080/api/api-docs`

## 4. Endpoints Overzicht

| Actie | HTTP Methode & Endpoint | Auth | Verwachte Status |
| :--- | :--- | :--- | :--- |
| Gebruiker registreren | `POST /api/users` | Geen | `201 Created` (`400` bij ongeldige input of duplicaat) |
| Profiel wijzigen | `PUT /api/users/{id}` | Basic Auth | `200 OK` (`400` bij ongeldige input, `401` zonder geldige auth, `403` bij ander ID) |
| Disney figuur spotten | `POST /api/disney/appearance` | Basic Auth | `201 Created` (`400` bij ongeldige naam/datum, `401` zonder geldige auth) |
| Alle spots ophalen | `GET /api/disney/appearance` | Basic Auth | `200 OK` (gegroepeerd per `disneyId`, `401` zonder geldige auth) |
| Spot verwijderen | `DELETE /api/disney/appearance/{id}` | Basic Auth | `200 OK` (`401` zonder geldige auth, `403` ander, `404` onbekend) |
| Statistieken bekijken | `GET /api/users/stats` | Basic Auth | `200 OK` (`401` zonder geldige auth) |

## 5. Unit Testen uitvoeren
```bash
./mvnw test
```
