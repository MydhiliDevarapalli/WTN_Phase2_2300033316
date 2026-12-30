CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(80) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    image_url VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uq_categories_name UNIQUE (name),
    CONSTRAINT uq_categories_slug UNIQUE (slug)
);

CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(180) NOT NULL,
    description TEXT NOT NULL,
    brand VARCHAR(100),
    price DECIMAL(12,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    image_url VARCHAR(700) NOT NULL,
    rating DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    review_count INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    category_id BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT chk_products_price CHECK (price >= 0),
    CONSTRAINT chk_products_stock CHECK (stock >= 0),
    CONSTRAINT chk_products_rating CHECK (rating >= 0 AND rating <= 5),
    INDEX idx_products_active_created (active, created_at),
    INDEX idx_products_category (category_id),
    INDEX idx_products_brand (brand),
    INDEX idx_products_price (price)
);

INSERT INTO categories (name, slug, image_url) VALUES
('Objects & home', 'objects-home', 'https://images.unsplash.com/photo-1490312278390-ab64016e0aa9?auto=format&fit=crop&w=900&q=85'),
('Wear & carry', 'wear-carry', 'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=900&q=85'),
('Everyday tech', 'everyday-tech', 'https://images.unsplash.com/photo-1498049794561-7780e7231661?auto=format&fit=crop&w=900&q=85'),
('Little rituals', 'little-rituals', 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?auto=format&fit=crop&w=900&q=85');

INSERT INTO products (name, description, brand, price, stock, image_url, rating, review_count, category_id) VALUES
('Arc table light', 'A softly sculptural light for slow evenings and considered corners.', 'NEXORA Objects', 148.00, 18, 'https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=900&q=85', 4.80, 42, 1),
('Stillwater ceramic set', 'A pair of hand-finished ceramic vessels with a quiet, tactile glaze.', 'Forma Studio', 64.00, 26, 'https://images.unsplash.com/photo-1578500494198-246f612d3b3d?auto=format&fit=crop&w=900&q=85', 4.90, 31, 1),
('Everyday carry tote', 'A roomy, durable carryall made for market mornings and everything after.', 'Common Ground', 52.00, 35, 'https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=900&q=85', 4.70, 57, 2),
('Fold wireless headphones', 'Comfort-first wireless sound with a clean silhouette and all-day battery.', 'NEXORA Sound', 129.00, 14, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=900&q=85', 4.60, 28, 3),
('Sunday pour-over kit', 'Everything for a slower cup: a ceramic dripper, server, and filter set.', 'Morrow Coffee', 78.00, 21, 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?auto=format&fit=crop&w=900&q=85', 4.90, 63, 1),
('Softform weekender', 'A light, practical travel bag with thoughtful pockets and a soft structure.', 'Common Ground', 112.00, 12, 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=900&q=85', 4.80, 19, 2),
('Quiet hour candle', 'A slow-burning botanical candle with notes of cedar, fig, and warm earth.', 'Sunday Ritual', 34.00, 48, 'https://images.unsplash.com/photo-1603006905003-be475563bc59?auto=format&fit=crop&w=900&q=85', 4.90, 74, 4),
('Pebble bluetooth speaker', 'Room-filling sound in a compact, tactile form made to move with you.', 'NEXORA Sound', 96.00, 17, 'https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?auto=format&fit=crop&w=900&q=85', 4.70, 36, 3);
