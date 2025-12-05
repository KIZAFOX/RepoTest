-- ╔══════════════════════════════════════════════════════════╗
-- ║          LeagueUHC - Database Schema v2.0                ║
-- ║    Optimisé pour SQLite, MySQL, MariaDB, PostgreSQL      ║
-- ╚══════════════════════════════════════════════════════════╝

-- Table des joueurs
CREATE TABLE IF NOT EXISTS players (
    uuid VARCHAR(36) PRIMARY KEY NOT NULL,
    username VARCHAR(16) NOT NULL,
    first_join BIGINT NOT NULL,
    last_join BIGINT NOT NULL,
    total_playtime BIGINT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_last_join (last_join)
);

-- Table des statistiques des joueurs
CREATE TABLE IF NOT EXISTS player_stats (
    uuid VARCHAR(36) PRIMARY KEY NOT NULL,
    games_played INT DEFAULT 0,
    wins INT DEFAULT 0,
    kills INT DEFAULT 0,
    deaths INT DEFAULT 0,
    assists INT DEFAULT 0,
    damage_dealt DOUBLE DEFAULT 0,
    damage_taken DOUBLE DEFAULT 0,
    blocks_broken INT DEFAULT 0,
    blocks_placed INT DEFAULT 0,
    distance_walked DOUBLE DEFAULT 0,
    diamonds_mined INT DEFAULT 0,
    gold_mined INT DEFAULT 0,
    iron_mined INT DEFAULT 0,
    apples_eaten INT DEFAULT 0,
    golden_apples_eaten INT DEFAULT 0,
    FOREIGN KEY (uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    INDEX idx_wins (wins),
    INDEX idx_kills (kills),
    INDEX idx_games_played (games_played)
);

-- Table des parties
CREATE TABLE IF NOT EXISTS games (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    start_time BIGINT NOT NULL,
    end_time BIGINT,
    duration INT,
    winner_uuid VARCHAR(36),
    player_count INT NOT NULL,
    state VARCHAR(20) NOT NULL,
    world_seed BIGINT,
    border_size INT,
    created_at BIGINT NOT NULL,
    INDEX idx_start_time (start_time),
    INDEX idx_winner (winner_uuid),
    INDEX idx_state (state)
);

-- Table des participants aux parties
CREATE TABLE IF NOT EXISTS game_participants (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_id INT NOT NULL,
    player_uuid VARCHAR(36) NOT NULL,
    champion_name VARCHAR(50),
    placement INT,
    kills INT DEFAULT 0,
    deaths INT DEFAULT 0,
    assists INT DEFAULT 0,
    damage_dealt DOUBLE DEFAULT 0,
    damage_taken DOUBLE DEFAULT 0,
    survival_time INT,
    joined_at BIGINT NOT NULL,
    left_at BIGINT,
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    INDEX idx_game_player (game_id, player_uuid),
    INDEX idx_champion (champion_name),
    INDEX idx_placement (placement)
);

-- Table des éliminations
CREATE TABLE IF NOT EXISTS eliminations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_id INT NOT NULL,
    killer_uuid VARCHAR(36),
    victim_uuid VARCHAR(36) NOT NULL,
    timestamp BIGINT NOT NULL,
    weapon VARCHAR(50),
    distance DOUBLE,
    final_blow BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    FOREIGN KEY (killer_uuid) REFERENCES players(uuid) ON DELETE SET NULL,
    FOREIGN KEY (victim_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    INDEX idx_game_eliminations (game_id),
    INDEX idx_killer (killer_uuid),
    INDEX idx_victim (victim_uuid),
    INDEX idx_timestamp (timestamp)
);

-- Table des scénarios utilisés par partie
CREATE TABLE IF NOT EXISTS game_scenarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_id INT NOT NULL,
    scenario_name VARCHAR(50) NOT NULL,
    percentage INT DEFAULT 100,
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    UNIQUE (game_id, scenario_name),
    INDEX idx_game_scenarios (game_id)
);

