CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'SALES',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    nip VARCHAR(32),
    street VARCHAR(255),
    postal_code VARCHAR(32),
    country VARCHAR(100) DEFAULT 'Polska',
    city VARCHAR(120),
    phone VARCHAR(64),
    email VARCHAR(255),
    archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE price_list_items (
    id BIGSERIAL PRIMARY KEY,
    category VARCHAR(64) NOT NULL,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    pa39_price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    pa43_price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    price_type VARCHAR(16) NOT NULL,
    torque_nm INTEGER,
    color_group VARCHAR(64),
    box_height_mm INTEGER,
    metadata JSONB NOT NULL DEFAULT '{}'::jsonb,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (category, name)
);

CREATE TABLE offers (
    id BIGSERIAL PRIMARY KEY,
    offer_number VARCHAR(32) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL DEFAULT 'SZKIC',
    client_id BIGINT REFERENCES clients(id),
    currency VARCHAR(3) NOT NULL DEFAULT 'PLN',
    vat_rate INTEGER NOT NULL DEFAULT 23,
    exchange_rate NUMERIC(10, 4) NOT NULL DEFAULT 1.0000,
    custom_order TEXT,
    custom_order_value NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_net NUMERIC(12, 2) NOT NULL DEFAULT 0,
    total_gross NUMERIC(12, 2) NOT NULL DEFAULT 0,
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE offer_items (
    id BIGSERIAL PRIMARY KEY,
    offer_id BIGINT NOT NULL REFERENCES offers(id) ON DELETE CASCADE,
    position_index INTEGER NOT NULL,
    model_name VARCHAR(255) NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL,
    price_type VARCHAR(16) NOT NULL,
    box_height_mm INTEGER NOT NULL,
    width_mm INTEGER NOT NULL,
    height_with_box_mm INTEGER NOT NULL,
    blind_height_mm INTEGER NOT NULL,
    weight_kg NUMERIC(10, 3) NOT NULL,
    count INTEGER NOT NULL DEFAULT 1,
    profile VARCHAR(16) NOT NULL,
    profile_locked BOOLEAN NOT NULL DEFAULT FALSE,
    colour_type_name VARCHAR(128) NOT NULL,
    colours JSONB NOT NULL DEFAULT '{}'::jsonb,
    motor_name VARCHAR(255),
    item_total_net NUMERIC(14, 4) NOT NULL
);

CREATE TABLE item_parts (
    id BIGSERIAL PRIMARY KEY,
    offer_item_id BIGINT NOT NULL REFERENCES offer_items(id) ON DELETE CASCADE,
    part_index INTEGER NOT NULL,
    width_mm INTEGER NOT NULL,
    height_with_box_mm INTEGER NOT NULL,
    blind_height_mm INTEGER NOT NULL,
    weight_kg NUMERIC(10, 3) NOT NULL,
    profile VARCHAR(16) NOT NULL,
    motor_name VARCHAR(255),
    transfer_drive BOOLEAN NOT NULL DEFAULT FALSE,
    part_price_net NUMERIC(14, 4) NOT NULL
);

CREATE TABLE item_addons (
    id BIGSERIAL PRIMARY KEY,
    offer_item_id BIGINT NOT NULL REFERENCES offer_items(id) ON DELETE CASCADE,
    addon_kind VARCHAR(32) NOT NULL,
    name VARCHAR(255) NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL,
    price_type VARCHAR(16) NOT NULL,
    quantity INTEGER NOT NULL DEFAULT 1
);

CREATE INDEX idx_price_list_category ON price_list_items(category);
CREATE INDEX idx_offers_client_id ON offers(client_id);
CREATE INDEX idx_offer_items_offer_id ON offer_items(offer_id);
CREATE INDEX idx_item_parts_item_id ON item_parts(offer_item_id);
CREATE INDEX idx_item_addons_item_id ON item_addons(offer_item_id);
