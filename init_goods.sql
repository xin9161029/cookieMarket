SET FOREIGN_KEY_CHECKS = 0;

ALTER TABLE goods ADD COLUMN IF NOT EXISTS description VARCHAR(500) DEFAULT '';
ALTER TABLE goods ADD COLUMN IF NOT EXISTS image VARCHAR(200) DEFAULT '';
ALTER TABLE goods ADD COLUMN IF NOT EXISTS typeId INT DEFAULT 1;

DELETE FROM recommend WHERE goods_id IN (SELECT id FROM goods);
DELETE FROM goods;

SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO goods (name, price, description, image, typeId) VALUES
('缤纷芭乐提拉米苏', 128, '芭乐与提拉米苏的创意融合，果香浓郁层次丰富', '20-1.jpg', 1),
('巧克力星星千层碗', 98, '酥脆千层搭配浓郁巧克力，星星造型精致可爱', '20-2.jpg', 1),
('伯牙绝弦抹茶慕斯', 108, '清新抹茶慕斯，茶香悠长，口感丝滑细腻', '20-3.jpg', 1),
('开心果巴斯克草莓慕斯', 138, '开心果巴斯克搭配草莓慕斯，坚果与果香的完美碰撞', '20-4.jpg', 1),
('双莓奶酪慕斯', 118, '双重莓果搭配奶酪慕斯，酸甜交织回味无穷', '20-5.jpg', 1),
('蓝莓奶冻可可', 88, '蓝莓奶冻与可可的甜蜜组合，清新不腻', '20-6.jpg', 1),
('五福盒子', 158, '五种口味一次满足，精美礼盒装，送礼佳品', '20-7.jpg', 1),
('肉松小贝', 68, '松软蛋糕包裹肉松沙拉酱，咸甜交织经典口味', '20-8.jpg', 1),
('杨梅荔枝便当盒子', 98, '杨梅与荔枝的夏日风味，清爽果香满满', '20-9.jpg', 1),
('青青草原', 108, '清新绿色系甜品，仿佛置身草原般自然清爽', '20-10.jpg', 1),
('芋泥芒果盒子', 88, '绵密芋泥搭配香甜芒果，双重口感层次分明', '20-11.jpg', 1),
('奥利奥便当盒子', 78, '经典奥利奥风味，便当造型趣味十足', '20-12.jpg', 1),
('星星巴斯克', 118, '巴斯克芝士蛋糕，星星造型外焦里嫩', '20-13.jpg', 1),
('莓果小熊派对', 148, '多种莓果搭配可爱小熊造型，派对必备甜品', '20-14.jpg', 1),
('樱雾赴甜', 128, '樱花风味甜品，粉嫩浪漫如赴一场甜蜜之约', '20-15.jpg', 1),
('格纹甜心小方', 98, '格纹造型精致小方蛋糕，甜而不腻小巧可爱', '20-16.jpg', 1);