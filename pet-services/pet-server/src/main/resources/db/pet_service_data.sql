-- 萌宠之家宠物服务：主数据与演示订单（保留表结构，只替换业务数据）
-- 可重复执行：不会修改 employee、user、address_book 等基础账户数据
USE sky_take_out;
SET NAMES utf8mb4;
START TRANSACTION;

-- 1. 分类：宠物理发 / 上门洗澡 / 宠物美容 / 宠物护理 / 宠物寄养 / 狗粮主粮 / 宠物零食 / 宠物用品
UPDATE category SET name='宠物理发', type=1, sort=4, status=1, update_time=NOW(), update_user=1 WHERE id=16;
UPDATE category SET name='上门洗澡', type=1, sort=5, status=1, update_time=NOW(), update_user=1 WHERE id=17;
UPDATE category SET name='宠物美容', type=1, sort=6, status=1, update_time=NOW(), update_user=1 WHERE id=18;
UPDATE category SET name='宠物护理', type=1, sort=7, status=1, update_time=NOW(), update_user=1 WHERE id=19;
UPDATE category SET name='宠物寄养', type=1, sort=8, status=1, update_time=NOW(), update_user=1 WHERE id=20;
UPDATE category SET name='狗粮主粮', type=1, sort=9, status=1, update_time=NOW(), update_user=1 WHERE id=12;
UPDATE category SET name='宠物零食', type=1, sort=10, status=1, update_time=NOW(), update_user=1 WHERE id=11;
UPDATE category SET name='宠物用品', type=1, sort=11, status=1, update_time=NOW(), update_user=1 WHERE id=21;
UPDATE category SET name='人气洗护套餐', type=2, sort=12, status=1, update_time=NOW(), update_user=1 WHERE id=13;
UPDATE category SET name='上门服务套餐', type=2, sort=13, status=1, update_time=NOW(), update_user=1 WHERE id=15;

