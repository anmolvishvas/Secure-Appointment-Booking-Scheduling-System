CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    active BOOLEAN NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE providers (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users (id),
    bio VARCHAR(512),
    specialty VARCHAR(120),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE availability_slots (
    id BIGSERIAL PRIMARY KEY,
    provider_id BIGINT NOT NULL REFERENCES providers (id),
    slot_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE provider_holidays (
    id BIGSERIAL PRIMARY KEY,
    provider_id BIGINT NOT NULL REFERENCES providers (id),
    holiday_date DATE NOT NULL,
    CONSTRAINT uk_provider_holiday UNIQUE (provider_id, holiday_date)
);

CREATE TABLE appointments (
    id BIGSERIAL PRIMARY KEY,
    provider_id BIGINT NOT NULL REFERENCES providers (id),
    customer_id BIGINT NOT NULL REFERENCES users (id),
    appointment_date DATE NOT NULL,
    time_slot VARCHAR(16) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_appointment_provider_date_slot UNIQUE (provider_id, appointment_date, time_slot)
);

CREATE INDEX idx_appointments_provider ON appointments (provider_id);
CREATE INDEX idx_appointments_appointment_date ON appointments (appointment_date);

CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(512) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES users (id),
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL
);
