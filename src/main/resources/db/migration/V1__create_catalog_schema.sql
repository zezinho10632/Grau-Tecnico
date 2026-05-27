CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_roles_name CHECK (name IN ('ADMIN', 'EDITOR_DE_CATALOGO', 'CLIENTE')),
    CONSTRAINT uq_roles_name UNIQUE (name)
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_users_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT ck_users_email_not_blank CHECK (length(trim(email)) > 0),
    CONSTRAINT ck_users_password_hash_not_blank CHECK (length(trim(password_hash)) > 0)
);

CREATE UNIQUE INDEX uq_users_email_lower ON users (lower(email));

CREATE TABLE user_roles (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id) ON DELETE RESTRICT
);

CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_categories_name_not_blank CHECK (length(trim(name)) > 0)
);

CREATE UNIQUE INDEX uq_categories_name_lower ON categories (lower(name));

CREATE TABLE drinks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(160) NOT NULL,
    description TEXT,
    price NUMERIC(10, 2) NOT NULL,
    category_id UUID NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    volume_ml INTEGER,
    ingredients TEXT,
    alcohol_content NUMERIC(5, 2),
    image_bytes BYTEA,
    image_content_type VARCHAR(100),
    image_original_name VARCHAR(255),
    image_size_bytes BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_drinks_category FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE RESTRICT,
    CONSTRAINT ck_drinks_name_not_blank CHECK (length(trim(name)) > 0),
    CONSTRAINT ck_drinks_price_non_negative CHECK (price >= 0),
    CONSTRAINT ck_drinks_volume_positive CHECK (volume_ml IS NULL OR volume_ml > 0),
    CONSTRAINT ck_drinks_alcohol_content_range CHECK (alcohol_content IS NULL OR (alcohol_content >= 0 AND alcohol_content <= 100)),
    CONSTRAINT ck_drinks_image_size_non_negative CHECK (image_size_bytes IS NULL OR image_size_bytes >= 0)
);

CREATE UNIQUE INDEX uq_drinks_category_name_lower ON drinks (category_id, lower(name));
CREATE INDEX ix_drinks_category_id ON drinks (category_id);
CREATE INDEX ix_drinks_active_category ON drinks (active, category_id);

INSERT INTO roles (name)
VALUES ('ADMIN'), ('EDITOR_DE_CATALOGO'), ('CLIENTE');

INSERT INTO users (name, email, password_hash, active)
VALUES (
    'Admin',
    'admin@example.com',
    '$2a$10$7EqJtq98hPqEX7fNZaFWoOHIhiIfz5NfxeBYtfA6bZP5KI0AhV/YS',
    TRUE
);

INSERT INTO user_roles (user_id, role_id)
SELECT users.id, roles.id
FROM users
JOIN roles ON roles.name = 'ADMIN'
WHERE users.email = 'admin@example.com';
