-- ============================================================
-- Toystore Seed Data
-- Run: mysql -u root -p toystore_db < seed_data.sql
-- ============================================================

USE toystore_db;

-- ── 1. USER ─────────────────────────────────────────────────
-- Password: hethshah12 (BCrypt encoded with strength 12)
INSERT INTO users (full_name, email, password, role, email_verified, verification_token, created_at, enabled)
VALUES ('hethshah', 'hethshah12@gmail.com',
        '$2b$12$e8Ayq7.PBmZ7yyCz7JV26u1dGrpX9CDaP2caxmmddpQ9XJRgJ.BUa',
        'CUSTOMER', true, NULL, NOW(), true);

-- ── 2. TOYS (15 toys) ──────────────────────────────────────
INSERT INTO toys (name, price, rating, image_url, description, stock, created_at, updated_at) VALUES
('LEGO City Police Station',        59.99, 4.7, '/images/lego_police.jpg',       'Build your own police station with 3 minifigures and a police car.',   25, NOW(), NOW()),
('Hot Wheels 20-Car Pack',          21.99, 4.5, '/images/hotwheels_pack.jpg',    'Collection of 20 die-cast vehicles in 1:64 scale.',                   40, NOW(), NOW()),
('Barbie Dreamhouse',               199.99, 4.8, '/images/barbie_house.jpg',     '3-story dollhouse with 10 rooms, pool, slide, and 75+ accessories.',   10, NOW(), NOW()),
('Nerf Elite 2.0 Blaster',          29.99, 4.3, '/images/nerf_blaster.jpg',     'Motorized blaster with 24-dart drum for rapid fire action.',            30, NOW(), NOW()),
('Play-Doh Mega Pack (36 cans)',    19.99, 4.6, '/images/playdoh_mega.jpg',     'Non-toxic modeling compound in 36 vibrant colors.',                    50, NOW(), NOW()),
('Rubiks Cube 3x3',                 9.99,  4.4, '/images/rubiks_cube.jpg',      'Classic 3x3 speed cube with smooth rotation mechanism.',               60, NOW(), NOW()),
('Marvel Spider-Man Action Figure',  14.99, 4.5, '/images/spiderman_fig.jpg',   '6-inch poseable figure with web accessories.',                         35, NOW(), NOW()),
('Monopoly Classic Board Game',      24.99, 4.2, '/images/monopoly.jpg',        'The classic property trading board game for 2-8 players.',              20, NOW(), NOW()),
('RC Monster Truck',                 44.99, 4.1, '/images/rc_truck.jpg',        '2.4GHz remote control truck with all-terrain tires.',                  15, NOW(), NOW()),
('UNO Card Game',                    7.99,  4.7, '/images/uno_cards.jpg',       'Classic card game with 112 cards. Fun for family game night.',          70, NOW(), NOW()),
('Teddy Bear Plush (18 inch)',       16.99, 4.9, '/images/teddy_bear.jpg',      'Super soft stuffed teddy bear, perfect for cuddling.',                 45, NOW(), NOW()),
('Wooden Train Set (60 pieces)',     39.99, 4.6, '/images/train_set.jpg',       'Compatible with all major brands. Includes tracks, trains, and trees.', 20, NOW(), NOW()),
('Minecraft LEGO The Creeper Mine',  84.99, 4.8, '/images/minecraft_lego.jpg',  'Build the Creeper Mine with Steve, a creeper, and TNT launcher.',       18, NOW(), NOW()),
('Baby Shark Singing Plush',         12.99, 4.0, '/images/baby_shark.jpg',      'Press the belly to hear the Baby Shark song. Soft and cuddly.',         55, NOW(), NOW()),
('Chemistry Lab Science Kit',        34.99, 4.3, '/images/science_kit.jpg',     'Perform 150+ experiments. Includes goggles and instruction book.',      22, NOW(), NOW());

