CREATE TABLE shops.shop (
    id uuid PRIMARY KEY,
    slug text NOT NULL,
    name text NOT NULL,
    time_zone text NOT NULL,
    primary_color text NOT NULL,
    secondary_color text NOT NULL,
    opening_hours jsonb NOT NULL,
    created_at timestamptz NOT NULL,
    CONSTRAINT shop_slug_unique UNIQUE (slug),
    CONSTRAINT shop_slug_valid CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT shop_name_not_blank CHECK (btrim(name) <> ''),
    CONSTRAINT shop_colors_valid CHECK (
        primary_color ~ '^#[0-9a-f]{6}$' AND secondary_color ~ '^#[0-9a-f]{6}$'
    ),
    CONSTRAINT shop_opening_hours_object CHECK (jsonb_typeof(opening_hours) = 'object')
);

CREATE TABLE shops.merchant_account (
    id uuid PRIMARY KEY,
    shop_id uuid NOT NULL,
    email text NOT NULL,
    password_hash text NOT NULL,
    created_at timestamptz NOT NULL,
    CONSTRAINT merchant_account_shop FOREIGN KEY (shop_id) REFERENCES shops.shop (id),
    -- Together, these two constraints make the email unique regardless of case.
    CONSTRAINT merchant_account_email_unique UNIQUE (email),
    CONSTRAINT merchant_account_email_lowercase CHECK (email = lower(email)),
    -- Rejects a password stored in clear text by mistake.
    CONSTRAINT merchant_account_password_hashed CHECK (password_hash LIKE '{bcrypt}$2%')
);
