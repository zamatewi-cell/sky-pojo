-- Demo seed data for Sky Delivery ProMax
-- Idempotent inserts for local/dev and demo environments.
USE `sky_delivery_pm`;

-- Merchant
INSERT INTO `merchant` (
    `id`, `name`, `logo`, `description`, `phone`, `email`, `business_hours`,
    `province`, `city`, `district`, `address`, `min_delivery_price`, `delivery_fee`,
    `rating`, `rating_count`, `monthly_sales`, `status`, `is_deleted`
) VALUES (
    1, 'Sky Demo Kitchen', 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=240',
    'Demo merchant for QA and E2E verification', '13800000001', 'merchant-demo@sky.test', '09:00-22:00',
    'Shanghai', 'Shanghai', 'Pudong', 'Century Ave 100', 20.00, 4.00,
    4.8, 1280, 5600, 1, 0
) ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`),
    `status` = VALUES(`status`),
    `is_deleted` = 0;

-- Categories
INSERT INTO `category` (`id`, `merchant_id`, `name`, `sort`, `status`, `is_deleted`) VALUES
    (101, 1, 'Popular Combo', 1, 1, 0),
    (102, 1, 'Rice Bowl', 2, 1, 0),
    (103, 1, 'Snack and Drink', 3, 1, 0)
ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`),
    `status` = 1,
    `is_deleted` = 0;

-- Products (IDs < 9000 so existing E2E filters can pick them)
INSERT INTO `product` (
    `id`, `merchant_id`, `category_id`, `name`, `description`, `image`, `price`,
    `original_price`, `stock`, `sales`, `is_recommend`, `is_new`, `is_hot`, `status`, `is_deleted`
) VALUES
    (1001, 1, 101, 'Demo Beef Bowl', 'Fresh beef with black pepper sauce', 'https://images.unsplash.com/photo-1559847844-5315695dadae?w=400', 28.00, 32.00, 200, 321, 1, 0, 1, 1, 0),
    (1002, 1, 101, 'Demo Chicken Combo', 'Chicken burger combo with fries and drink', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400', 26.00, 30.00, 200, 268, 1, 1, 1, 1, 0),
    (1003, 1, 102, 'Mushroom Chicken Rice', 'Chicken rice with mushroom', 'https://images.unsplash.com/photo-1604908554027-2c80e4d3f735?w=400', 24.00, 27.00, 200, 188, 0, 0, 0, 1, 0),
    (1004, 1, 102, 'Curry Pork Rice', 'Curry sauce with pork cutlet', 'https://images.unsplash.com/photo-1515003197210-e0cd71810b5f?w=400', 25.00, 29.00, 200, 159, 0, 0, 0, 1, 0),
    (1005, 1, 103, 'Cheese Milk Tea', 'Milk tea with cheese foam', 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400', 16.00, 18.00, 300, 402, 1, 0, 1, 1, 0)
ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`),
    `price` = VALUES(`price`),
    `status` = 1,
    `is_deleted` = 0;

-- Demo user (password: 123456, MD5)
INSERT INTO `user` (
    `id`, `username`, `password`, `phone`, `nickname`, `status`, `level`, `points`, `total_amount`, `is_deleted`
) VALUES (
    10001, 'demo_user', 'e10adc3949ba59abbe56e057f20f883e', '13900000001', 'Demo User', 1, 1, 100, 168.00, 0
) ON DUPLICATE KEY UPDATE
    `status` = 1,
    `is_deleted` = 0;

-- Demo address
INSERT INTO `user_address` (
    `id`, `user_id`, `contact_name`, `contact_phone`, `province`, `city`, `district`,
    `detail_address`, `is_default`, `label`, `is_deleted`
) VALUES (
    20001, 10001, 'Demo User', '13900000001', 'Shanghai', 'Shanghai', 'Pudong',
    'Test Road 88', 1, 'Home', 0
) ON DUPLICATE KEY UPDATE
    `is_default` = 1,
    `is_deleted` = 0;

-- Demo order (for admin/merchant order page validation)
INSERT INTO `orders` (
    `id`, `order_no`, `user_id`, `merchant_id`, `address_id`, `contact_name`, `contact_phone`,
    `address`, `total_amount`, `delivery_fee`, `discount_amount`, `pay_amount`,
    `remark`, `status`, `pay_type`, `pay_time`, `create_time`, `update_time`
) VALUES (
    30001, 'DEMO202603030001', 10001, 1, 20001, 'Demo User', '13900000001',
    'Shanghai Pudong Test Road 88', 52.00, 4.00, 2.00, 54.00,
    'Demo order', 1, 1, NOW(), NOW(), NOW()
) ON DUPLICATE KEY UPDATE
    `status` = VALUES(`status`),
    `pay_amount` = VALUES(`pay_amount`),
    `update_time` = NOW();

INSERT INTO `order_detail` (
    `id`, `order_id`, `product_id`, `product_name`, `product_image`, `price`, `quantity`, `amount`
) VALUES
    (40001, 30001, 1001, 'Demo Beef Bowl', 'https://images.unsplash.com/photo-1559847844-5315695dadae?w=400', 28.00, 1, 28.00),
    (40002, 30001, 1005, 'Cheese Milk Tea', 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400', 16.00, 1, 16.00),
    (40003, 30001, 1003, 'Mushroom Chicken Rice', 'https://images.unsplash.com/photo-1604908554027-2c80e4d3f735?w=400', 24.00, 1, 24.00)
ON DUPLICATE KEY UPDATE
    `quantity` = VALUES(`quantity`),
    `amount` = VALUES(`amount`);
