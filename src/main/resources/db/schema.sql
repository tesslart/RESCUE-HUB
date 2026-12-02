-- RESCUE HUB: схема базы данных SQLite.
-- Выполняется при каждом запуске (CREATE ... IF NOT EXISTS).
-- PRAGMA foreign_keys = ON включается в SQLiteConnection для каждого соединения.

CREATE TABLE IF NOT EXISTS reports (
    id          INTEGER PRIMARY KEY,
    kind        TEXT    NOT NULL CHECK (kind IN ('LOST', 'FOUND')),
    species     TEXT    NOT NULL CHECK (species IN ('DOG', 'CAT', 'OTHER')),
    size        TEXT    NOT NULL CHECK (size IN ('SMALL', 'MEDIUM', 'LARGE')),
    color       TEXT    NOT NULL CHECK (color IN ('BLACK', 'WHITE', 'GRAY', 'BROWN', 'MIXED', 'OTHER')),
    district    TEXT    NOT NULL CHECK (district IN ('CENTRAL', 'NORTH', 'SOUTH', 'WEST', 'EAST')),
    event_date  TEXT    NOT NULL CHECK (event_date GLOB '[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9]'
                                        AND date(event_date) = event_date),
    description TEXT    NOT NULL CHECK (length(trim(description)) BETWEEN 10 AND 500
                                        AND description = trim(description)),
    contact     TEXT    NOT NULL CHECK (length(trim(contact)) BETWEEN 3 AND 80
                                        AND contact = trim(contact)),
    status      TEXT    NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'RESOLVED', 'ARCHIVED')),
    created_at  TEXT    NOT NULL DEFAULT (datetime('now', 'localtime'))
);

CREATE TABLE IF NOT EXISTS matches (
    id         INTEGER PRIMARY KEY,
    lost_id    INTEGER NOT NULL REFERENCES reports (id),
    found_id   INTEGER NOT NULL REFERENCES reports (id),
    score      INTEGER NOT NULL CHECK (score BETWEEN 0 AND 100),
    status     TEXT    NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'REJECTED', 'CONFIRMED')),
    created_at TEXT    NOT NULL DEFAULT (datetime('now', 'localtime')),
    decided_at TEXT,
    CHECK (lost_id <> found_id),
    -- decided_at заполнен тогда и только тогда, когда решение принято
    CHECK ((status = 'PENDING' AND decided_at IS NULL) OR (status <> 'PENDING' AND decided_at IS NOT NULL)),
    UNIQUE (lost_id, found_id)
);

CREATE INDEX IF NOT EXISTS idx_reports_kind_status ON reports (kind, status);
CREATE INDEX IF NOT EXISTS idx_matches_status ON matches (status);
CREATE INDEX IF NOT EXISTS idx_matches_found ON matches (found_id);

-- Объявление в статусе RESOLVED или ARCHIVED — конечное состояние.
CREATE TRIGGER IF NOT EXISTS trg_reports_final_status
BEFORE UPDATE OF status ON reports
WHEN OLD.status <> 'OPEN' AND NEW.status <> OLD.status
BEGIN
    SELECT RAISE(ABORT, 'Report status is final');
END;

-- Завершённое объявление нельзя редактировать.
CREATE TRIGGER IF NOT EXISTS trg_reports_final_readonly
BEFORE UPDATE OF kind, species, size, color, district, event_date, description, contact ON reports
WHEN OLD.status <> 'OPEN'
BEGIN
    SELECT RAISE(ABORT, 'Closed report is read-only');
END;

-- Решение по совпадению (REJECTED / CONFIRMED) нельзя изменить или повторить.
CREATE TRIGGER IF NOT EXISTS trg_matches_final_status
BEFORE UPDATE ON matches
WHEN OLD.status <> 'PENDING'
BEGIN
    SELECT RAISE(ABORT, 'Match decision is final');
END;

-- Удалять можно только ещё не рассмотренные (PENDING) совпадения.
CREATE TRIGGER IF NOT EXISTS trg_matches_no_delete_decided
BEFORE DELETE ON matches
WHEN OLD.status <> 'PENDING'
BEGIN
    SELECT RAISE(ABORT, 'Decided match cannot be deleted');
END;

-- Физическое удаление объявлений не предусмотрено — только архивирование.
CREATE TRIGGER IF NOT EXISTS trg_reports_no_delete
BEFORE DELETE ON reports
BEGIN
    SELECT RAISE(ABORT, 'Reports are archived, not deleted');
END;
