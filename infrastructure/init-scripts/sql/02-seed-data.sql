-- Seed data for bandit platform

-- =====================
-- GAMES
-- =====================
INSERT INTO bandit_platform.games (id, title, description, number_of_players, game_type, has_ai, ai_levels, frontend_url)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'TicTacToe', 'Classic Tic Tac Toe game. Get three in a row to win!', 2, 'BOARD', true, ARRAY['easy', 'medium', 'hard', 'adaptive'], 'http://localhost:3000/games/tictactoe');

-- =====================
-- USERS
-- =====================
-- Note: keycloakId will be set when users first login via Keycloak
-- These are pre-seeded users that match Keycloak realm users

INSERT INTO bandit_platform.users (id, username, email, given_name, family_name, role, keycloak_id)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'testuser', 'test@bandit.com', 'Test', 'User', 0, 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'admin', 'admin@bandit.com', 'Admin', 'User', 1, 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb'),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', 'mario', 'mario@bandit.com', 'Mario', 'Rossi', 0, 'cccccccc-cccc-cccc-cccc-cccccccccccc'),
    ('dddddddd-dddd-dddd-dddd-dddddddddddd', 'luigi', 'luigi@bandit.com', 'Luigi', 'Verdi', 0, 'dddddddd-dddd-dddd-dddd-dddddddddddd'),
    ('eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', 'peach', 'peach@bandit.com', 'Peach', 'Princess', 0, 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee'),
    ('00ffffff-ffff-ffff-ffff-ffffffffffff', 'toad', 'toad@bandit.com', 'Toad', 'Mushroom', 0, '00ffffff-ffff-ffff-ffff-ffffffffffff'),
    ('11111111-2222-3333-4444-555555555555', 'bowser', 'bowser@bandit.com', 'Bowser', 'Koopa', 0, '11111111-2222-3333-4444-555555555555'),
    ('22222222-3333-4444-5555-666666666666', 'yoshi', 'yoshi@bandit.com', 'Yoshi', 'Dino', 0, '22222222-3333-4444-5555-666666666666');

-- =====================
-- USER FAVOURITE GAMES
-- =====================
INSERT INTO bandit_platform.user_favourite_games (user_id, game_id)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '11111111-1111-1111-1111-111111111111'),
    ('cccccccc-cccc-cccc-cccc-cccccccccccc', '11111111-1111-1111-1111-111111111111'),
    ('dddddddd-dddd-dddd-dddd-dddddddddddd', '11111111-1111-1111-1111-111111111111');

-- =====================
-- FRIENDSHIPS (already friends)
-- =====================
-- testuser is friends with mario and luigi
INSERT INTO bandit_platform.friendship (id, user_id, friend_id, created_at)
VALUES
    ('f1111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'cccccccc-cccc-cccc-cccc-cccccccccccc', NOW()),
    ('f2222222-2222-2222-2222-222222222222', 'cccccccc-cccc-cccc-cccc-cccccccccccc', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', NOW()),
    ('f3333333-3333-3333-3333-333333333333', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'dddddddd-dddd-dddd-dddd-dddddddddddd', NOW()),
    ('f4444444-4444-4444-4444-444444444444', 'dddddddd-dddd-dddd-dddd-dddddddddddd', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', NOW()),
    -- mario and luigi are friends
    ('f5555555-5555-5555-5555-555555555555', 'cccccccc-cccc-cccc-cccc-cccccccccccc', 'dddddddd-dddd-dddd-dddd-dddddddddddd', NOW()),
    ('f6666666-6666-6666-6666-666666666666', 'dddddddd-dddd-dddd-dddd-dddddddddddd', 'cccccccc-cccc-cccc-cccc-cccccccccccc', NOW());

-- =====================
-- FRIEND REQUESTS (pending)
-- =====================
-- peach sent request to testuser (pending)
INSERT INTO bandit_platform.friendship_requests (id, sender_id, receiver_id, status, requested_at, responded_at, request_type)
VALUES
    ('01111111-1111-1111-1111-111111111111', 'eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 0, NOW(), NULL, 0),
    -- toad sent request to testuser (pending)
    ('02222222-2222-2222-2222-222222222222', '00ffffff-ffff-ffff-ffff-ffffffffffff', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 0, NOW(), NULL, 0),
    -- bowser sent request to mario (pending)
    ('03333333-3333-3333-3333-333333333333', '11111111-2222-3333-4444-555555555555', 'cccccccc-cccc-cccc-cccc-cccccccccccc', 0, NOW(), NULL, 0);

-- =====================
-- GAME ACHIEVEMENTS
-- =====================
INSERT INTO bandit_platform.game_achievements (id, game_id, name, description, criteria)
VALUES
    ('a1111111-1111-1111-1111-111111111111', '11111111-1111-1111-1111-111111111111', 'First Victory', 'Win your first TicTacToe game', 'wins >= 1'),
    ('a2222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'Winning Streak', 'Win 5 games in a row', 'streak >= 5'),
    ('a3333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', 'TicTacToe Master', 'Win 50 games', 'wins >= 50'),
    ('a4444444-4444-4444-4444-444444444444', '11111111-1111-1111-1111-111111111111', 'AI Slayer', 'Beat the hard AI', 'beat_hard_ai = true'),
    ('a5555555-5555-5555-5555-555555555555', '11111111-1111-1111-1111-111111111111', 'Quick Win', 'Win a game in minimum moves', 'min_moves_win = true');

-- =====================
-- USER ACHIEVEMENTS (some unlocked)
-- =====================
INSERT INTO bandit_platform.user_achievements (id, user_id, achievement_id, unlocked_at)
VALUES
    ('0a111111-1111-1111-1111-111111111111', 'cccccccc-cccc-cccc-cccc-cccccccccccc', 'a1111111-1111-1111-1111-111111111111', NOW() - INTERVAL '5 days'),
    ('0a222222-2222-2222-2222-222222222222', 'cccccccc-cccc-cccc-cccc-cccccccccccc', 'a2222222-2222-2222-2222-222222222222', NOW() - INTERVAL '2 days'),
    ('0a333333-3333-3333-3333-333333333333', 'dddddddd-dddd-dddd-dddd-dddddddddddd', 'a1111111-1111-1111-1111-111111111111', NOW() - INTERVAL '3 days');
