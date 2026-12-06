SET NAMES utf8mb4;
USE fastfood;

INSERT INTO categories (name) VALUES
    ('Gà rán'), ('Burger'), ('Cơm'), ('Đồ ăn nhẹ'), ('Tráng miệng'), ('Nước uống')
ON DUPLICATE KEY UPDATE name = categories.name;
