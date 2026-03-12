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
    (101, 1, '招牌热销', 1, 1, 0),
    (102, 1, '能量盖饭', 2, 1, 0),
    (103, 1, '小食饮品', 3, 1, 0),
    (104, 1, '现煮粉面', 4, 1, 0),
    (105, 1, '轻食沙拉', 5, 1, 0),
    (106, 1, '甜品咖啡', 6, 1, 0),
    (107, 1, '夜宵加餐', 7, 1, 0)
ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`),
    `status` = 1,
    `is_deleted` = 0;

-- Products (IDs < 9000 so existing E2E filters can pick them)
INSERT INTO `product` (
    `id`, `merchant_id`, `category_id`, `name`, `description`, `image`, `price`,
    `original_price`, `stock`, `sales`, `is_recommend`, `is_new`, `is_hot`, `status`, `is_deleted`
) VALUES
    (1001, 1, 101, '黑椒牛肉饭', '嫩牛肉配黑椒酱，米饭粒粒分明', 'https://images.unsplash.com/photo-1559847844-5315695dadae?w=400', 28.00, 32.00, 200, 321, 1, 0, 1, 1, 0),
    (1002, 1, 101, '香脆鸡腿堡套餐', '鸡腿堡配薯条和气泡饮，适合一人畅吃', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400', 26.00, 30.00, 200, 268, 1, 1, 1, 1, 0),
    (1003, 1, 102, '菌菇滑鸡饭', '鲜嫩鸡肉搭配菌菇酱汁，口味温和', 'https://images.unsplash.com/photo-1604908554027-2c80e4d3f735?w=400', 24.00, 27.00, 200, 188, 0, 0, 0, 1, 0),
    (1004, 1, 102, '咖喱猪排饭', '金黄猪排配浓郁日式咖喱', 'https://images.unsplash.com/photo-1515003197210-e0cd71810b5f?w=400', 25.00, 29.00, 200, 159, 0, 0, 0, 1, 0),
    (1005, 1, 103, '芝士奶盖奶茶', '奶香茶底覆以轻盈芝士奶盖', 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400', 16.00, 18.00, 300, 402, 1, 0, 1, 1, 0),
    (1006, 1, 102, '蒜香虾仁饭', '蒜香黄油翻炒虾仁，搭配玉米和青豆', 'https://images.unsplash.com/photo-1516684732162-798a0062be99?w=400', 31.00, 35.00, 180, 207, 1, 0, 1, 1, 0),
    (1007, 1, 102, '照烧三文鱼饭', '照烧酱汁包裹厚切三文鱼，入口鲜甜', 'https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=400', 34.00, 38.00, 160, 154, 0, 1, 0, 1, 0),
    (1008, 1, 104, '麻辣肥牛面', '微辣汤底搭配肥牛和溏心蛋，适合重口味', 'https://images.unsplash.com/photo-1617093727343-374698b1b08d?w=400', 29.00, 33.00, 180, 236, 1, 1, 1, 1, 0),
    (1009, 1, 104, '番茄海鲜乌冬', '番茄高汤煮乌冬，海鲜鲜味饱满', 'https://images.unsplash.com/photo-1612929633738-8fe44f7ec841?w=400', 30.00, 34.00, 180, 175, 0, 1, 0, 1, 0),
    (1010, 1, 104, '牛骨浓汤拉面', '慢熬牛骨汤底，面条劲道有回甘', 'https://images.unsplash.com/photo-1557872943-16a5ac26437e?w=400', 32.00, 36.00, 150, 141, 0, 0, 1, 1, 0),
    (1011, 1, 105, '牛油果鸡胸沙拉', '鸡胸肉、牛油果和生菜组合，清爽低负担', 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400', 27.00, 31.00, 160, 118, 0, 1, 0, 1, 0),
    (1012, 1, 105, '烤南瓜坚果沙拉', '南瓜、坚果与油醋汁平衡香甜和脆感', 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=400', 24.00, 28.00, 160, 103, 0, 0, 0, 1, 0),
    (1013, 1, 105, '希腊酸奶水果碗', '酸奶、莓果和谷物，适合轻午餐', 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=400', 22.00, 25.00, 160, 96, 0, 1, 0, 1, 0),
    (1014, 1, 106, '提拉米苏杯', '马斯卡彭芝士与咖啡酒香层层叠加', 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=400', 18.00, 21.00, 220, 167, 1, 1, 0, 1, 0),
    (1015, 1, 106, '抹茶可颂华夫', '现烤可颂压制华夫，抹茶香气浓郁', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400', 19.00, 23.00, 220, 132, 0, 1, 0, 1, 0),
    (1016, 1, 106, '柚香美式', '清爽柚香和咖啡苦甜平衡，适合解腻', 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=400', 15.00, 17.00, 260, 211, 1, 0, 0, 1, 0),
    (1017, 1, 106, '焦糖海盐拿铁', '海盐奶泡配焦糖风味，口感层次分明', 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?w=400', 18.00, 20.00, 240, 194, 0, 0, 1, 1, 0),
    (1018, 1, 107, '香辣鸡米花', '外脆里嫩，适合追剧和加餐', 'https://images.unsplash.com/photo-1562967916-eb82221dfb92?w=400', 17.00, 19.00, 260, 278, 1, 0, 1, 1, 0),
    (1019, 1, 107, '松露薯条', '细薯条裹上松露风味粉，香气突出', 'https://images.unsplash.com/photo-1576107232684-1279f390859f?w=400', 16.00, 18.00, 260, 189, 0, 0, 1, 1, 0),
    (1020, 1, 107, '秘制卤肉夜宵饭', '慢炖卤肉盖饭，适合深夜补能量', 'https://images.unsplash.com/photo-1512058564366-18510be2db19?w=400', 23.00, 27.00, 220, 164, 0, 1, 1, 1, 0)
ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`),
    `description` = VALUES(`description`),
    `price` = VALUES(`price`),
    `original_price` = VALUES(`original_price`),
    `stock` = VALUES(`stock`),
    `sales` = VALUES(`sales`),
    `is_recommend` = VALUES(`is_recommend`),
    `is_new` = VALUES(`is_new`),
    `is_hot` = VALUES(`is_hot`),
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
    (40001, 30001, 1001, '黑椒牛肉饭', 'https://images.unsplash.com/photo-1559847844-5315695dadae?w=400', 28.00, 1, 28.00),
    (40002, 30001, 1005, '芝士奶盖奶茶', 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400', 16.00, 1, 16.00),
    (40003, 30001, 1003, '菌菇滑鸡饭', 'https://images.unsplash.com/photo-1604908554027-2c80e4d3f735?w=400', 24.00, 1, 24.00)
ON DUPLICATE KEY UPDATE
    `quantity` = VALUES(`quantity`),
    `amount` = VALUES(`amount`);

-- Coupon center demo data
INSERT INTO `coupon` (
    `id`, `merchant_id`, `name`, `type`, `amount`, `min_amount`, `total_count`,
    `remain_count`, `user_limit`, `start_time`, `end_time`, `status`, `is_deleted`
) VALUES
    (5001, 1, '新客尝鲜券', 1, 6.00, 39.00, 300, 300, 1, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 60 DAY), 1, 0),
    (5002, 1, '晚高峰满减券', 1, 12.00, 59.00, 220, 220, 1, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, 0),
    (5003, 1, '夜宵折扣券', 2, 8.50, 49.00, 180, 180, 1, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 0),
    (5004, 1, '甜品加购券', 1, 5.00, 25.00, 260, 260, 2, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 45 DAY), 1, 0),
    (5005, 1, '周末大额券', 1, 15.00, 88.00, 120, 120, 1, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 20 DAY), 1, 0)
ON DUPLICATE KEY UPDATE
    `name` = VALUES(`name`),
    `type` = VALUES(`type`),
    `amount` = VALUES(`amount`),
    `min_amount` = VALUES(`min_amount`),
    `total_count` = VALUES(`total_count`),
    `remain_count` = VALUES(`remain_count`),
    `user_limit` = VALUES(`user_limit`),
    `start_time` = VALUES(`start_time`),
    `end_time` = VALUES(`end_time`),
    `status` = 1,
    `is_deleted` = 0;

-- Demo user coupon history so "我的券" and "已使用" have visible content
INSERT INTO `user_coupon` (
    `id`, `user_id`, `coupon_id`, `status`, `order_no`, `use_time`, `expire_time`, `create_time`
) VALUES
    (6001, 10001, 5002, 0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (6002, 10001, 5003, 1, 'DEMO202603030001', DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (6003, 10001, 5004, 0, NULL, NULL, DATE_ADD(NOW(), INTERVAL 45 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY))
ON DUPLICATE KEY UPDATE
    `status` = VALUES(`status`),
    `order_no` = VALUES(`order_no`),
    `use_time` = VALUES(`use_time`),
    `expire_time` = VALUES(`expire_time`),
    `create_time` = VALUES(`create_time`);
