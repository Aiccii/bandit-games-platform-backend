# Bandit Platform Backend

A Spring Boot gaming platform backend that provides game discovery, lobby management, friends system, and achievements tracking with support for external game integration.

## Tech Stack

- **Framework**: Spring Boot 3.5.7 with Spring Modulith
- **Database**: PostgreSQL 17
- **Message Queue**: RabbitMQ 3.13
- **Authentication**: Keycloak (OAuth2/OIDC SSO)
- **Architecture**: Hexagonal Architecture (Ports & Adapters)

## Features

### Game Discovery
- Browse all available games (`GET /all-games`)
- View game details (`GET /games/{id}`)
- Add games to favorites (`PUT /add-game-to-favourites`)

### Lobby System
- Create public, private, or AI-only lobbies
- Join/leave lobbies with real-time participant updates
- Start games when minimum players reached
- Invite friends to private lobbies

### Friends System
- Send and receive friend requests
- Accept/reject friend requests
- View friendships and search users by email/username
- Invite friends to game lobbies

### Achievements
- Game-defined achievements with criteria evaluation
- Automatic unlock tracking based on game results
- Supported criteria: `wins >= N`, `streak >= N`, `beat_hard_ai`, `min_moves_win`
- Async evaluation via event listeners

### External Game Integration (ACL)
- Anti-Corruption Layer pattern for external games
- RabbitMQ message-based communication
- Game registration, session management, move translation
- Chess integration as reference implementation

## Project Structure

```
src/main/java/be/kdg/int5/banditbackend/
├── common/           # Shared components (security, config, events)
├── platform/         # Platform module
│   ├── domain/       # Domain entities (User, Game, Lobby, etc.)
│   ├── port/         # Ports (use case interfaces)
│   ├── core/         # Use case implementations
│   └── adapters/     # Controllers, repositories, mappers
├── game/             # Game session module
│   ├── domain/       # Session, Move, GameStats
│   ├── port/         # Game operation ports
│   ├── core/         # Game logic use cases
│   └── adapters/     # Game controllers, persistence
└── acl/              # Anti-Corruption Layers
    └── chess/        # Chess game ACL
```

## Prerequisites

- Java 21
- Docker & Docker Compose
- Maven 3.9+

## Running Locally

### Using Docker Compose

```bash
cd infrastructure
docker-compose up -d
```

This starts:
- PostgreSQL on port 5443 (mapped to 5432 internally)
- RabbitMQ on port 5672 (management UI: 15672)
- Keycloak on port 8180

### Building the Application

```bash
./mvnw clean compile
```

### Running Tests

```bash
./mvnw test
```

## API Endpoints

### Games
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/all-games` | Get all available games |
| GET | `/games/{id}` | Get game by ID |
| POST | `/create-game` | Create new game (admin) |
| PUT | `/add-game-to-favourites` | Add game to user favorites |

### Lobbies
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/games/{gameId}/lobbies` | Get available lobbies |
| POST | `/users/{userId}/lobbies` | Create a lobby |
| POST | `/lobbies/{id}/join` | Join a lobby |
| POST | `/lobbies/{id}/leave` | Leave a lobby |
| POST | `/api/lobbies/{id}/start` | Start game in lobby |
| DELETE | `/api/lobbies/{id}` | Delete a lobby |

### Friends
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/my-friendships` | Get user's friendships |
| POST | `/friend-requests` | Send friend request |
| POST | `/accept-friend-request` | Accept friend request |
| POST | `/reject-friend-request` | Reject friend request |
| GET | `/users/search/email` | Search users by email |
| GET | `/users/search/username` | Search users by username |

### Achievements
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/games/{gameId}/achievements` | Get game achievements |
| GET | `/users/{userId}/games/{gameId}/achievements` | Get user achievement progress |
| POST | `/games/{gameId}/achievements` | Create game achievement |

### Game Sessions
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/sessions` | Create game session |
| GET | `/api/sessions/{id}/state` | Get session state |
| POST | `/api/sessions/{id}/moves` | Make a move |

## Testing

### Unit Tests
Domain logic tests for Lobby, Session, FriendRequest, and AchievementCriteriaEvaluator.

```bash
./mvnw test -Dtest="*Test"
```

### Integration Tests
Full game flow tests using Testcontainers (PostgreSQL, RabbitMQ).

### HTTP Tests
Manual API tests available in `src/test/http/`:
- `session-game-flow.http` - Complete game flow
- `lobby-command.http` - Lobby operations
- `friendship-command.http` - Friend operations
- `game-achievement-command.http` - Achievement management

## External Game Integration

### Registering a New Game

Games can register via RabbitMQ by sending a `GameRegisteredMessage`:

```json
{
  "gameId": "uuid",
  "title": "Chess",
  "description": "Classic chess",
  "numberOfPlayers": 2,
  "gameType": "STRATEGY",
  "hasAi": false,
  "aiLevels": [],
  "frontendUrl": "http://chess-frontend:3001",
  "achievements": [
    {
      "id": "uuid",
      "name": "First Win",
      "description": "Win your first game",
      "criteria": "wins >= 1"
    }
  ]
}
```

### ACL Message Flow

1. **Game Registration**: External game sends registration message
2. **Session Creation**: Platform creates session, ACL translates for external game
3. **Move Handling**: ACL translates moves between platform and game
4. **Game Completion**: Results flow back through ACL for stats/achievements

See `src/main/java/be/kdg/int5/banditbackend/acl/chess/` for implementation reference.

## CI/CD Pipeline

GitLab CI pipeline with three stages:

1. **Compile**: Build validation
2. **Test**: Run all tests with Docker-in-Docker
3. **Package**: Build and push Docker image

Quality gates include dependency scanning.

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_DATASOURCE_URL` | PostgreSQL connection | `jdbc:postgresql://localhost:5432/kdg` |
| `SPRING_RABBITMQ_HOST` | RabbitMQ host | `localhost` |
| `KEYCLOAK_REALM` | Keycloak realm | `bandit-platform` |

### Application Properties

See `src/main/resources/application.properties` for full configuration.

## Test Credentials

### Keycloak Admin Console
- URL: `http://localhost:8180`
- Username: `admin`
- Password: `admin`

### Application Users (Realm: bandit-platform)

| Username | Password | Role |
|----------|----------|------|
| admin | admin | admin, user |
| testuser | password | user |
| mario | password | user |
| luigi | password | user |

### Get Access Token
```bash
curl -X POST "http://localhost:8180/realms/bandit-platform/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=bandit-frontend" \
  -d "username=admin" \
  -d "password=admin" \
  -d "grant_type=password"
```

## Authors

Team 6 - KdG Integration 5 (2025-2026)
