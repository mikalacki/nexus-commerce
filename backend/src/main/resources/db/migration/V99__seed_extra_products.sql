-- Seed 20 additional products assigned to an existing category
WITH default_cat AS (
  SELECT id FROM categories ORDER BY id LIMIT 1
)
INSERT INTO products (id, category_id, sku, name, description, price, currency, stock_quantity, is_active, version, created_at, updated_at)
SELECT
  gen_random_uuid(),
  default_cat.id,
  p.sku,
  p.name,
  p.description,
  p.price,
  'EUR',
  p.stock_quantity,
  true,
  0,
  NOW(),
  NOW()
FROM default_cat,
(VALUES
  ('NEX-001', 'Keychron Q1 Pro Wireless', 'CNC aluminum mechanical keyboard with hot-swappable Gateron switches and QMK/VIA support.', 199.99, 18),
  ('NEX-002', 'Logitech MX Master 3S', 'Ergonomic wireless mouse with 8K DPI sensor, quiet clicks, and MagSpeed electromagnetic scrolling.', 109.00, 32),
  ('NEX-003', 'Dell UltraSharp 27" 4K USB-C', 'IPS Black 4K monitor with 98% DCI-P3 color accuracy and 90W power delivery hub.', 549.00, 9),
  ('NEX-004', 'Sony WH-1000XM5', 'Industry-leading active noise canceling over-ear headphones with 30-hour battery life.', 329.00, 14),
  ('NEX-005', 'Apple AirPods Pro (2nd Gen)', 'USB-C MagSafe charging case, adaptive audio, and enhanced active noise cancellation.', 249.00, 25),
  ('NEX-006', 'CalDigit TS4 Thunderbolt 4 Dock', '18-port docking station delivering 98W charging, 2.5GbE, and dual 4K display support.', 379.00, 7),
  ('NEX-007', 'Anker 737 Power Bank 24K', '140W bi-directional portable charger with smart digital display for laptops and phones.', 129.00, 22),
  ('NEX-008', 'Samsung T7 Shield 2TB SSD', 'Rugged IP65 external NVMe SSD with up to 1050 MB/s read speeds over USB 3.2.', 169.90, 19),
  ('NEX-009', 'Elgato Wave:3 USB Microphone', 'Studio-grade condenser mic with anti-distortion Clipguard tech and onboard mute.', 149.00, 15),
  ('NEX-010', 'BenQ ScreenBar Halo', 'Wireless controller monitor light bar with asymmetric optical design and backlight.', 179.00, 11),
  ('NEX-011', 'Twelve South Curve SE', 'Minimalist matte aluminum laptop stand designed for improved ergonomics and airflow.', 59.99, 40),
  ('NEX-012', 'Bellroy Tech Kit Compact', 'Recycled woven organizer pouch for cables, chargers, earbuds, and dongles.', 49.00, 28),
  ('NEX-013', 'Fellow Stagg EKG Electric Kettle', 'Precision gooseneck pour-over kettle with variable temperature control and matte finish.', 185.00, 12),
  ('NEX-014', 'Ember Mug 2 (14 oz)', 'App-controlled temperature smart mug that keeps coffee at your exact drinking temp.', 149.95, 16),
  ('NEX-015', 'Kindle Paperwhite Signature', '6.8-inch glare-free display with auto-adjusting front light and wireless charging.', 189.00, 21),
  ('NEX-016', 'Peak Design Everyday Backpack 20L', 'Weatherproof recycled nylon camera and laptop pack with MagLatch access.', 279.00, 8),
  ('NEX-017', 'Nanoleaf Shapes Triangles Kit', 'Modular RGBW smart wall light panels with rhythm music sync and touch reactivity.', 199.00, 10),
  ('NEX-018', 'Garmin Forerunner 265', 'AMOLED GPS running smartwatch with training readiness, HRV status, and 13-day battery.', 449.00, 6),
  ('NEX-019', 'Marshall Emberton II', 'Portable Bluetooth speaker with True Stereophonic 360-degree sound and IP67 rating.', 169.00, 17),
  ('NEX-020', 'Orbitkey Desk Mat Large', 'Vegan leather desk mat with hidden document layer and magnetic cable holder.', 89.00, 26)
) AS p(sku, name, description, price, stock_quantity)
ON CONFLICT (sku) DO NOTHING;
