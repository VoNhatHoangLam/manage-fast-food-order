-- Chỉ nạp vào database demo cục bộ đã chạy schema.sql và seed.sql.
SET NAMES utf8mb4;

-- Mật khẩu chung của ba tài khoản demo: FastfoodDemo24!
INSERT INTO users (username, password_hash, full_name, phone, role) VALUES
    ('demo_customer', '$2a$12$pFvBIlkQloHilX8ww/Lso.YLQNLnQNIWU4MAWXXMtAQjc5rwwU0.u', 'Khách demo', '0900000024', 'CUSTOMER'),
    ('demo_staff', '$2a$12$pFvBIlkQloHilX8ww/Lso.YLQNLnQNIWU4MAWXXMtAQjc5rwwU0.u', 'Nhân viên demo', '0900000025', 'STAFF'),
    ('demo_admin', '$2a$12$pFvBIlkQloHilX8ww/Lso.YLQNLnQNIWU4MAWXXMtAQjc5rwwU0.u', 'Quản trị demo', '0900000026', 'ADMIN')
ON DUPLICATE KEY UPDATE username = users.username;

INSERT INTO products (category_id, name, description, price, status)
SELECT c.id, demo.name, demo.description, demo.price, demo.status
FROM (
    SELECT 'Gà rán' AS category, 'Gà giòn demo' AS name, 'Một phần gà rán giòn.' AS description,
           45000 AS price, 'AVAILABLE' AS status
    UNION ALL SELECT 'Burger', 'Burger bò demo', 'Burger bò kèm rau.', 55000, 'AVAILABLE'
    UNION ALL SELECT 'Nước uống', 'Trà đào demo', 'Trà đào dùng lạnh.', 25000, 'OUT_OF_STOCK'
) AS demo
JOIN categories c ON c.name = demo.category
WHERE NOT EXISTS (SELECT 1 FROM products p WHERE p.category_id = c.id AND p.name = demo.name);
