CREATE TABLE IF NOT EXISTS computers (
    id BIGSERIAL PRIMARY KEY CHECK (id > 0),
    name TEXT NOT NULL CHECK (btrim(name) <> ''),
    zone TEXT NOT NULL CHECK (zone IN ('STANDARD', 'VIP', 'PREMIUM')),
    hourly_rate NUMERIC NOT NULL CHECK (hourly_rate > 0 AND hourly_rate < 'Infinity'::numeric AND scale(hourly_rate) <= 2),
    status TEXT NOT NULL CHECK (status IN ('AVAILABLE', 'MAINTENANCE'))
);
CREATE UNIQUE INDEX IF NOT EXISTS computers_name_unique ON computers (lower(name));

CREATE TABLE IF NOT EXISTS customers (
    id BIGSERIAL PRIMARY KEY CHECK (id > 0),
    name TEXT NOT NULL CHECK (btrim(name) <> ''),
    phone TEXT NOT NULL CHECK (btrim(phone) <> ''),
    email TEXT NOT NULL CHECK (btrim(email) <> '')
);
CREATE UNIQUE INDEX IF NOT EXISTS customers_email_unique ON customers (lower(email));

CREATE TABLE IF NOT EXISTS bookings (
    id BIGSERIAL PRIMARY KEY CHECK (id > 0),
    computer_id BIGINT NOT NULL REFERENCES computers(id) ON DELETE RESTRICT,
    customer_id BIGINT NOT NULL REFERENCES customers(id) ON DELETE RESTRICT,
    start_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    end_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    total_price NUMERIC NOT NULL CHECK (total_price >= 0 AND total_price < 'Infinity'::numeric AND scale(total_price) <= 2),
    status TEXT NOT NULL CHECK (status IN ('RESERVED', 'ACTIVE', 'COMPLETED', 'CANCELLED')),
    CHECK (isfinite(start_time) AND isfinite(end_time) AND end_time > start_time),
    CHECK (date_trunc('minute', start_time) = start_time AND date_trunc('minute', end_time) = end_time)
);
CREATE INDEX IF NOT EXISTS bookings_computer_index ON bookings (computer_id, start_time);
CREATE INDEX IF NOT EXISTS bookings_customer_index ON bookings (customer_id);
CREATE UNIQUE INDEX IF NOT EXISTS bookings_one_active_per_computer ON bookings (computer_id) WHERE status = 'ACTIVE';
