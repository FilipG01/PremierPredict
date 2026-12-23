CREATE TABLE teams (
                       id BIGINT PRIMARY KEY,
                       name VARCHAR(150) NOT NULL,
                       short_name VARCHAR(100),
                       tla VARCHAR(10),
                       crest_url VARCHAR(500)
);

CREATE TABLE fixtures (
                          id BIGINT PRIMARY KEY,
                          season INTEGER NOT NULL,
                          matchday INTEGER NOT NULL,
                          kickoff_time TIMESTAMP WITH TIME ZONE NOT NULL,
                          status VARCHAR(30) NOT NULL,
                          home_team_id BIGINT NOT NULL,
                          away_team_id BIGINT NOT NULL,
                          home_score INTEGER,
                          away_score INTEGER,
                          last_updated TIMESTAMP WITH TIME ZONE,
                          synced_at TIMESTAMP WITH TIME ZONE NOT NULL
                              DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_fixture_home_team
                              FOREIGN KEY (home_team_id) REFERENCES teams(id),

                          CONSTRAINT fk_fixture_away_team
                              FOREIGN KEY (away_team_id) REFERENCES teams(id),

                          CONSTRAINT different_teams
                              CHECK (home_team_id <> away_team_id),

                          CONSTRAINT valid_matchday
                              CHECK (matchday BETWEEN 1 AND 38),

                          CONSTRAINT valid_home_score
                              CHECK (home_score >= 0),

                          CONSTRAINT valid_away_score
                              CHECK (away_score >= 0)
);

CREATE INDEX idx_fixtures_season_matchday
    ON fixtures(season, matchday);

CREATE INDEX idx_fixtures_kickoff_time
    ON fixtures(kickoff_time);