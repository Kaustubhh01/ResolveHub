-- V2: Ticket categories and SLA policies

CREATE TABLE categories (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    default_team_id BIGINT UNSIGNED NOT NULL,
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uq_categories_name UNIQUE (name),

    CONSTRAINT fk_categories_team
        FOREIGN KEY (default_team_id)
        REFERENCES teams(id)
        ON DELETE RESTRICT,

    INDEX idx_categories_team_id (default_team_id)
);

CREATE TABLE sla_policies (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    priority VARCHAR(2) NOT NULL,
    target_minutes INT NOT NULL,
    updated_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),
    CONSTRAINT uq_sla_priority UNIQUE (priority),
    CONSTRAINT chk_sla_target CHECK (target_minutes > 0)
);

INSERT INTO sla_policies
    (priority, target_minutes, updated_at)
VALUES
    ('P1', 240, UTC_TIMESTAMP(6)),
    ('P2', 480, UTC_TIMESTAMP(6)),
    ('P3', 1440, UTC_TIMESTAMP(6)),
    ('P4', 4320, UTC_TIMESTAMP(6));