CREATE TABLE roles (
                       id SMALLINT PRIMARY KEY,
                       name VARCHAR(20) NOT NULL UNIQUE
);
CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email VARCHAR(254) NOT NULL,
                       password_hash VARCHAR(100) NOT NULL,
                       full_name VARCHAR(100) NOT NULL,
                       phone VARCHAR(20),
                       status VARCHAR(20) NOT NULL,
                       version BIGINT NOT NULL,
                       created_at TIMESTAMPTZ NOT NULL,
                       updated_at TIMESTAMPTZ NOT NULL,
                       created_by VARCHAR(64),
                       updated_by VARCHAR(64)
);
-- Case-insensitive uniqueness: the real guard against two concurrent registrations with the
-- same email
CREATE UNIQUE INDEX ux_users_email_lower ON users (lower(email));
-- Supports the admin list: filter by status, newest first
CREATE INDEX ix_users_status_created ON users (status, created_at DESC);
CREATE TABLE user_roles (
                            user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                            role_id SMALLINT NOT NULL REFERENCES roles (id),
                            PRIMARY KEY (user_id, role_id)
);
CREATE INDEX ix_user_roles_role ON user_roles (role_id); -- "all users with role X"
CREATE TABLE refresh_tokens (
                                id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                                token_hash CHAR(64) NOT NULL UNIQUE, -- SHA-256 hex, never the raw token
                                family_id UUID NOT NULL,
                                expires_at TIMESTAMPTZ NOT NULL,
                                revoked BOOLEAN NOT NULL DEFAULT FALSE,
                                created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX ix_refresh_tokens_user ON refresh_tokens (user_id);
CREATE INDEX ix_refresh_tokens_family ON refresh_tokens (family_id);
CREATE INDEX ix_refresh_tokens_expiry ON refresh_tokens (expires_at); -- cleanup job in UC8
INSERT INTO roles (id, name) VALUES (1, 'USER'), (2, 'MERCHANT'), (3, 'SUPPORT'), (4, 'ADMIN');