-- 2. 服务项目 / 宠物商品
UPDATE dish SET name='鸡肉冻干零食', category_id=11, price=19.90, status=1, description='精选鸡胸肉低温冻干，营养美味，犬猫皆宜', image='http://localhost:8080/uploads/avatar/pet/pet-46.png', update_time=NOW(), update_user=1 WHERE id=46;
UPDATE dish SET name='狗狗磨牙棒', category_id=11, price=14.90, status=1, description='耐咬洁齿，帮助清洁牙垢，适合中小型犬', image='http://localhost:8080/uploads/avatar/pet/pet-47.png', update_time=NOW(), update_user=1 WHERE id=47;
UPDATE dish SET name='猫咪小鱼干', category_id=11, price=9.90, status=1, description='深海小鱼低温烘干，鲜香酥脆，猫咪解馋零食', image='http://localhost:8080/uploads/avatar/pet/pet-48.png', update_time=NOW(), update_user=1 WHERE id=48;
UPDATE dish SET name='鸡肉全价成犬粮', category_id=12, price=89.00, status=1, description='鸡肉配方全价成犬粮，添加益生元，2.5kg装', image='http://localhost:8080/uploads/avatar/pet/pet-49.png', update_time=NOW(), update_user=1 WHERE id=49;
UPDATE dish SET name='牛肉全价幼犬粮', category_id=12, price=109.00, status=1, description='牛肉配方全价幼犬粮，助力幼犬成长，2.5kg装', image='http://localhost:8080/uploads/avatar/pet/pet-50.png', update_time=NOW(), update_user=1 WHERE id=50;
UPDATE dish SET name='小型犬日间寄养', category_id=20, price=56.00, status=1, description='独立笼舍，定时喂食遛弯，全天照看，适合10kg以下小型犬', image='http://localhost:8080/uploads/avatar/pet/pet-51.png', update_time=NOW(), update_user=1 WHERE id=51;
UPDATE dish SET name='中型犬日间寄养', category_id=20, price=66.00, status=1, description='独立笼舍，定时喂食遛弯，全天照看，适合10-25kg中型犬', image='http://localhost:8080/uploads/avatar/pet/pet-52.png', update_time=NOW(), update_user=1 WHERE id=52;
UPDATE dish SET name='猫咪日间寄养', category_id=20, price=38.00, status=1, description='安静猫舍，定时铲屎添粮，全天照看', image='http://localhost:8080/uploads/avatar/pet/pet-53.png', update_time=NOW(), update_user=1 WHERE id=53;
UPDATE dish SET name='体外驱虫滴剂', category_id=19, price=68.00, status=1, description='犬猫通用体外驱虫滴剂，保护爱宠远离跳蚤蜱虫', image='http://localhost:8080/uploads/avatar/pet/pet-54.png', update_time=NOW(), update_user=1 WHERE id=54;
UPDATE dish SET name='宠物益生菌', category_id=19, price=48.00, status=1, description='调理肠胃，改善软便，犬猫通用', image='http://localhost:8080/uploads/avatar/pet/pet-55.png', update_time=NOW(), update_user=1 WHERE id=55;
UPDATE dish SET name='宠物护眼液', category_id=19, price=38.00, status=1, description='温和清洁眼部，舒缓流泪与眼屎', image='http://localhost:8080/uploads/avatar/pet/pet-56.png', update_time=NOW(), update_user=1 WHERE id=56;
UPDATE dish SET name='宠物洁耳液', category_id=19, price=42.00, status=1, description='温和溶解耳垢，抑菌除臭，日常耳道护理', image='http://localhost:8080/uploads/avatar/pet/pet-57.png', update_time=NOW(), update_user=1 WHERE id=57;
UPDATE dish SET name='药浴SPA护理', category_id=18, price=98.00, status=1, description='专业药浴配方，舒缓皮肤瘙痒，深层清洁毛发', image='http://localhost:8080/uploads/avatar/pet/pet-58.png', update_time=NOW(), update_user=1 WHERE id=58;
UPDATE dish SET name='宠物牙齿清洁', category_id=18, price=88.00, status=1, description='专业洁牙护理，去除牙垢，清新口气', image='http://localhost:8080/uploads/avatar/pet/pet-59.png', update_time=NOW(), update_user=1 WHERE id=59;
UPDATE dish SET name='耳道清洁护理', category_id=18, price=58.00, status=1, description='专业清理耳道，去除耳垢，检查耳部健康', image='http://localhost:8080/uploads/avatar/pet/pet-60.png', update_time=NOW(), update_user=1 WHERE id=60;
UPDATE dish SET name='宠物指甲修剪', category_id=18, price=28.00, status=1, description='专业工具修剪指甲，打磨边角，防止抓伤', image='http://localhost:8080/uploads/avatar/pet/pet-61.png', update_time=NOW(), update_user=1 WHERE id=61;
UPDATE dish SET name='小型犬上门洗澡', category_id=17, price=88.00, status=1, description='美容师携设备上门，基础清洁、吹干、梳毛，适合10kg以下小型犬', image='http://localhost:8080/uploads/avatar/pet/pet-62.png', update_time=NOW(), update_user=1 WHERE id=62;
UPDATE dish SET name='中型犬上门洗澡', category_id=17, price=108.00, status=1, description='美容师携设备上门，基础清洁、吹干、梳毛，适合10-25kg中型犬', image='http://localhost:8080/uploads/avatar/pet/pet-63.png', update_time=NOW(), update_user=1 WHERE id=63;
UPDATE dish SET name='大型犬上门洗澡', category_id=17, price=128.00, status=1, description='美容师携设备上门，基础清洁、吹干、梳毛，适合25kg以上大型犬', image='http://localhost:8080/uploads/avatar/pet/pet-64.png', update_time=NOW(), update_user=1 WHERE id=64;
UPDATE dish SET name='小型犬精剪造型', category_id=16, price=68.00, status=1, description='专业洗剪吹，脚底毛、腹底毛修剪，适合10kg以下小型犬', image='http://localhost:8080/uploads/avatar/pet/pet-65.png', update_time=NOW(), update_user=1 WHERE id=65;
UPDATE dish SET name='中大型犬精剪造型', category_id=16, price=119.00, status=1, description='专业洗剪吹与造型设计，适合10kg以上中大型犬', image='http://localhost:8080/uploads/avatar/pet/pet-66.png', update_time=NOW(), update_user=1 WHERE id=66;
UPDATE dish SET name='猫咪柔顺造型', category_id=16, price=72.00, status=1, description='猫咪专属低应激修剪，腹部与脚底毛护理', image='http://localhost:8080/uploads/avatar/pet/pet-67.png', update_time=NOW(), update_user=1 WHERE id=67;
UPDATE dish SET name='宠物美容剪', category_id=21, price=25.00, status=1, description='圆头安全设计，适合家庭日常修剪', image='http://localhost:8080/uploads/avatar/pet/pet-68.png', update_time=NOW(), update_user=1 WHERE id=68;
UPDATE dish SET name='宠物按摩梳', category_id=21, price=35.00, status=1, description='柔软梳齿，去浮毛不伤肤，犬猫通用', image='http://localhost:8080/uploads/avatar/pet/pet-69.png', update_time=NOW(), update_user=1 WHERE id=69;

