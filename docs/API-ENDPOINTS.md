# Bandit Backend API Documentation

**Base URL:** `http://localhost:8080`
**Authentication:** Bearer token (JWT from Keycloak)
**Total Endpoints:** 39

---

## Authentication

### Get Access Token
```
POST http://localhost:8180/realms/bandit-platform/protocol/openid-connect/token
Content-Type: application/x-www-form-urlencoded

client_id=bandit-backend&client_secret=sJi6NzxbQeM5yAqFCGQVCMoTZ9EwgKHm&grant_type=password&username={email}&password={password}
```

**Response:**
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIs...",
  "refresh_token": "eyJhbGciOiJIUzI1NiIs...",
  "token_type": "Bearer",
  "expires_in": 300
}
```

**Usage:** Add header to all requests:
```
Authorization: Bearer {access_token}
```

---

## User Endpoints (11)

### GET `/` - Auto-register User
Registers user from JWT claims on first access.

**Response:** `UserResponseDto`

---

### POST `/users` - Create User
```json
{
  "username": "string",
  "email": "string",
  "givenName": "string",
  "familyName": "string"
}
```

---

### PUT `/users` - Update User
```json
{
  "id": "uuid",
  "username": "string",
  "email": "string",
  "givenName": "string",
  "familyName": "string"
}
```

---

### DELETE `/users` - Delete User
```json
{
  "id": "uuid"
}
```

---

### GET `/users/{id}` - Get User by ID

**Response:**
```json
{
  "id": "uuid",
  "username": "string",
  "email": "string",
  "givenName": "string",
  "familyName": "string",
  "role": "USER | ADMIN",
  "keycloakId": "string"
}
```

---

### GET `/users` - Get All Users

**Response:** `UserResponseDto[]`

---

### GET `/users/username/{username}` - Get User by Username

**Response:** `UserResponseDto`

---

### GET `/users/email/{email}` - Get User by Email

**Response:** `UserResponseDto`

---

### GET `/users/search/email?email={query}` - Search by Email (partial)

**Response:** `UserResponseDto[]`

---

### GET `/users/search/username?username={query}` - Search by Username (partial)

**Response:** `UserResponseDto[]`

---

### GET `/users/search?query={query}` - General Search

**Response:** `UserResponseDto[]`

---

## Game Endpoints (3)

### POST `/create-game` - Create Game
```json
{
  "title": "TicTacToe",
  "description": "Classic game",
  "numberOfPlayers": 2,
  "gameType": "TICTACTOE",
  "hasAi": true,
  "aiLevels": ["easy", "intermediate", "hard"]
}
```

**Response:**
```json
{
  "id": "uuid",
  "title": "string",
  "description": "string",
  "numberOfPlayers": 2,
  "gameType": "TICTACTOE",
  "hasAi": true,
  "aiLevels": ["easy", "intermediate", "hard"]
}
```

---

### GET `/all-games` - Get All Games

**Response:** `GameResponseDto[]`

---

### PUT `/users/favourite-games/add` - Add to Favorites
```json
{
  "userId": "uuid",
  "gameId": "uuid"
}
```

---

## Lobby Endpoints (9)

### POST `/users/{userId}/lobbies` - Create Lobby
```json
{
  "gameId": "uuid"
}
```

**Response:**
```json
{
  "id": "uuid",
  "gameId": "uuid",
  "createdBy": "uuid",
  "participants": ["uuid"],
  "status": "WAITING | IN_PROGRESS | COMPLETED | CANCELLED",
  "currentPlayers": 1,
  "maxPlayers": 2,
  "minPlayers": 2,
  "createdAt": "2025-12-24T10:00:00"
}
```

---

### GET `/games/{gameId}/lobbies` - Get Lobbies for Game

**Response:** `LobbyResponseDto[]`

---

### POST `/lobbies/{lobbyId}/join?userId={userId}` - Join Lobby

**Response:** `LobbyResponseDto`

---

### POST `/lobbies/{lobbyId}/leave?userId={userId}` - Leave Lobby

**Response:** `LobbyResponseDto`

---

### POST `/api/lobbies/{lobbyId}/start` - Start Game

**Response:**
```json
{
  "sessionId": "uuid",
  "message": "Game started successfully"
}
```

---

### POST `/lobbies/{lobbyId}/invite` - Send Invitation
```json
{
  "inviteeId": "uuid"
}
```

---

### POST `/invitations/{invitationId}/accept` - Accept Invitation

**Response:**
```json
{
  "success": true,
  "lobbyId": "uuid"
}
```

---

### POST `/invitations/{invitationId}/decline` - Decline Invitation

**Response:**
```json
{
  "success": true
}
```

---

### GET `/users/{userId}/invitations` - Get Pending Invitations

**Response:**
```json
[
  {
    "invitationId": "uuid",
    "lobbyId": "uuid",
    "inviterId": "uuid",
    "inviteeId": "uuid",
    "gameName": "TicTacToe",
    "inviterName": "John",
    "status": "PENDING | ACCEPTED | DECLINED | EXPIRED",
    "createdAt": "2025-12-24T10:00:00",
    "expiresAt": "2025-12-24T11:00:00"
  }
]
```

---

## Session Endpoints (5) - Game Module

### POST `/api/sessions` - Create Session (Async)
```json
{
  "lobbyId": "uuid",
  "gameId": "uuid",
  "participants": ["uuid"],
  "mode": "pvai",
  "playerSymbol": "X",
  "aiDifficulty": "easy | intermediate | hard"
}
```

**Response:**
```json
{
  "id": "uuid",
  "lobbyId": "uuid",
  "gameId": "uuid",
  "externalGameId": null,
  "participants": ["uuid"],
  "currentTurn": "uuid",
  "status": "WAITING",
  "gameMode": "pvai",
  "createdAt": "2025-12-24T10:00:00"
}
```

**Note:** Returns `status: WAITING`. Poll `GET /api/sessions/{id}` until `status: IN_PROGRESS`.

---

### GET `/api/sessions/{sessionId}` - Get Session Status

**Response:**
```json
{
  "id": "uuid",
  "lobbyId": "uuid",
  "gameId": "uuid",
  "externalGameId": "uuid",
  "participants": ["uuid"],
  "currentTurn": "uuid",
  "status": "WAITING | IN_PROGRESS | COMPLETED | CANCELLED",
  "gameMode": "pvai | pvp",
  "createdAt": "2025-12-24T10:00:00"
}
```

---

### GET `/api/sessions/{sessionId}/state` - Get Game State

**Response:**
```json
{
  "gameId": "uuid",
  "board": [
    ["X", "", "O"],
    ["", "X", ""],
    ["", "", ""]
  ],
  "currentTurn": "X | O",
  "gameStatus": "in_progress | x_wins | o_wins | draw",
  "winner": "X | O | null",
  "playerSymbol": "X | O",
  "aiDifficulty": "easy | intermediate | hard",
  "mode": "pvai | pvp"
}
```

---

### POST `/api/sessions/{sessionId}/moves?playerId={playerId}` - Make Move
```json
{
  "row": 0,
  "col": 0
}
```

**Response:** `GameStateResponseDto` or error message

---

### GET `/api/sessions/health/tictactoe` - TicTacToe Health Check

**Response:** `"TicTacToe service is healthy"` or 503

---

## Friend Endpoints (7)

### POST `/create-friend-request` - Send Friend Request
```json
{
  "receiverId": "uuid"
}
```

**Response:**
```json
{
  "id": "uuid",
  "senderId": "uuid",
  "receiverId": "uuid",
  "status": "PENDING",
  "requestedAt": "2025-12-24T10:00:00",
  "respondedAt": null,
  "requestType": "OUTGOING"
}
```

---

### PUT `/accept-friend-request` - Accept Friend Request
```json
{
  "requestId": "uuid"
}
```

---

### PUT `/reject-friend-request` - Reject Friend Request
```json
{
  "requestId": "uuid"
}
```

---

### GET `/my-friend-requests/sent` - Get Sent Requests

**Response:** `FriendRequestResponseDto[]`

---

### GET `/my-friend-requests/received` - Get Received Requests

**Response:** `FriendRequestResponseDto[]`

---

### GET `/my-friendships` - Get Friendships

**Response:**
```json
[
  {
    "id": "uuid",
    "userId": "uuid",
    "friendId": "uuid",
    "createdAt": "2025-12-24T10:00:00"
  }
]
```

---

### DELETE `/friendships` - Remove Friend
```json
{
  "friendshipId": "uuid"
}
```

---

## Achievement Endpoints (4)

### POST `/create-game-achievement` - Create Achievement (Admin)
```json
{
  "gameId": "uuid",
  "name": "First Win",
  "description": "Win your first game",
  "criteria": "wins >= 1"
}
```

**Response:**
```json
{
  "id": "uuid",
  "gameId": "uuid",
  "name": "string",
  "description": "string",
  "criteria": "string"
}
```

---

### GET `/games/{gameId}/achievements` - Get Game Achievements

**Response:** `GameAchievementResponseDto[]`

---

### GET `/users/{userId}/games/{gameId}/achievements` - Get User Achievements

**Response:**
```json
{
  "unlockedAchievements": [
    {
      "id": "uuid",
      "gameId": "uuid",
      "name": "First Win",
      "description": "Win your first game",
      "criteria": "wins >= 1",
      "unlockedAt": "2025-12-24T10:00:00"
    }
  ],
  "lockedAchievements": [
    {
      "id": "uuid",
      "gameId": "uuid",
      "name": "Master",
      "description": "Win 100 games",
      "criteria": "wins >= 100"
    }
  ],
  "progressPercentage": 50.0
}
```

---

### POST `/users/{userId}/achievements/{achievementId}/unlock` - Unlock Achievement

**Response:**
```json
{
  "success": true,
  "achievementId": "uuid",
  "unlockedAt": "2025-12-24T10:00:00"
}
```

---

## Typical Game Flow

1. **Login** - Get JWT token from Keycloak
2. **Auto-register** - `GET /` with Bearer token
3. **Browse games** - `GET /all-games`
4. **Create lobby** - `POST /users/{userId}/lobbies`
5. **Invite friends** (optional) - `POST /lobbies/{lobbyId}/invite`
6. **Wait for players** or start solo - `POST /api/lobbies/{lobbyId}/start`
7. **Create session** - `POST /api/sessions` (returns `WAITING`)
8. **Poll session** - `GET /api/sessions/{id}` until `IN_PROGRESS`
9. **Make moves** - `POST /api/sessions/{id}/moves?playerId={id}`
10. **Get state** - `GET /api/sessions/{id}/state` to see board
11. **Game ends** - Session status becomes `COMPLETED`

---

## Error Responses

All endpoints may return:

- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Missing/invalid token
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

Error format:
```json
{
  "timestamp": "2025-12-24T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/sessions"
}
```
