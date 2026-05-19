# Live Chat Service

Authenticated real-time chat service for user-to-admin messaging. The service accepts STOMP/WebSocket connections, persists chat messages in PostgreSQL, broadcasts live messages, and exposes admin-facing latest-message summaries.

## Features

- WebSocket/STOMP endpoint at `/chat`
- Application message routes under `/app`
- Public message broadcasts on `/topic/public`
- Per-user chat history delivery on `/user/queue/history`
- JWT-based sender identification from token claims
- Admin and manager role handling
- PostgreSQL persistence through Spring Data JPA
- Admin REST endpoint for paged latest-message summaries

## Tech Stack

- Java 17
- Spring Boot 3.1.2
- Spring Web, WebSocket, Security, Validation, Actuator
- Spring Data JPA
- PostgreSQL
- Gradle
- Lombok
- JJWT

## Project Structure

```text
src/main/java/com/liveChat/livechatservice
├── config/        Spring Security, CORS, JWT filter, WebSocket config
├── controller/    WebSocket and admin REST endpoints
├── dto/           Request/response and pagination payloads
├── exception/     Custom exception handling
├── interceptor/   WebSocket handshake JWT support
├── model/         JPA entities
├── repository/    Spring Data repositories
├── service/       Chat business logic
└── utill/         JWT and mapping helpers
```

Tests live under `src/test/java/com/liveChat/livechatservice`.

## Local Setup

Start PostgreSQL:

```bash
docker compose up -d
```

Run the service:

```bash
./gradlew bootRun
```

The application runs on port `8004` by default.

Build and test:

```bash
./gradlew test
./gradlew build
```

Clean generated output:

```bash
./gradlew clean
```

## Configuration

Default local configuration is in `src/main/resources/application.properties`.

```properties
server.port=8004
spring.datasource.url=jdbc:postgresql://localhost:5436/livechat-service
spring.datasource.username=admin
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=update
spring.profiles.active=local
```

The dev profile reads secrets and CORS configuration from environment variables:

```bash
export JWT_SECRET_KEY=<base64-jwt-secret>
export CORS_ALLOWED_ORIGINS=http://localhost:8002
./gradlew bootRun --args='--spring.profiles.active=dev'
```

JWT settings:

- `application.security.jwt.secret-key`
- `application.security.jwt.expiration`
- `application.security.jwt.refresh-token.expiration`

Expected JWT claims include:

- `userID`: UUID used as the sender/principal ID
- `displayName`: sender display name
- `roles`: role list, where `ROLE_ADMIN` and `ROLE_MANAGER` are treated as admin responders

## Database

The included Docker Compose file starts PostgreSQL with:

```text
Host port: 5436
Database: livechat-service
Username: admin
Password: password
```

Messages are stored in the `ChatMessage` entity with sender/receiver IDs, sender/receiver types, message content, display name, and timestamp.

## WebSocket API

Connect to the STOMP endpoint with a JWT query parameter:

```text
ws://localhost:8004/chat?token=<jwt>
```

SockJS is also enabled on `/chat`.

### Send Message

Client destination:

```text
/app/sendMessage
```

Broadcast destination:

```text
/topic/public
```

Example payload:

```json
{
  "receiverId": "00000000-0000-0000-0000-000000000000",
  "content": "Hello, I need help."
}
```

The service fills `senderId`, `displayName`, `senderType`, `receiverType`, and `timestamp` from the JWT and server state. Users are marked as `senderType=user` and messages are addressed to admins. Admins and managers are marked as `senderType=admin` and messages are addressed to users.

### Request Chat History

Client destination:

```text
/app/lastMessages
```

History is delivered to:

```text
/user/queue/history
```

For a normal user, the service sends that user's message history. For an admin or manager, pass a `destinationUser` header containing the target user's UUID to receive that user's history on the admin connection.

## REST API

### Get Latest User Messages

```http
GET /admin/messages?page=1&size=10
Authorization: Bearer <jwt>
```

Returns a paged response where each item contains:

- `user`: user ID and display name
- `lastMessage`: latest message ID, content, timestamp, and sender type

Pagination is one-based at the API boundary, so `page=1` returns the first page.

## Security Notes

- WebSocket authentication is based on the `token` query parameter during handshake.
- REST requests can send `Authorization: Bearer <jwt>`.
- Current security configuration permits all request matchers while still registering the JWT filter. Tighten route authorization before exposing the service publicly.
- Local and dev CORS profiles currently allow all origins in code. Align CORS restrictions with deployment requirements.
- Do not commit real JWT secrets. Use environment variables for non-local environments.

## Docker Notes

The `Dockerfile` packages `build/libs/livechatservice-0.0.1-SNAPSHOT.jar`.

```bash
./gradlew build
docker build -t livechatservice .
docker run --rm -p 8004:8004 livechatservice
```

Note: the current `Dockerfile` exposes port `8002`, while Spring Boot is configured to run on `8004`. Update the Dockerfile or runtime port mapping if container metadata needs to match the application port.

## Development Notes

- Main package is currently `com.liveChat.livechatservice`.
- The Gradle group is `com.liveChat`.
- Keep controllers thin and place message routing/persistence behavior in `ChatService`.
- Add focused tests for service logic, repository queries, security-sensitive changes, and WebSocket/admin endpoint behavior.