-- 3. 洗护套餐 / 上门套餐
UPDATE setmeal SET name='精致洗护套餐', category_id=13, price=188.00, status=1, description='小型犬精剪造型 + 药浴SPA护理 + 宠物指甲修剪 + 耳道清洁护理', image='http://localhost:8080/uploads/avatar/pet/service-package-37.png', update_time=NOW(), update_user=1 WHERE id=37;
UPDATE setmeal SET name='猫咪无忧洗护套餐', category_id=13, price=168.00, status=1, description='猫咪柔顺造型 + 药浴SPA护理 + 宠物指甲修剪 + 耳道清洁护理', image='http://localhost:8080/uploads/avatar/pet/service-package-38.png', update_time=NOW(), update_user=1 WHERE id=38;
UPDATE setmeal SET name='大型犬尊享洗护套餐', category_id=13, price=288.00, status=1, description='中大型犬精剪造型 + 药浴SPA护理 + 宠物牙齿清洁 + 宠物指甲修剪 + 耳道清洁护理', image='http://localhost:8080/uploads/avatar/pet/service-package-39.png', update_time=NOW(), update_user=1 WHERE id=39;
UPDATE setmeal SET name='上门洗澡尝鲜套餐', category_id=15, price=148.00, status=1, description='小型犬上门洗澡 + 宠物指甲修剪 + 耳道清洁护理', image='http://localhost:8080/uploads/avatar/pet/service-package-40.png', update_time=NOW(), update_user=1 WHERE id=40;
UPDATE setmeal SET name='上门洗护全能套餐', category_id=15, price=288.00, status=1, description='大型犬上门洗澡 + 药浴SPA护理 + 宠物牙齿清洁 + 宠物指甲修剪 + 耳道清洁护理', image='http://localhost:8080/uploads/avatar/pet/service-package-41.png', update_time=NOW(), update_user=1 WHERE id=41;

-- 4. 重建套餐明细（名称/价格/数量与原套餐关联保持一致）
DELETE FROM setmeal_dish WHERE setmeal_id IN (37, 38, 39, 40, 41);
INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) SELECT 37, id, name, price, 1 FROM dish WHERE id IN (65,58,61,60);
INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) SELECT 38, id, name, price, 1 FROM dish WHERE id IN (67,58,61,60);
INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) SELECT 39, id, name, price, 1 FROM dish WHERE id IN (66,58,59,61,60);
INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) SELECT 40, id, name, price, 1 FROM dish WHERE id IN (62,61,60);
INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) SELECT 41, id, name, price, 1 FROM dish WHERE id IN (64,58,59,61,60);

-- 5. 清除旧食品口味/规格，换成宠物商品的口味和规格
DELETE FROM dish_flavor;
INSERT INTO dish_flavor (dish_id, name, value) VALUES (49, '口味', '["鸡肉味","牛肉味","三文鱼味"]');
INSERT INTO dish_flavor (dish_id, name, value) VALUES (50, '口味', '["牛肉味","羊肉味"]');
INSERT INTO dish_flavor (dish_id, name, value) VALUES (46, '口味', '["原味","海苔味"]');
INSERT INTO dish_flavor (dish_id, name, value) VALUES (47, '规格', '["2支装","5支装"]');
INSERT INTO dish_flavor (dish_id, name, value) VALUES (48, '规格', '["50g","100g"]');
INSERT INTO dish_flavor (dish_id, name, value) VALUES (68, '颜色', '["樱花粉","天空蓝"]');
INSERT INTO dish_flavor (dish_id, name, value) VALUES (69, '款式', '["基础款","升级款"]');

-- 6. 清理原先的餐饮测试订单、明细和购物车，避免历史订单仍显示菜品
DELETE FROM order_detail;
DELETE FROM orders;
DELETE FROM shopping_cart;

-- 7. 演示账户的昵称、收货人改成宠物主题，地址 ID 不变
UPDATE user SET name='毛孩子家长' WHERE id=4;
UPDATE address_book SET consignee='毛孩子家长', detail='萌宠路88号3栋2单元' WHERE id=4;

