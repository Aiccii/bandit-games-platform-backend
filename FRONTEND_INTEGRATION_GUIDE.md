# Frontend Integration Guide - Bandit Platform

## Overview
This document provides complete backend API documentation for integrating the Bandit gaming platform frontend. It covers lobby management, game starting (including external games like Chess), and achievement tracking.

---

## ISSUE 1: Achievements Require Page Refresh

### Problem
User has to refresh the page to see newly unlocked achievements after winning a game.

### Root Cause
The frontend is not polling for achievement updates after a game ends. Achievements are evaluated asynchronously on the backend after the game completes.

### Solution: Poll for Achievements After Game Ends

**Endpoint:**
```
GET /users/{userId}/games/{gameId}/achievements
```

**Response Structure:**
```json
{
  "unlockedAchievements": [
    {
      "id": "uuid",
      "gameId": "uuid",
      "name": "First Victory",
      "description": "Win your first game",
      "criteria": "wins >= 1",
      "unlockedAt": "2025-12-30T10:30:00"
    }
  ],
  "lockedAchievements": [
    {
      "id": "uuid",
      "gameId": "uuid",
      "name": "Veteran",
      "description": "Win 10 games",
      "criteria": "wins >= 10"
    }
  ],
  "progressPercentage": 33.33
}
```

**Implementation Strategy:**
```javascript
// After a game ends, poll for achievements
async function pollAchievementsAfterGame(userId, gameId) {
  const maxAttempts = 5;
  const intervalMs = 2000; // 2 seconds

  let previousUnlockedCount = 0;

  // Get initial count
  const initial = await fetch(`/users/${userId}/games/${gameId}/achievements`);
  const initialData = await initial.json();
  previousUnlockedCount = initialData.unlockedAchievements.length;

  // Poll for new achievements
  for (let i = 0; i < maxAttempts; i++) {
    await new Promise(resolve => setTimeout(resolve, intervalMs));

    const response = await fetch(`/users/${userId}/games/${gameId}/achievements`);
    const data = await response.json();

    if (data.unlockedAchievements.length > previousUnlockedCount) {
      // New achievements unlocked - show notification
      const newAchievements = data.unlockedAchievements.slice(previousUnlockedCount);
      newAchievements.forEach(achievement => {
        showAchievementNotification(achievement);
      });
      break;
    }
  }
}
```

---

## ISSUE 2: Lobby Updates Are Slow (Few Seconds Delay)

### Problem
When a user joins a lobby, it takes several seconds before other participants see them.

### Root Cause
Frontend is likely polling too infrequently or not polling at all for lobby state updates.

### Solution: Faster Lobby Polling

**Endpoint to poll:**
```
GET /games/{gameId}/lobbies?userId={userId}
```

**Response Structure:**
```json
[
  {
    "id": "uuid",
    "gameId": "uuid",
    "createdBy": "uuid",
    "participants": ["uuid1", "uuid2"],
    "status": "WAITING",
    "visibility": "PUBLIC",
    "currentPlayers": 2,
    "maxPlayers": 2,
    "minPlayers": 2,
    "createdAt": "2025-12-30T10:00:00"
  }
]
```

**Lobby Status Values:**
- `WAITING` - Lobby is open, waiting for players
- `IN_PROGRESS` - Game has started
- `FINISHED` - Game completed

**Implementation Strategy:**
```javascript
// When user is in a lobby, poll every 1-2 seconds
function startLobbyPolling(gameId, lobbyId, userId) {
  const pollInterval = 1500; // 1.5 seconds

  const intervalId = setInterval(async () => {
    const response = await fetch(`/games/${gameId}/lobbies?userId=${userId}`);
    const lobbies = await response.json();

    const currentLobby = lobbies.find(l => l.id === lobbyId);

    if (!currentLobby) {
      // Lobby was deleted
      clearInterval(intervalId);
      redirectToLobbyList();
      return;
    }

    if (currentLobby.status === 'IN_PROGRESS') {
      // Game started by another user - need to redirect
      clearInterval(intervalId);
      handleGameStarted(currentLobby);
      return;
    }

    // Update UI with current participants
    updateLobbyUI(currentLobby);
  }, pollInterval);

  return intervalId;
}
```

---

## ISSUE 3: Chess/External Game Redirection

### Problem
When starting a Chess game, the TicTacToe popup appears instead of redirecting to the Chess game.

### Root Cause
Frontend hardcodes TicTacToe behavior instead of checking the `frontendUrl` field to determine if it's an external game.

### How External Games Work (Backend Flow)

1. **Game Registration**: Chess service registers itself via RabbitMQ with a `frontendUrl` (e.g., `http://localhost:3001`)
2. **Lobby Creation**: User creates a lobby for Chess game
3. **Start Game**: When lobby creator clicks "Start Game":
   - Backend creates a game session
   - Backend publishes `LobbyGameStartedEvent` (for ACL to track participants)
   - Backend returns response with `frontendUrl` from the Game entity
4. **Frontend Redirect**: Frontend should check `frontendUrl` and redirect accordingly

### Start Game Endpoint

**Endpoint:**
```
POST /api/lobbies/{lobbyId}/start?userId={userId}
```

**Response Structure:**
```json
{
  "lobbyId": "uuid",
  "gameId": "uuid",
  "sessionId": "uuid",
  "participants": ["uuid1", "uuid2"],
  "status": "IN_PROGRESS",
  "frontendUrl": "http://localhost:3001",  // null for internal games like TicTacToe
  "message": "Game started successfully"
}
```

