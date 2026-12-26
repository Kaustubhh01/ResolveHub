-- V3: Ticket management, SLA cycles and comments

CREATE TABLE tickets (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    requester_id BIGINT UNSIGNED NOT NULL,
    category_id BIGINT UNSIGNED NOT NULL,
    team_id BIGINT UNSIGNED NOT NULL,
    assignee_id BIGINT UNSIGNED NULL,

    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    impact VARCHAR(10) NOT NULL,
    urgency VARCHAR(10) NOT NULL,
    priority VARCHAR(2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    solution TEXT NULL,

    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    resolved_at DATETIME(6) NULL,
    closed_at DATETIME(6) NULL,
    version BIGINT NOT NULL DEFAULT 0,

    PRIMARY KEY (id),

    CONSTRAINT fk_tickets_requester
        FOREIGN KEY (requester_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_tickets_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_tickets_team
        FOREIGN KEY (team_id)
        REFERENCES teams(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_tickets_assignee
        FOREIGN KEY (assignee_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_tickets_requester_created
        (requester_id, created_at),

    INDEX idx_tickets_team_status
        (team_id, status, updated_at),

    INDEX idx_tickets_assignee_status
        (assignee_id, status, updated_at)
);


CREATE TABLE ticket_sla_cycles (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT UNSIGNED NOT NULL,
    policy_id BIGINT UNSIGNED NOT NULL,

    cycle_no INT NOT NULL,
    target_minutes INT NOT NULL,

    started_at DATETIME(6) NOT NULL,
    due_at DATETIME(6) NOT NULL,
    breached_at DATETIME(6) NULL,
    finished_at DATETIME(6) NULL,

    PRIMARY KEY (id),

    CONSTRAINT uq_ticket_sla_cycle
        UNIQUE (ticket_id, cycle_no),

    CONSTRAINT chk_cycle_number
        CHECK (cycle_no > 0),

    CONSTRAINT chk_cycle_target
        CHECK (target_minutes > 0),

    CONSTRAINT fk_sla_cycles_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES tickets(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_sla_cycles_policy
        FOREIGN KEY (policy_id)
        REFERENCES sla_policies(id)
        ON DELETE RESTRICT,

    INDEX idx_sla_cycles_scheduler
        (finished_at, breached_at, due_at)
);


CREATE TABLE ticket_comments (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT UNSIGNED NOT NULL,
    author_id BIGINT UNSIGNED NOT NULL,

    body TEXT NOT NULL,
    visibility VARCHAR(10) NOT NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_comments_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES tickets(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_comments_author
        FOREIGN KEY (author_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_comments_ticket_created
        (ticket_id, created_at, id)
);