-- 8. 最近 14 天宠物服务演示订单（已完成/待接单/待派送/派送中/已取消）
SET @uid=4, @address_id=4, @phone='13333333333', @address='北京市市辖区西城区萌宠路88号3栋2单元', @consignee='毛孩子家长', @uname='毛孩子家长';
INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 13 DAY), '%Y%m%d'), '110000001'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 13 DAY), '11:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 13 DAY), '11:00:00'), 1, 1, 172.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 13 DAY), '11:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 65, '小型犬精剪造型', 'http://localhost:8080/uploads/avatar/pet/pet-65.png', NULL, 1, 68.00), (@oid, NULL, 58, '药浴SPA护理', 'http://localhost:8080/uploads/avatar/pet/pet-58.png', NULL, 1, 98.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '%Y%m%d'), '150000002'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '15:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '15:00:00'), 1, 1, 114.90, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 12 DAY), '15:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 49, '鸡肉全价成犬粮', 'http://localhost:8080/uploads/avatar/pet/pet-49.png', NULL, 1, 89.00), (@oid, NULL, 46, '鸡肉冻干零食', 'http://localhost:8080/uploads/avatar/pet/pet-46.png', NULL, 1, 19.90);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 11 DAY), '%Y%m%d'), '103000003'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 11 DAY), '10:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 11 DAY), '10:30:00'), 1, 1, 122.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 11 DAY), '10:30:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 62, '小型犬上门洗澡', 'http://localhost:8080/uploads/avatar/pet/pet-62.png', NULL, 1, 88.00), (@oid, NULL, 61, '宠物指甲修剪', 'http://localhost:8080/uploads/avatar/pet/pet-61.png', NULL, 1, 28.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '%Y%m%d'), '142000004'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '14:20:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '14:20:00'), 1, 1, 97.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 10 DAY), '14:20:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 51, '小型犬日间寄养', 'http://localhost:8080/uploads/avatar/pet/pet-51.png', NULL, 1, 56.00), (@oid, NULL, 69, '宠物按摩梳', 'http://localhost:8080/uploads/avatar/pet/pet-69.png', NULL, 1, 35.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '%Y%m%d'), '160000005'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '16:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '16:00:00'), 1, 1, 223.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 9 DAY), '16:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 66, '中大型犬精剪造型', 'http://localhost:8080/uploads/avatar/pet/pet-66.png', NULL, 1, 119.00), (@oid, NULL, 58, '药浴SPA护理', 'http://localhost:8080/uploads/avatar/pet/pet-58.png', NULL, 1, 98.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '%Y%m%d'), '093000006'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '09:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '09:30:00'), 1, 1, 124.90, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 8 DAY), '09:30:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 50, '牛肉全价幼犬粮', 'http://localhost:8080/uploads/avatar/pet/pet-50.png', NULL, 1, 109.00), (@oid, NULL, 48, '猫咪小鱼干', 'http://localhost:8080/uploads/avatar/pet/pet-48.png', NULL, 1, 9.90);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '%Y%m%d'), '130000007'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '13:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '13:00:00'), 1, 1, 234.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 7 DAY), '13:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 67, '猫咪柔顺造型', 'http://localhost:8080/uploads/avatar/pet/pet-67.png', NULL, 1, 72.00), (@oid, NULL, 58, '药浴SPA护理', 'http://localhost:8080/uploads/avatar/pet/pet-58.png', NULL, 1, 98.00), (@oid, NULL, 60, '耳道清洁护理', 'http://localhost:8080/uploads/avatar/pet/pet-60.png', NULL, 1, 58.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '%Y%m%d'), '111500008'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '11:15:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '11:15:00'), 1, 1, 114.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 6 DAY), '11:15:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 63, '中型犬上门洗澡', 'http://localhost:8080/uploads/avatar/pet/pet-63.png', NULL, 1, 108.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '%Y%m%d'), '170000009'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '17:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '17:00:00'), 1, 1, 229.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 5 DAY), '17:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, 37, NULL, '精致洗护套餐', 'http://localhost:8080/uploads/avatar/pet/service-package-37.png', NULL, 1, 188.00), (@oid, NULL, 69, '宠物按摩梳', 'http://localhost:8080/uploads/avatar/pet/pet-69.png', NULL, 1, 35.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '%Y%m%d'), '100000010'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '10:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '10:00:00'), 1, 1, 91.90, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 4 DAY), '10:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 52, '中型犬日间寄养', 'http://localhost:8080/uploads/avatar/pet/pet-52.png', NULL, 1, 66.00), (@oid, NULL, 46, '鸡肉冻干零食', 'http://localhost:8080/uploads/avatar/pet/pet-46.png', NULL, 1, 19.90);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '%Y%m%d'), '140000011'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:00:00'), 1, 1, 198.90, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '14:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 49, '鸡肉全价成犬粮', 'http://localhost:8080/uploads/avatar/pet/pet-49.png', NULL, 2, 178.00), (@oid, NULL, 47, '狗狗磨牙棒', 'http://localhost:8080/uploads/avatar/pet/pet-47.png', NULL, 1, 14.90);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '%Y%m%d'), '120000012'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '12:00:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '12:00:00'), 1, 1, 122.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '12:00:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 54, '体外驱虫滴剂', 'http://localhost:8080/uploads/avatar/pet/pet-54.png', NULL, 1, 68.00), (@oid, NULL, 55, '宠物益生菌', 'http://localhost:8080/uploads/avatar/pet/pet-55.png', NULL, 1, 48.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '%Y%m%d'), '153000013'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '15:30:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '15:30:00'), 1, 1, 232.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '15:30:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 64, '大型犬上门洗澡', 'http://localhost:8080/uploads/avatar/pet/pet-64.png', NULL, 1, 128.00), (@oid, NULL, 58, '药浴SPA护理', 'http://localhost:8080/uploads/avatar/pet/pet-58.png', NULL, 1, 98.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '%Y%m%d'), '091000014'), 5, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '09:10:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '09:10:00'), 1, 1, 154.00, '', @phone, @address, @uname, @consignee, 1, 0, 0, 0, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '09:10:00') + INTERVAL 1 HOUR, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, 40, NULL, '上门洗澡尝鲜套餐', 'http://localhost:8080/uploads/avatar/pet/service-package-40.png', NULL, 1, 148.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '%Y%m%d'), '093000015'), 6, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '09:30:00'), NULL, 1, 0, 20.90, '', @phone, @address, @uname, @consignee, 0, 0, 0, 0, NULL, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:00:00'), '用户取消');
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 47, '狗狗磨牙棒', 'http://localhost:8080/uploads/avatar/pet/pet-47.png', NULL, 1, 14.90);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '%Y%m%d'), '102000016'), 2, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:20:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:20:00'), 1, 1, 114.90, '', @phone, @address, @uname, @consignee, 0, 0, 0, 0, NULL, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 49, '鸡肉全价成犬粮', 'http://localhost:8080/uploads/avatar/pet/pet-49.png', NULL, 1, 89.00), (@oid, NULL, 46, '鸡肉冻干零食', 'http://localhost:8080/uploads/avatar/pet/pet-46.png', NULL, 1, 19.90);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '%Y%m%d'), '103500017'), 3, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:35:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:35:00'), 1, 1, 94.00, '', @phone, @address, @uname, @consignee, 0, 0, 0, 0, NULL, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 62, '小型犬上门洗澡', 'http://localhost:8080/uploads/avatar/pet/pet-62.png', NULL, 1, 88.00);

