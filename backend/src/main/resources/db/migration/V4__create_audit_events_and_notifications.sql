-- V4: Audit events and in-app notifications

CREATE TABLE audit_events (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT UNSIGNED NULL,
    actor_id BIGINT UNSIGNED NULL,

    event_type VARCHAR(40) NOT NULL,
    target_type VARCHAR(30) NOT NULL,
    target_id BIGINT UNSIGNED NOT NULL,

    metadata JSON NOT NULL,
    event_key VARCHAR(150) NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uq_audit_event_key
        UNIQUE (event_key),

    CONSTRAINT fk_audit_events_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES tickets(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_audit_events_actor
        FOREIGN KEY (actor_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    INDEX idx_audit_ticket_created
        (ticket_id, created_at, id)
);


CREATE TABLE notifications (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    recipient_id BIGINT UNSIGNED NOT NULL,
    ticket_id BIGINT UNSIGNED NULL,
    audit_event_id BIGINT UNSIGNED NOT NULL,

    message VARCHAR(300) NOT NULL,
    read_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT uq_notification_recipient_event
        UNIQUE (recipient_id, audit_event_id),

    CONSTRAINT fk_notifications_recipient
        FOREIGN KEY (recipient_id)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_notifications_ticket
        FOREIGN KEY (ticket_id)
        REFERENCES tickets(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_notifications_audit
        FOREIGN KEY (audit_event_id)
        REFERENCES audit_events(id)
        ON DELETE RESTRICT,

    INDEX idx_notifications_recipient_read
        (recipient_id, read_at, created_at)
);