INSERT INTO users (id, email, password_hash, full_name, role) VALUES
('11111111-1111-1111-1111-111111111111', 'admin@nexuscommerce.dev', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Admin', 'ADMIN'),
('22222222-2222-2222-2222-222222222222', 'kupac@nexuscommerce.dev', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Marko Petrović', 'CUSTOMER');

INSERT INTO categories (id, name, slug, description) VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'Laptopovi i Računari', 'laptopovi', 'Radne stanice i ultrabook računari'),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'Audio Oprema', 'audio', 'Slušalice sa poništavanjem buke i studijski monitori');

INSERT INTO products (category_id, sku, name, description, price, stock_quantity, image_url) VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'APL-MBP14-M4', 'MacBook Pro 14 M4 Pro', '14-inch Liquid Retina XDR, 24GB RAM, 512GB SSD', 2399.00, 12, 'https://placehold.co/600x400?text=MacBook+Pro+14'),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'SNY-WH1000XM5', 'Sony WH-1000XM5', 'Bežične ANC slušalice sa 30h baterijom', 349.00, 25, 'https://placehold.co/600x400?text=Sony+XM5');