INSERT INTO orders (number,status,user_id,address_book_id,order_time,checkout_time,pay_method,pay_status,amount,remark,phone,address,user_name,consignee,delivery_status,pack_amount,tableware_number,tableware_status,delivery_time,cancel_time,cancel_reason) VALUES (CONCAT(DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '%Y%m%d'), '104000018'), 4, @uid, @address_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:40:00'), TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 0 DAY), '10:40:00'), 1, 1, 134.00, '', @phone, @address, @uname, @consignee, 0, 0, 0, 0, NULL, NULL, NULL);
SET @oid=LAST_INSERT_ID();
INSERT INTO order_detail (order_id,setmeal_id,dish_id,name,image,dish_flavor,number,amount) VALUES (@oid, NULL, 64, '大型犬上门洗澡', 'http://localhost:8080/uploads/avatar/pet/pet-64.png', NULL, 1, 128.00);

COMMIT;

-- 校验：分类、项目、套餐数量
SELECT id,name,type,sort,status FROM category ORDER BY type,sort,id;
SELECT id,name,category_id,price,status FROM dish ORDER BY category_id,id;
SELECT id,name,category_id,price,status FROM setmeal ORDER BY category_id,id;
SELECT status,COUNT(*),SUM(amount) FROM orders GROUP BY status ORDER BY status;
