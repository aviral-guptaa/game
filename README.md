# Multiplayer Quiz Game Backend

Spring Boot backend for the multiplayer quiz game system described in the Notion spec. It supports the Admin Panel, Player Client, and Spectator Screen with REST APIs, STOMP WebSocket events, PostgreSQL persistence, Flyway migrations, and in-memory active game state.

## Stack

- Java 17
- Spring Boot 3.3
- Spring Web, Validation, Data JPA, WebSocket, Security
- PostgreSQL
- Flyway
- springdoc OpenAPI / Swagger UI

## Features Implemented

- Game creation with join code and admin token
- Player join and rejoin token flow
- Question CRUD entry point for all core question types
- Round rule configuration for elimination mode
- Real-time phase changes and answer updates through STOMP
- In-memory active state using `ConcurrentHashMap`
- Timer auto-close scheduler
- Scoring, leaderboard, manual elimination, and open-input awards
- Spectator and admin read models

## Run

1. Create a PostgreSQL database named `quiz_game`.
2. Set environment variables if needed:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/quiz_game
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export QUIZ_MEDIA_PATH=uploads
```

3. Start the app:

```bash
./mvnw spring-boot:run
```

4. Open Swagger UI:

`http://localhost:8080/swagger-ui.html`

## WebSocket

- Endpoint: `/ws`
- Subscribe: `/topic/game/{gameId}`
- Player queue: `/queue/player/{playerId}`
- Send messages to:
  - `/app/answer`
  - `/app/lifeline`
  - `/app/rejoin`

## Notes

- Admin endpoints require `X-Admin-Token`.
- Player answer and lifeline endpoints require `X-Rejoin-Token`.
- Uploaded media is stored on the local filesystem and the absolute path is saved in the database.
- This implementation is a strong core scaffold; some advanced optional modes from the Notion spec still need deeper iteration.