-- Table des effets utilisés par partie
CREATE TABLE IF NOT EXISTS game_effects (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_id INT NOT NULL,
    effect_type VARCHAR(30) NOT NULL,
    percentage INT NOT NULL,
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    UNIQUE (game_id, effect_type),
    INDEX idx_game_effects (game_id)
);

-- Table des événements de partie (pour analytics)
CREATE TABLE IF NOT EXISTS game_events (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    game_id INT NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    player_uuid VARCHAR(36),
    data TEXT,
    timestamp BIGINT NOT NULL,
    FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE SET NULL,
    INDEX idx_game_events (game_id),
    INDEX idx_event_type (event_type),
    INDEX idx_timestamp (timestamp)
);

-- Table des achievements/succès
CREATE TABLE IF NOT EXISTS achievements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    icon VARCHAR(50),
    points INT DEFAULT 0,
    created_at BIGINT NOT NULL
);

-- Table des achievements débloqués par les joueurs
CREATE TABLE IF NOT EXISTS player_achievements (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    player_uuid VARCHAR(36) NOT NULL,
    achievement_id INT NOT NULL,
    unlocked_at BIGINT NOT NULL,
    FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE,
    FOREIGN KEY (achievement_id) REFERENCES achievements(id) ON DELETE CASCADE,
    UNIQUE (player_uuid, achievement_id),
    INDEX idx_player_achievements (player_uuid)
);

-- Table de configuration sauvegardée
CREATE TABLE IF NOT EXISTS saved_configs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    config_name VARCHAR(50) UNIQUE NOT NULL,
    config_data TEXT NOT NULL,
    created_by VARCHAR(36),
    created_at BIGINT NOT NULL,
    updated_at BIGINT NOT NULL,
    FOREIGN KEY (created_by) REFERENCES players(uuid) ON DELETE SET NULL
);

-- Table des kits d'inventaire sauvegardés
CREATE TABLE IF NOT EXISTS saved_kits (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    kit_name VARCHAR(50) UNIQUE NOT NULL,
    inventory_data TEXT NOT NULL,
    armor_data TEXT NOT NULL,
    created_by VARCHAR(36),
    created_at BIGINT NOT NULL,
    is_active BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (created_by) REFERENCES players(uuid) ON DELETE SET NULL
);

-- Vues pour les statistiques (optimisation des requêtes)
CREATE VIEW IF NOT EXISTS leaderboard_wins AS
SELECT
    p.uuid,
    p.username,
    ps.wins,
    ps.games_played,
    CAST(ps.wins AS FLOAT) / NULLIF(ps.games_played, 0) * 100 AS win_rate
FROM players p
INNER JOIN player_stats ps ON p.uuid = ps.uuid
WHERE ps.games_played > 0
ORDER BY ps.wins DESC, win_rate DESC
LIMIT 100;

CREATE VIEW IF NOT EXISTS leaderboard_kills AS
SELECT
    p.uuid,
    p.username,
    ps.kills,
    ps.deaths,
    CAST(ps.kills AS FLOAT) / NULLIF(ps.deaths, 0) AS kd_ratio
FROM players p
INNER JOIN player_stats ps ON p.uuid = ps.uuid
WHERE ps.kills > 0
ORDER BY ps.kills DESC, kd_ratio DESC
LIMIT 100;

CREATE VIEW IF NOT EXISTS recent_games AS
SELECT
    g.id,
    g.start_time,
    g.end_time,
    g.duration,
    g.player_count,
    p.username AS winner_name,
    COUNT(gp.id) AS participants
FROM games g
LEFT JOIN players p ON g.winner_uuid = p.uuid
LEFT JOIN game_participants gp ON g.id = gp.game_id
WHERE g.state = 'FINISHED'
GROUP BY g.id
ORDER BY g.start_time DESC
LIMIT 50;

-- Indexes supplémentaires pour optimisation
CREATE INDEX IF NOT EXISTS idx_player_stats_composite ON player_stats(games_played, wins, kills);
CREATE INDEX IF NOT EXISTS idx_game_participants_stats ON game_participants(game_id, kills, deaths);
CREATE INDEX IF NOT EXISTS idx_events_player_time ON game_events(player_uuid, timestamp);