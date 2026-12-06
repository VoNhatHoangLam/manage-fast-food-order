SET NAMES utf8mb4;
USE fastfood;

INSERT INTO categories (name) VALUES
    ('Gà rán'), ('Burger'), ('Cơm'), ('Đồ ăn nhẹ'), ('Tráng miệng'), ('Nước uống')
ON DUPLICATE KEY UPDATE name = categories.name;

INSERT INTO products (category_id, name, description, price, status)
SELECT c.id, sample.name, sample.description, sample.price, sample.status
FROM (
    SELECT 'Gà rán' AS category, 'Đùi gà giòn' AS name, 'Đùi gà tẩm bột chiên giòn.' AS description,
           39000 AS price, 'AVAILABLE' AS status
    UNION ALL SELECT 'Gà rán', 'Cánh gà sốt cay', 'Hai cánh gà phủ sốt ớt tỏi.', 49000, 'AVAILABLE'
    UNION ALL SELECT 'Burger', 'Burger gà giòn', 'Gà chiên giòn, xà lách và sốt mayonnaise.', 49000, 'AVAILABLE'
    UNION ALL SELECT 'Burger', 'Burger bò phô mai', 'Bò áp chảo, phô mai và dưa chuột muối.', 65000, 'AVAILABLE'
    UNION ALL SELECT 'Cơm', 'Cơm gà sốt tiêu', 'Cơm trắng, gà và sốt tiêu đen.', 59000, 'AVAILABLE'
    UNION ALL SELECT 'Cơm', 'Cơm gà giòn', 'Cơm trắng ăn kèm gà giòn và dưa leo.', 55000, 'AVAILABLE'
    UNION ALL SELECT 'Đồ ăn nhẹ', 'Khoai tây chiên', 'Khoai tây chiên giòn rắc muối.', 29000, 'AVAILABLE'
    UNION ALL SELECT 'Đồ ăn nhẹ', 'Phô mai que', 'Bốn que phô mai chiên xù.', 39000, 'AVAILABLE'
    UNION ALL SELECT 'Tráng miệng', 'Kem vani', 'Kem vị vani dùng lạnh.', 19000, 'AVAILABLE'
    UNION ALL SELECT 'Tráng miệng', 'Bánh flan caramel', 'Bánh flan trứng sữa với lớp caramel.', 25000, 'OUT_OF_STOCK'
    UNION ALL SELECT 'Nước uống', 'Trà chanh', 'Trà đen pha chanh tươi và đá.', 25000, 'AVAILABLE'
    UNION ALL SELECT 'Nước uống', 'Nước cam', 'Nước cam dùng lạnh.', 35000, 'AVAILABLE'
) AS sample
JOIN categories c ON c.name = sample.category
WHERE NOT EXISTS (SELECT 1 FROM products p WHERE p.category_id = c.id AND p.name = sample.name);