-- ── 3. CART for hethshah (user_email based, 3 items in cart) ─
INSERT INTO cart (user_email, total_amount)
VALUES ('hethshah12@gmail.com', 114.97);

-- Cart items: LEGO Police (id=1, qty=1, $59.99), UNO (id=10, qty=2, $15.98), Rubiks (id=6, qty=1, $9.99)
-- Subtotal check: 59.99 + 15.98 + 9.99 = 85.96
-- NOTE: Updating total_amount to match actual subtotal
UPDATE cart SET total_amount = 85.96 WHERE user_email = 'hethshah12@gmail.com';

INSERT INTO cart_item (quantity, toy_id, cart_id)
VALUES
(1, 1, (SELECT id FROM cart WHERE user_email = 'hethshah12@gmail.com')),
(2, 10, (SELECT id FROM cart WHERE user_email = 'hethshah12@gmail.com')),
(1, 6, (SELECT id FROM cart WHERE user_email = 'hethshah12@gmail.com'));

-- ── 4. ORDERS (15 past orders across different statuses) ────
-- All orders belong to hethshah12@gmail.com

INSERT INTO orders (user_email, subtotal, discount_amount, total_amount, payment_method, coupon_code, placed_at, status) VALUES
('hethshah12@gmail.com',  59.99,  0.00,  59.99, 'CREDIT_CARD',  NULL,            '2026-03-01 10:15:00', 'DELIVERED'),
('hethshah12@gmail.com',  21.99,  0.00,  21.99, 'UPI',          NULL,            '2026-03-05 14:30:00', 'DELIVERED'),
('hethshah12@gmail.com', 199.99, 60.00, 139.99, 'CREDIT_CARD',  'Marchmadness',  '2026-03-10 09:00:00', 'DELIVERED'),
('hethshah12@gmail.com',  44.98,  0.00,  44.98, 'DEBIT_CARD',   NULL,            '2026-03-12 16:45:00', 'DELIVERED'),
('hethshah12@gmail.com',  29.99,  9.00,  20.99, 'PAYPAL',       'Marchmadness',  '2026-03-15 11:20:00', 'SHIPPED'),
('hethshah12@gmail.com',  39.99,  0.00,  39.99, 'NET_BANKING',  NULL,            '2026-03-18 08:30:00', 'SHIPPED'),
('hethshah12@gmail.com',  16.99,  0.00,  16.99, 'UPI',          NULL,            '2026-03-20 19:00:00', 'PROCESSING'),
('hethshah12@gmail.com',  84.99, 25.50,  59.49, 'CREDIT_CARD',  'Marchmadness',  '2026-03-22 13:10:00', 'PROCESSING'),
('hethshah12@gmail.com',  24.99,  0.00,  24.99, 'DEBIT_CARD',   NULL,            '2026-03-25 10:00:00', 'PLACED'),
('hethshah12@gmail.com',  34.99,  0.00,  34.99, 'UPI',          NULL,            '2026-03-28 15:30:00', 'PLACED'),
('hethshah12@gmail.com',  12.99,  0.00,  12.99, 'PAYPAL',       NULL,            '2026-04-01 09:45:00', 'PLACED'),
('hethshah12@gmail.com',  49.98,  0.00,  49.98, 'CREDIT_CARD',  NULL,            '2026-04-03 12:00:00', 'CANCELLED'),
('hethshah12@gmail.com',  74.98, 22.49,  52.49, 'NET_BANKING',  'Marchmadness',  '2026-04-05 17:20:00', 'DELIVERED'),
('hethshah12@gmail.com',  27.98,  0.00,  27.98, 'UPI',          NULL,            '2026-04-08 11:15:00', 'SHIPPED'),
('hethshah12@gmail.com',  54.98,  0.00,  54.98, 'DEBIT_CARD',   NULL,            '2026-04-10 14:00:00', 'PLACED');

