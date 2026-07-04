USE cookieshop;

CREATE TABLE IF NOT EXISTS review (
    id INT AUTO_INCREMENT PRIMARY KEY,
    userId INT NOT NULL,
    userName VARCHAR(50) NOT NULL,
    goodsId VARCHAR(100) NOT NULL,
    goodsName VARCHAR(100) NOT NULL,
    score INT NOT NULL,
    content TEXT,
    images TEXT,
    createTime VARCHAR(50),
    likeCount INT DEFAULT 0,
    FOREIGN KEY (userId) REFERENCES user(id) ON DELETE CASCADE
);

INSERT IGNORE INTO user (id, username, email, password, name, phone, address, isadmin, isvalidate) VALUES
(1, 'cake_lover', 'cake@example.com', '123456', '蛋糕爱好者', '13800138001', '', 0, 1),
(2, 'dessert_control', 'dessert@example.com', '123456', '甜品控', '13800138002', '', 0, 1),
(3, 'foodie_wang', 'foodie@example.com', '123456', '吃货小王', '13800138003', '', 0, 1),
(4, 'food_critic', 'critic@example.com', '123456', '美食家', '13800138004', '', 0, 1),
(5, 'dessert_master', 'master@example.com', '123456', '甜点达人', '13800138005', '', 0, 1),
(6, 'office_sweet', 'office@example.com', '123456', '办公室甜点', '13800138006', '', 0, 1);

INSERT INTO review (userId, userName, goodsId, goodsName, score, content, images, createTime, likeCount) VALUES
(1, '蛋糕爱好者', '草莓奶油蛋糕', '草莓奶油蛋糕', 5, '太好吃了！奶油非常细腻，草莓也很新鲜，强烈推荐！', '[]', '2024-06-28 14:30', 12),
(1, '甜品控', '巧克力慕斯', '巧克力慕斯', 4, '巧克力味道很浓郁，就是稍微有点甜，整体不错。', '[]', '2024-06-27 10:15', 8),
(2, '吃货小王', '提拉米苏', '提拉米苏', 5, '入口即化，咖啡味和可可味完美融合，太棒了！', '[]', '2024-06-26 16:45', 15),
(2, '美食家', '芝士蛋糕', '芝士蛋糕', 4, '芝士味很足，口感绵密，下次还会再买。', '[]', '2024-06-25 09:20', 5),
(3, '甜点达人', '抹茶千层', '抹茶千层', 5, '抹茶味道浓郁纯正，层次分明，每一口都是享受！', '[]', '2024-06-24 15:20', 22),
(3, '烘焙新手', '芒果慕斯', '芒果慕斯', 4, '芒果很新鲜，慕斯口感顺滑，就是分量有点少。', '[]', '2024-06-23 09:45', 9),
(4, '下午茶爱好者', '蓝莓芝士', '蓝莓芝士', 5, '芝士浓郁搭配蓝莓酸甜，完美的下午茶选择！', '[]', '2024-06-22 14:00', 18),
(4, '蛋糕狂热粉', '榴莲蛋糕', '榴莲蛋糕', 5, '榴莲控必选！真材实料，味道超级浓郁，爱了爱了！', '[]', '2024-06-21 11:30', 35),
(5, '生日派对策划', '彩虹蛋糕', '彩虹蛋糕', 4, '颜值很高，适合拍照，味道也不错，小朋友很喜欢！', '[]', '2024-06-20 16:00', 14),
(5, '婚礼蛋糕定制', '白巧克力蛋糕', '白巧克力蛋糕', 5, '高端大气，口感细腻，婚礼当天宾客都赞不绝口！', '[]', '2024-06-19 10:20', 28),
(6, '办公室甜点', '焦糖布丁', '焦糖布丁', 4, '焦糖层脆脆的很好吃，布丁嫩滑，下午茶首选。', '[]', '2024-06-18 13:15', 11),
(6, '周末下午茶', '柠檬蛋糕', '柠檬蛋糕', 5, '清新爽口，酸甜适中，夏日必备甜点！', '[]', '2024-06-17 15:45', 17);