### Key Logic for Frontend

```javascript
async function handleStartGame(lobbyId, userId) {
  const response = await fetch(`/api/lobbies/${lobbyId}/start?userId=${userId}`, {
    method: 'POST',
    headers: { 'Authorization': `Bearer ${token}` }
  });

  if (!response.ok) {
    const error = await response.text();
    showError(error);
    return;
  }

  const data = await response.json();

  // CRITICAL: Check frontendUrl to determine game type
  if (data.frontendUrl) {
    // EXTERNAL GAME (Chess, etc.) - Redirect to external URL
    redirectToExternalGame(data.frontendUrl, data.sessionId, lobbyId, userId);
  } else {
    // INTERNAL GAME (TicTacToe) - Show in-app game component
    showInternalGamePopup(data.sessionId, data.gameId);
  }
}

function redirectToExternalGame(frontendUrl, sessionId, lobbyId, userId) {
  const url = new URL(frontendUrl);
  url.searchParams.set('sessionId', sessionId);
  url.searchParams.set('lobbyId', lobbyId);
  url.searchParams.set('playerId', userId);

  // Full page redirect to external game
  window.location.href = url.toString();
}
```

### Detecting External Games in Lobby List

You may also want to show different UI for external vs internal games. The Game entity has a `frontendUrl` field:

**Get All Games Endpoint:**
```
GET /all-games
```

**Game Response (includes frontendUrl):**
```json
{
  "id": "uuid",
  "title": "Chess",
  "description": "Classic chess game",
  "numberOfPlayers": 2,
  "gameType": "STRATEGY",
  "hasAi": false,
  "aiLevels": [],
  "frontendUrl": "http://localhost:3001"  // External game
}
```

```json
{
  "id": "uuid",
  "title": "TicTacToe",
  "description": "Classic Tic-Tac-Toe",
  "numberOfPlayers": 2,
  "gameType": "STRATEGY",
  "hasAi": true,
  "aiLevels": ["easy", "medium", "hard"],
  "frontendUrl": null  // Internal game
}
```

---

## Complete Lobby Flow Summary

### 1. User Selects a Game
```
GET /all-games
```
- Display list of games
- Store `frontendUrl` for each game to know if it's external

### 2. User Views Available Lobbies
```
GET /games/{gameId}/lobbies?userId={userId}
```
- Poll every 2-3 seconds to show real-time lobby list
- Filter shows PUBLIC lobbies + PRIVATE lobbies user is part of

### 3. User Creates a Lobby
```
POST /users/{userId}/lobbies
Body: { "gameId": "uuid", "visibility": "PUBLIC", "isPvAI": false }
```

### 4. User Joins a Lobby
```
POST /lobbies/{lobbyId}/join?userId={userId}
```

### 5. Inside Lobby - Wait for Players
- Poll `GET /games/{gameId}/lobbies?userId={userId}` every 1-2 seconds
- Update participant list in real-time
- Check if `status` changed to `IN_PROGRESS` (another user started the game)

### 6. Start Game (Creator Only)
```
POST /api/lobbies/{lobbyId}/start?userId={userId}
```
- Check response `frontendUrl`:
  - **Has URL**: Redirect browser to external game with query params
  - **Null/empty**: Show internal game component (TicTacToe)

### 7. After Game Ends
- Poll `GET /users/{userId}/games/{gameId}/achievements` for 5-10 seconds
- Show achievement notifications for newly unlocked achievements

---

## API Endpoints Reference

### Games
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/all-games` | Get all available games |
| GET | `/games/{id}` | Get specific game details |

### Lobbies
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/games/{gameId}/lobbies?userId={userId}` | Get available lobbies for a game |
| POST | `/users/{userId}/lobbies` | Create a new lobby |
| POST | `/lobbies/{lobbyId}/join?userId={userId}` | Join a lobby |
| POST | `/lobbies/{lobbyId}/leave?userId={userId}` | Leave a lobby |
| POST | `/api/lobbies/{lobbyId}/start?userId={userId}` | Start game in lobby |
| DELETE | `/api/lobbies/{lobbyId}?userId={userId}` | Delete a lobby |

### Achievements
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/games/{gameId}/achievements` | Get all achievements for a game |
| GET | `/users/{userId}/games/{gameId}/achievements` | Get user's achievement progress |

---

## Performance Recommendations

1. **Lobby List Polling**: 2-3 seconds when browsing lobbies
2. **In-Lobby Polling**: 1-2 seconds when waiting in a lobby
3. **Achievement Polling**: Every 2 seconds for 10 seconds after game ends
4. **Stop Polling**: Clear intervals when leaving pages/components
5. **Consider WebSocket**: For real-time updates (future enhancement)

---

## Chess Game Specific Notes

Chess is an **external game** that:
- Runs on its own frontend (e.g., `http://localhost:3001`)
- Communicates with backend via RabbitMQ (not REST)
- Sends achievement messages (`achievement.acquired`) to backend
- Backend maps Chess players to platform users using lobby participant order:
  - First participant → White player
  - Second participant → Black player

When redirecting to Chess, pass these query parameters:
- `sessionId` - The platform session ID (for tracking)
- `lobbyId` - The lobby ID (for reference)
- `playerId` - Current user's platform ID

The Chess frontend should use these to identify the player and potentially communicate results back.
