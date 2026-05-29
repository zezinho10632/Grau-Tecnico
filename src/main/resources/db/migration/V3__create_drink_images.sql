CREATE TABLE drink_images (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    drink_id UUID NOT NULL,
    image_bytes BYTEA NOT NULL,
    image_content_type VARCHAR(100) NOT NULL,
    image_original_name VARCHAR(255),
    image_size_bytes BIGINT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    primary_image BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_drink_images_drink FOREIGN KEY (drink_id) REFERENCES drinks (id) ON DELETE CASCADE,
    CONSTRAINT ck_drink_images_size_positive CHECK (image_size_bytes > 0),
    CONSTRAINT ck_drink_images_sort_order_non_negative CHECK (sort_order >= 0),
    CONSTRAINT ck_drink_images_content_type_not_blank CHECK (length(trim(image_content_type)) > 0)
);

CREATE INDEX ix_drink_images_drink_id ON drink_images (drink_id);
CREATE INDEX ix_drink_images_drink_sort ON drink_images (drink_id, sort_order, created_at);
CREATE UNIQUE INDEX uq_drink_images_one_primary ON drink_images (drink_id) WHERE primary_image = TRUE;

INSERT INTO drink_images (
    id,
    drink_id,
    image_bytes,
    image_content_type,
    image_original_name,
    image_size_bytes,
    sort_order,
    primary_image,
    created_at,
    updated_at
)
SELECT
    gen_random_uuid(),
    id,
    image_bytes,
    COALESCE(NULLIF(trim(image_content_type), ''), 'application/octet-stream'),
    image_original_name,
    COALESCE(image_size_bytes, octet_length(image_bytes)),
    0,
    TRUE,
    COALESCE(created_at, now()),
    COALESCE(updated_at, now())
FROM drinks
WHERE image_bytes IS NOT NULL;
