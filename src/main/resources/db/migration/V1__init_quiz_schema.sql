CREATE TABLE games (
    id BIGSERIAL PRIMARY KEY,
    mode VARCHAR(32) NOT NULL,
    title VARCHAR(255) NOT NULL,
    join_code VARCHAR(32) NOT NULL UNIQUE,
    player_limit INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    current_round INTEGER NOT NULL,
    admin_token VARCHAR(64) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE players (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    display_name VARCHAR(255) NOT NULL,
    score BIGINT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    rejoin_token VARCHAR(64) NOT NULL UNIQUE,
    final_rank INTEGER,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_seen_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE questions (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    round_number INTEGER NOT NULL,
    type VARCHAR(32) NOT NULL,
    text TEXT NOT NULL,
    media_url TEXT,
    options_json TEXT,
    correct_answer_json TEXT,
    base_points INTEGER NOT NULL,
    decay_factor DOUBLE PRECISION NOT NULL,
    min_points INTEGER NOT NULL,
    streak_bonus INTEGER NOT NULL,
    penalty INTEGER NOT NULL,
    time_limit_seconds INTEGER NOT NULL,
    blur_time_bands_json TEXT,
    difficulty_tag VARCHAR(100),
    allow_multiple_correct BOOLEAN NOT NULL DEFAULT FALSE,
    rapid_fire_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    audio_playback_mode VARCHAR(16)
);

CREATE TABLE round_rules (
    id BIGSERIAL PRIMARY KEY,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    round_number INTEGER NOT NULL,
    elimination_rule VARCHAR(32) NOT NULL,
    rule_value INTEGER,
    survivors_count INTEGER,
    lifelines_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    allowed_lifelines TEXT,
    CONSTRAINT uq_round_rule_game_round UNIQUE (game_id, round_number)
);

CREATE TABLE answer_submissions (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    question_id BIGINT NOT NULL REFERENCES questions(id) ON DELETE CASCADE,
    answer_text TEXT,
    selected_options_json TEXT,
    time_taken_ms BIGINT NOT NULL,
    is_correct BOOLEAN NOT NULL,
    points_awarded BIGINT NOT NULL,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_player_question_submission UNIQUE (player_id, question_id)
);

CREATE TABLE lifeline_usages (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    game_id BIGINT NOT NULL REFERENCES games(id) ON DELETE CASCADE,
    lifeline_type VARCHAR(32) NOT NULL,
    used_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_games_join_code ON games(join_code);
CREATE INDEX idx_players_game_id ON players(game_id);
CREATE INDEX idx_answer_submissions_player_question ON answer_submissions(player_id, question_id);
CREATE INDEX idx_questions_game_round ON questions(game_id, round_number);