-- ── 5. ORDER ITEMS (each order gets realistic items) ────────
-- Order 1: LEGO City Police Station x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(1, 1, 'LEGO City Police Station', 59.99, 1);

-- Order 2: Hot Wheels 20-Car Pack x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(2, 2, 'Hot Wheels 20-Car Pack', 21.99, 1);

-- Order 3: Barbie Dreamhouse x1 (with 30% discount)
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(3, 3, 'Barbie Dreamhouse', 199.99, 1);

-- Order 4: Nerf Blaster x1 + Spider-Man Figure x1 = 44.98
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(4, 4, 'Nerf Elite 2.0 Blaster', 29.99, 1),
(4, 7, 'Marvel Spider-Man Action Figure', 14.99, 1);

-- Order 5: Nerf Blaster x1 (with 30% discount)
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(5, 4, 'Nerf Elite 2.0 Blaster', 29.99, 1);

-- Order 6: Wooden Train Set x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(6, 12, 'Wooden Train Set (60 pieces)', 39.99, 1);

-- Order 7: Teddy Bear Plush x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(7, 11, 'Teddy Bear Plush (18 inch)', 16.99, 1);

-- Order 8: Minecraft LEGO x1 (with 30% discount)
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(8, 13, 'Minecraft LEGO The Creeper Mine', 84.99, 1);

-- Order 9: Monopoly x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(9, 8, 'Monopoly Classic Board Game', 24.99, 1);

-- Order 10: Chemistry Lab Science Kit x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(10, 15, 'Chemistry Lab Science Kit', 34.99, 1);

-- Order 11: Baby Shark Plush x1
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(11, 14, 'Baby Shark Singing Plush', 12.99, 1);

-- Order 12: RC Monster Truck x1 + Rubiks Cube x1 = 49.98 (CANCELLED)
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(12, 9, 'RC Monster Truck', 44.99, 1),
(12, 6, 'Rubiks Cube 3x3', 9.99, 1);

-- NOTE: 44.99 + 9.99 = 54.98, but order subtotal says 49.98. Fixing order.
UPDATE orders SET subtotal = 54.98, total_amount = 54.98 WHERE id = 12;

-- Order 13: Play-Doh x1 + UNO x2 + Teddy Bear x1 = 19.99 + 15.98 + 16.99 = 52.96
--           But order says subtotal 74.98. Lets make it: Wooden Train x1 + Chemistry Kit x1 = 39.99 + 34.99 = 74.98
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(13, 12, 'Wooden Train Set (60 pieces)', 39.99, 1),
(13, 15, 'Chemistry Lab Science Kit', 34.99, 1);

-- Order 14: UNO x2 + Baby Shark x1 = 15.98 + 12.99 = 28.97
--           Order says 27.98. Lets do: UNO x2 + Rubiks x1 = 15.98 + 9.99 = 25.97
--           Or just: Spider-Man x1 + Baby Shark x1 = 14.99 + 12.99 = 27.98
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(14, 7, 'Marvel Spider-Man Action Figure', 14.99, 1),
(14, 14, 'Baby Shark Singing Plush', 12.99, 1);

-- Order 15: RC Monster Truck x1 + Rubiks Cube x1 = 44.99 + 9.99 = 54.98
INSERT INTO order_items (order_id, toy_id, toy_name, unit_price, quantity) VALUES
(15, 9, 'RC Monster Truck', 44.99, 1),
(15, 6, 'Rubiks Cube 3x3', 9.99, 1);

-- ── Verification: quick counts ──────────────────────────────
SELECT 'users' AS tbl, COUNT(*) AS cnt FROM users
UNION ALL SELECT 'toys', COUNT(*) FROM toys
UNION ALL SELECT 'cart', COUNT(*) FROM cart
UNION ALL SELECT 'cart_item', COUNT(*) FROM cart_item
UNION ALL SELECT 'orders', COUNT(*) FROM orders
UNION ALL SELECT 'order_items', COUNT(*) FROM order_items;
