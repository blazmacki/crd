CREATE TABLE IF NOT EXISTS inventory (
                                         car_type VARCHAR(10) PRIMARY KEY,
    capacity INT NOT NULL CHECK (capacity >= 0)
    );
CREATE TABLE IF NOT EXISTS reservation (
                                           id       UUID PRIMARY KEY,
                                           car_type VARCHAR(10) NOT NULL REFERENCES inventory,
    start_at TIMESTAMPTZ NOT NULL,
    end_at   TIMESTAMPTZ NOT NULL CHECK (end_at > start_at)
    );
CREATE INDEX IF NOT EXISTS reservation_type_period ON reservation (car_type, start_at, end_at);
INSERT INTO inventory VALUES ('SEDAN', 3), ('SUV', 2), ('VAN', 1) ON CONFLICT DO NOTHING;