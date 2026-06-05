-- 社区生鲜订购及配送系统 数据库初始化脚本
CREATE DATABASE IF NOT EXISTS fresh_delivery DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fresh_delivery;

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `phone`       VARCHAR(20)  NOT NULL COMMENT '手机号',
    `password`    VARCHAR(255) NULL     COMMENT '密码(加密)',
    `nickname`    VARCHAR(50)  NOT NULL DEFAULT '' COMMENT '昵称',
    `avatar`      VARCHAR(500) NULL     COMMENT '头像URL',
    `gender`      TINYINT      NOT NULL DEFAULT 0 COMMENT '性别 0未知 1男 2女',
    `openid`      VARCHAR(100) NULL     COMMENT '微信openid',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1正常',
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB COMMENT='用户表';

-- 商户表
CREATE TABLE IF NOT EXISTS `merchants` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `name`         VARCHAR(100) NOT NULL COMMENT '店铺名称',
    `logo`         VARCHAR(500) NULL     COMMENT 'Logo URL',
    `phone`        VARCHAR(20)  NOT NULL COMMENT '联系电话',
    `password`     VARCHAR(255) NOT NULL COMMENT '密码',
    `description`  VARCHAR(500) NULL     COMMENT '店铺描述',
    `notice`       VARCHAR(500) NULL     COMMENT '店铺公告',
    `is_open`      TINYINT      NOT NULL DEFAULT 1 COMMENT '营业状态 0打烊 1营业',
    `status`       TINYINT      NOT NULL DEFAULT 1 COMMENT '审核状态 0待审核 1通过 2拒绝',
    `total_sales`  DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '总销售额',
    `total_orders` INT          NOT NULL DEFAULT 0 COMMENT '总订单数',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB COMMENT='商户表';

-- 骑手表
CREATE TABLE IF NOT EXISTS `riders` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT,
    `name`          VARCHAR(50)  NOT NULL COMMENT '姓名',
    `phone`         VARCHAR(20)  NOT NULL COMMENT '手机号',
    `password`      VARCHAR(255) NOT NULL COMMENT '密码',
    `avatar`        VARCHAR(500) NULL     COMMENT '头像',
    `status`        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1正常',
    `is_online`     TINYINT      NOT NULL DEFAULT 0 COMMENT '在线状态 0离线 1在线',
    `total_delivery` INT         NOT NULL DEFAULT 0 COMMENT '总配送单数',
    `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB COMMENT='骑手表';

-- 管理员表
CREATE TABLE IF NOT EXISTS `admins` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `username`   VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`   VARCHAR(255) NOT NULL COMMENT '密码',
    `name`       VARCHAR(50)  NOT NULL COMMENT '姓名',
    `role`       VARCHAR(20)  NOT NULL DEFAULT 'admin' COMMENT 'super_admin/admin',
    `status`     TINYINT      NOT NULL DEFAULT 1,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB COMMENT='管理员表';

-- 商品分类表
CREATE TABLE IF NOT EXISTS `categories` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(50)  NOT NULL COMMENT '分类名称',
    `icon`        VARCHAR(200) NULL     COMMENT '图标',
    `color`       VARCHAR(20)  NULL     COMMENT '颜色',
    `sort_order`  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `status`      TINYINT      NOT NULL DEFAULT 1,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='商品分类表';

-- 商品表
CREATE TABLE IF NOT EXISTS `products` (
    `id`             BIGINT         NOT NULL AUTO_INCREMENT,
    `merchant_id`    BIGINT         NOT NULL DEFAULT 1,
    `category_id`    BIGINT         NOT NULL,
    `name`           VARCHAR(200)   NOT NULL COMMENT '商品名称',
    `image`          VARCHAR(500)   NULL     COMMENT '主图',
    `images`         TEXT           NULL     COMMENT '多图逗号分隔',
    `detail`         TEXT           NULL     COMMENT '详情',
    `spec`           VARCHAR(100)   NULL     COMMENT '规格',
    `price`          DECIMAL(10,2)  NOT NULL,
    `original_price` DECIMAL(10,2)  NULL,
    `stock`          INT            NOT NULL DEFAULT 0,
    `sales`          INT            NOT NULL DEFAULT 0,
    `unit`           VARCHAR(20)    NOT NULL DEFAULT '份',
    `is_hot`         TINYINT        NOT NULL DEFAULT 0,
    `is_new`         TINYINT        NOT NULL DEFAULT 0,
    `status`         TINYINT        NOT NULL DEFAULT 1 COMMENT '0下架 1上架',
    `low_stock`      INT            NOT NULL DEFAULT 10 COMMENT '低库存预警值',
    `created_at`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`     DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`        TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_category` (`category_id`)
) ENGINE=InnoDB COMMENT='商品表';

-- 库存变动记录表
CREATE TABLE IF NOT EXISTS `inventory_logs` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT,
    `product_id`  BIGINT       NOT NULL,
    `change`      INT          NOT NULL COMMENT '变动数量(正增负减)',
    `before_qty`  INT          NOT NULL,
    `after_qty`   INT          NOT NULL,
    `type`        VARCHAR(20)  NOT NULL COMMENT 'order/cancel/adjust/check',
    `remark`      VARCHAR(200) NULL,
    `operator`    VARCHAR(50)  NULL,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_product` (`product_id`)
) ENGINE=InnoDB COMMENT='库存变动记录表';

-- 收货地址表
CREATE TABLE IF NOT EXISTS `addresses` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT       NOT NULL,
    `name`       VARCHAR(50)  NOT NULL COMMENT '收货人',
    `phone`      VARCHAR(20)  NOT NULL,
    `province`   VARCHAR(50)  NOT NULL,
    `city`       VARCHAR(50)  NOT NULL,
    `district`   VARCHAR(50)  NOT NULL,
    `detail`     VARCHAR(200) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT      NOT NULL DEFAULT 0,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='收货地址表';

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL,
    `product_id` BIGINT   NOT NULL,
    `quantity`   INT      NOT NULL DEFAULT 1,
    `selected`   TINYINT  NOT NULL DEFAULT 1,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB COMMENT='购物车表';

-- 优惠券模板表
CREATE TABLE IF NOT EXISTS `coupons` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT,
    `merchant_id` BIGINT        NOT NULL DEFAULT 1,
    `name`        VARCHAR(100)  NOT NULL,
    `type`        TINYINT       NOT NULL COMMENT '1满减 2折扣',
    `amount`      DECIMAL(10,2) NULL     COMMENT '满减金额',
    `discount`    DECIMAL(3,1)  NULL     COMMENT '折扣值',
    `min_amount`  DECIMAL(10,2) NOT NULL DEFAULT 0,
    `total`       INT           NOT NULL DEFAULT 100,
    `remain`      INT           NOT NULL DEFAULT 100,
    `start_time`  DATETIME      NOT NULL,
    `end_time`    DATETIME      NOT NULL,
    `status`      TINYINT       NOT NULL DEFAULT 1,
    `created_at`  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`     TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS `user_coupons` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL,
    `coupon_id`  BIGINT   NOT NULL,
    `status`     TINYINT  NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
    `used_at`    DATETIME NULL,
    `order_id`   BIGINT   NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='用户优惠券表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
    `id`              BIGINT        NOT NULL AUTO_INCREMENT,
    `order_no`        VARCHAR(30)   NOT NULL COMMENT '订单编号',
    `user_id`         BIGINT        NOT NULL,
    `merchant_id`     BIGINT        NOT NULL DEFAULT 1,
    `rider_id`        BIGINT        NULL,
    `address_id`      BIGINT        NOT NULL,
    `address_info`    TEXT          NOT NULL COMMENT '地址快照JSON',
    `total_amount`    DECIMAL(10,2) NOT NULL,
    `discount_amount` DECIMAL(10,2) NOT NULL DEFAULT 0,
    `delivery_fee`    DECIMAL(10,2) NOT NULL DEFAULT 0,
    `pay_amount`      DECIMAL(10,2) NOT NULL,
    `coupon_id`       BIGINT        NULL,
    `pay_type`        TINYINT       NULL COMMENT '1微信 2支付宝',
    `pay_time`        DATETIME      NULL,
    `delivery_time`   VARCHAR(50)   NULL COMMENT '期望配送时间',
    `remark`          VARCHAR(300)  NULL,
    `status`          TINYINT       NOT NULL DEFAULT 0 COMMENT '0待付款 1待接单 2已接单 3配送中 4已完成 5已取消',
    `cancel_reason`   VARCHAR(200)  NULL,
    `finish_time`     DATETIME      NULL,
    `created_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`         TINYINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user` (`user_id`),
    KEY `idx_rider` (`rider_id`)
) ENGINE=InnoDB COMMENT='订单表';

-- 订单商品明细表
CREATE TABLE IF NOT EXISTS `order_items` (
    `id`            BIGINT        NOT NULL AUTO_INCREMENT,
    `order_id`      BIGINT        NOT NULL,
    `product_id`    BIGINT        NOT NULL,
    `product_name`  VARCHAR(200)  NOT NULL COMMENT '商品名称快照',
    `product_image` VARCHAR(500)  NULL,
    `spec`          VARCHAR(100)  NULL,
    `price`         DECIMAL(10,2) NOT NULL,
    `quantity`      INT           NOT NULL,
    `subtotal`      DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`)
) ENGINE=InnoDB COMMENT='订单商品明细表';

-- 配送记录表
CREATE TABLE IF NOT EXISTS `deliveries` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `order_id`     BIGINT       NOT NULL,
    `rider_id`     BIGINT       NOT NULL,
    `pickup_time`  DATETIME     NULL,
    `deliver_time` DATETIME     NULL,
    `status`       TINYINT      NOT NULL DEFAULT 0 COMMENT '0待取货 1配送中 2已送达',
    `remark`       VARCHAR(200) NULL COMMENT '异常说明',
    `photo`        VARCHAR(500) NULL COMMENT '送达照片',
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_order` (`order_id`),
    KEY `idx_rider` (`rider_id`)
) ENGINE=InnoDB COMMENT='配送记录表';

-- 商品评价表
CREATE TABLE IF NOT EXISTS `reviews` (
    `id`           BIGINT   NOT NULL AUTO_INCREMENT,
    `order_id`     BIGINT   NOT NULL,
    `order_item_id` BIGINT  NOT NULL,
    `user_id`      BIGINT   NOT NULL,
    `product_id`   BIGINT   NOT NULL,
    `rating`       TINYINT  NOT NULL COMMENT '评分1-5',
    `content`      TEXT     NULL,
    `images`       TEXT     NULL,
    `reply`          VARCHAR(500) NULL     COMMENT '商家回复',
    `is_anonymous`   TINYINT      NOT NULL DEFAULT 0,
    `append_content` TEXT         NULL     COMMENT '追评内容',
    `append_images`  TEXT         NULL     COMMENT '追评图片',
    `append_at`      DATETIME     NULL     COMMENT '追评时间',
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_product` (`product_id`)
) ENGINE=InnoDB COMMENT='商品评价表';

-- 轮播图表
CREATE TABLE IF NOT EXISTS `banners` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `title`      VARCHAR(100) NOT NULL,
    `image`      VARCHAR(500) NOT NULL,
    `link`       VARCHAR(500) NULL,
    `sort_order` INT          NOT NULL DEFAULT 0,
    `status`     TINYINT      NOT NULL DEFAULT 1,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `deleted`    TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='轮播图表';

-- 用户收藏表
CREATE TABLE IF NOT EXISTS `favorites` (
    `id`         BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`    BIGINT   NOT NULL,
    `product_id` BIGINT   NOT NULL,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB COMMENT='用户收藏表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_logs` (
    `id`         BIGINT       NOT NULL AUTO_INCREMENT,
    `operator`   VARCHAR(50)  NOT NULL,
    `role`       VARCHAR(20)  NOT NULL,
    `module`     VARCHAR(50)  NOT NULL,
    `action`     VARCHAR(100) NOT NULL,
    `ip`         VARCHAR(50)  NULL,
    `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='操作日志表';

-- ============== 初始化数据 ==============

-- 管理员 账号:admin 密码:admin123
INSERT INTO `admins` (`username`, `password`, `name`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna', '超级管理员', 'super_admin');

-- 商户 账号:13800138001 密码:merchant123
INSERT INTO `merchants` (`name`, `phone`, `password`, `description`, `is_open`, `status`) VALUES
('社区生鲜超市', '13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna', '新鲜直达，品质保证', 1, 1),
('绿色有机农场', '13900139001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna', '纯天然有机蔬果，无农药', 1, 1),
('海鲜水产批发', '13700137001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna', '每日新鲜到货，源头直供', 1, 1);

-- 骑手 密码:rider123
INSERT INTO `riders` (`name`, `phone`, `password`) VALUES
('张小明', '13800138002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna'),
('李小红', '13800138003', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna');

-- 商品分类
INSERT INTO `categories` (`name`, `icon`, `color`, `sort_order`) VALUES
('蔬菜', '🥬', '#4CAF50', 1), ('水果', '🍎', '#FF5722', 2),
('肉类', '🥩', '#F44336', 3), ('海鲜', '🦐', '#2196F3', 4),
('蛋品', '🥚', '#FFC107', 5), ('豆制品', '🫘', '#9C27B0', 6),
('粮油', '🌾', '#FF9800', 7), ('乳品', '🥛', '#00BCD4', 8);

-- 商品
INSERT INTO `products` (`merchant_id`, `category_id`, `name`, `image`, `spec`, `price`, `original_price`, `stock`, `sales`, `unit`, `is_hot`, `is_new`, `status`) VALUES
(1, 1, '新鲜菠菜', '🥬', '500g/份', 3.80, 5.00, 100, 286, '份', 1, 0, 1),
(1, 1, '有机西兰花', '🥦', '1个/份', 8.90, 12.00, 80, 156, '个', 1, 0, 1),
(1, 1, '本地白菜', '🥬', '1000g/份', 4.50, 6.00, 150, 312, '份', 0, 0, 1),
(1, 1, '胡萝卜', '🥕', '500g/份', 3.20, 4.50, 200, 428, '份', 1, 0, 1),
(1, 1, '新鲜黄瓜', '🥒', '500g/份', 4.00, 5.50, 90, 198, '份', 0, 1, 1),
(1, 2, '红富士苹果', '🍎', '1000g/份', 12.80, 15.00, 120, 523, '份', 1, 0, 1),
(1, 2, '进口香蕉', '🍌', '500g/份', 6.50, 8.00, 100, 287, '份', 0, 0, 1),
(1, 2, '新鲜草莓', '🍓', '250g/盒', 18.80, 22.00, 60, 356, '盒', 1, 1, 1),
(1, 2, '橙子', '🍊', '1000g/份', 9.90, 12.00, 80, 143, '份', 0, 0, 1),
(1, 3, '猪里脊肉', '🥩', '500g/份', 28.00, 32.00, 50, 124, '份', 1, 0, 1),
(1, 3, '鸡胸肉', '🍗', '500g/份', 18.50, 22.00, 80, 267, '份', 1, 0, 1),
(1, 3, '新鲜牛腩', '🥩', '500g/份', 45.00, 52.00, 40, 89, '份', 0, 0, 1),
(1, 4, '活虾', '🦐', '500g/份', 38.00, 45.00, 30, 78, '份', 1, 0, 1),
(1, 4, '鲜鱼', '🐟', '1条/份', 25.00, 30.00, 25, 56, '条', 0, 0, 1),
(1, 5, '土鸡蛋', '🥚', '30枚/盒', 28.00, 35.00, 60, 198, '盒', 1, 0, 1),
(1, 8, '纯牛奶', '🥛', '250ml*12盒', 32.00, 38.00, 100, 423, '箱', 1, 0, 1);

-- 商家2：绿色有机农场 的商品（merchant_id=2）
,(2, 1, '有机小白菜', '🥬', '300g/份', 6.80, 8.00, 80, 120, '份', 1, 1, 1)
,(2, 1, '有机番茄', '🍅', '500g/份', 9.90, 12.00, 60, 98, '份', 1, 0, 1)
,(2, 2, '有机草莓', '🍓', '250g/盒', 22.00, 28.00, 40, 76, '盒', 1, 1, 1)
,(2, 2, '有机猕猴桃', '🥝', '6个/袋', 18.50, 22.00, 50, 54, '袋', 0, 1, 1)
;
-- 商家3：海鲜水产批发 的商品（merchant_id=3）
INSERT INTO `products` (`merchant_id`, `category_id`, `name`, `image`, `spec`, `price`, `original_price`, `stock`, `sales`, `unit`, `is_hot`, `is_new`, `status`) VALUES
(3, 4, '野生黄花鱼', '🐟', '500g/条', 35.00, 42.00, 30, 88, '条', 1, 0, 1),
(3, 4, '基围虾', '🦐', '500g/份', 48.00, 58.00, 25, 65, '份', 1, 0, 1),
(3, 4, '生蚝', '🦪', '6只/份', 28.00, 36.00, 20, 43, '份', 0, 1, 1),
(3, 4, '梭子蟹', '🦀', '1只/份', 38.00, 46.00, 15, 37, '只', 1, 0, 1);

-- 轮播图（image留空，前端显示标题文字）
INSERT INTO `banners` (`title`, `image`, `sort_order`) VALUES
('🥬 新鲜蔬菜直供，品质保证', '', 1),
('🍎 今日特价水果，限时抢购', '', 2),
('🥩 优质肉类精选，放心购买', '', 3);

-- 优惠券
INSERT INTO `coupons` (`merchant_id`, `name`, `type`, `amount`, `min_amount`, `total`, `remain`, `start_time`, `end_time`) VALUES
(1, '新人专享满20减5', 1, 5.00, 20.00, 1000, 990, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
(1, '满50减10优惠券', 1, 10.00, 50.00, 500, 485, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY)),
(1, '满100减20优惠券', 1, 20.00, 100.00, 200, 196, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY));

-- 测试用户（密码通过 /api/auth/dev/reset-passwords 重置为 123456）
INSERT INTO `users` (`phone`, `password`, `nickname`, `gender`) VALUES
('13800000001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna', '张三', 1),
('13800000002', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Znna', '李四', 1);

-- 收货地址
INSERT INTO `addresses` (`user_id`, `name`, `phone`, `province`, `city`, `district`, `detail`, `is_default`) VALUES
(1, '张三', '13800000001', '河北省', '保定市', '莲池区', '天鹅小区3号楼201室', 1),
(1, '张三公司', '13800000001', '河北省', '保定市', '竞秀区', '朝阳大街科技园B座508', 0),
(2, '李四', '13800000002', '河北省', '保定市', '高新区', '碧桂园花园小区8栋1单元302', 1);

-- 演示订单（不同状态）
INSERT INTO `orders` (`order_no`,`user_id`,`merchant_id`,`rider_id`,`address_id`,`address_info`,`total_amount`,`discount_amount`,`delivery_fee`,`pay_amount`,`pay_type`,`pay_time`,`status`,`finish_time`,`created_at`) VALUES
('2026022500001',1,1,1,1,'{"name":"张三","phone":"13800000001","detail":"天鹅小区3号楼201室"}',47.30,5.00,3.00,45.30,1,DATE_SUB(NOW(),INTERVAL 5 DAY),4,DATE_SUB(NOW(),INTERVAL 5 DAY),DATE_SUB(NOW(),INTERVAL 5 DAY)),
('2026022500002',1,1,2,1,'{"name":"张三","phone":"13800000001","detail":"天鹅小区3号楼201室"}',28.00,0.00,3.00,31.00,1,DATE_SUB(NOW(),INTERVAL 3 DAY),4,DATE_SUB(NOW(),INTERVAL 3 DAY),DATE_SUB(NOW(),INTERVAL 3 DAY)),
('2026022500003',1,1,1,1,'{"name":"张三","phone":"13800000001","detail":"天鹅小区3号楼201室"}',57.60,10.00,3.00,50.60,1,DATE_SUB(NOW(),INTERVAL 1 DAY),3,NULL,DATE_SUB(NOW(),INTERVAL 1 DAY)),
('2026022500004',1,1,NULL,1,'{"name":"张三","phone":"13800000001","detail":"天鹅小区3号楼201室"}',38.00,0.00,3.00,41.00,1,DATE_SUB(NOW(),INTERVAL 2 HOUR),1,NULL,DATE_SUB(NOW(),INTERVAL 2 HOUR)),
('2026022500005',1,1,NULL,1,'{"name":"张三","phone":"13800000001","detail":"天鹅小区3号楼201室"}',18.80,0.00,3.00,21.80,1,DATE_SUB(NOW(),INTERVAL 30 MINUTE),2,NULL,DATE_SUB(NOW(),INTERVAL 30 MINUTE)),
('2026022500006',2,1,NULL,3,'{"name":"李四","phone":"13800000002","detail":"碧桂园花园小区8栋1单元302"}',32.30,0.00,3.00,35.30,1,DATE_SUB(NOW(),INTERVAL 1 DAY),4,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_SUB(NOW(),INTERVAL 1 DAY));

-- 订单商品明细
INSERT INTO `order_items` (`order_id`,`product_id`,`product_name`,`product_image`,`spec`,`price`,`quantity`,`subtotal`) VALUES
(1,1,'新鲜菠菜','🥬','500g/份',3.80,2,7.60),
(1,6,'红富士苹果','🍎','1000g/份',12.80,1,12.80),
(1,10,'猪里脊肉','🥩','500g/份',28.00,1,28.00),
(2,11,'鸡胸肉','🍗','500g/份',18.50,1,18.50),
(2,15,'土鸡蛋','🥚','30枚/盒',28.00,0,0.00),
(3,8,'新鲜草莓','🍓','250g/盒',18.80,2,37.60),
(3,16,'纯牛奶','🥛','250ml*12盒',32.00,1,32.00),
(4,7,'进口香蕉','🍌','500g/份',6.50,2,13.00),
(4,9,'橙子','🍊','1000g/份',9.90,1,9.90),
(4,4,'胡萝卜','🥕','500g/份',3.20,2,6.40),
(5,8,'新鲜草莓','🍓','250g/盒',18.80,1,18.80),
(6,1,'新鲜菠菜','🥬','500g/份',3.80,2,7.60),
(6,3,'本地白菜','🥬','1000g/份',4.50,1,4.50),
(6,15,'土鸡蛋','🥚','30枚/盒',28.00,1,28.00);

-- 配送记录（已完成订单）
INSERT INTO `deliveries` (`order_id`,`rider_id`,`pickup_time`,`deliver_time`,`status`) VALUES
(1,1,DATE_SUB(NOW(),INTERVAL 5 DAY),DATE_SUB(NOW(),INTERVAL 5 DAY),2),
(2,2,DATE_SUB(NOW(),INTERVAL 3 DAY),DATE_SUB(NOW(),INTERVAL 3 DAY),2),
(3,1,DATE_SUB(NOW(),INTERVAL 1 DAY),NULL,1),
(6,2,DATE_SUB(NOW(),INTERVAL 1 DAY),DATE_SUB(NOW(),INTERVAL 1 DAY),2);

-- 更新骑手配送统计
UPDATE `riders` SET `total_delivery`=12, `is_online`=1 WHERE `id`=1;
UPDATE `riders` SET `total_delivery`=8, `is_online`=0 WHERE `id`=2;

-- 商品评价（已完成订单）
INSERT INTO `reviews` (`order_id`,`order_item_id`,`user_id`,`product_id`,`rating`,`content`,`reply`) VALUES
(1,1,1,1,5,'菠菜很新鲜，颜色翠绿，口感好，下次还会购买！','感谢您的好评，我们会继续保持品质！'),
(1,2,1,6,5,'苹果又大又甜，很新鲜，物超所值。','谢谢您的支持！'),
(1,3,1,10,4,'猪肉新鲜，但分量稍微少了点，总体还不错。',NULL),
(2,4,1,11,5,'鸡胸肉质量很好，肉质紧实，非常满意！','感谢您的认可！'),
(6,12,2,1,5,'菠菜很嫩，品质好，配送也很快。',NULL),
(6,14,2,15,4,'鸡蛋很新鲜，土鸡蛋就是不一样。','欢迎下次再来！');

-- 更新商户销售统计
UPDATE `merchants` SET `total_sales`=1862.50, `total_orders`=6 WHERE `id`=1;

-- 促销活动表
CREATE TABLE IF NOT EXISTS `promotions` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT,
    `merchant_id`   BIGINT         NOT NULL DEFAULT 1,
    `type`          TINYINT        NOT NULL COMMENT '1-限时折扣 2-满减 3-满赠',
    `name`          VARCHAR(100)   NOT NULL COMMENT '活动名称',
    `description`   VARCHAR(500)   NULL     COMMENT '活动描述',
    `discount`      DECIMAL(4,2)   NULL     COMMENT '折扣率(如0.8=8折)',
    `min_amount`    DECIMAL(10,2)  NOT NULL DEFAULT 0 COMMENT '满减/满赠门槛',
    `reduce_amount` DECIMAL(10,2)  NULL     COMMENT '减免金额(满减用)',
    `gift_name`     VARCHAR(100)   NULL     COMMENT '赠品名称(满赠用)',
    `start_time`    DATETIME       NOT NULL,
    `end_time`      DATETIME       NOT NULL,
    `status`        TINYINT        NOT NULL DEFAULT 1 COMMENT '0-关闭 1-进行中',
    `created_at`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='促销活动表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_logs` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `operator_id`    BIGINT       NULL,
    `operator_role`  VARCHAR(20)  NULL     COMMENT 'admin/merchant/user',
    `operator_name`  VARCHAR(50)  NULL,
    `module`         VARCHAR(50)  NOT NULL COMMENT '操作模块',
    `action`         VARCHAR(50)  NOT NULL COMMENT 'LOGIN/CREATE/UPDATE/DELETE/AUDIT',
    `description`    VARCHAR(500) NOT NULL COMMENT '操作描述',
    `result`         VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS',
    `ip`             VARCHAR(50)  NULL,
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='操作日志表';

-- 系统参数配置表
CREATE TABLE IF NOT EXISTS `system_configs` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `config_key`   VARCHAR(100) NOT NULL COMMENT '配置键',
    `config_value` TEXT         NOT NULL COMMENT '配置值',
    `config_name`  VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_group` VARCHAR(50)  NOT NULL DEFAULT 'basic' COMMENT '分组',
    `remark`       VARCHAR(200) NULL,
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB COMMENT='系统参数配置表';

-- 初始化系统参数
INSERT IGNORE INTO `system_configs` (`config_key`,`config_value`,`config_name`,`config_group`,`remark`) VALUES
('site_name',        '社区生鲜',         '平台名称',   'basic',    '小程序显示的平台名称'),
('site_logo',        '',                 '平台Logo',  'basic',    'Logo图片URL'),
('delivery_fee',     '3.00',             '默认运费',   'order',    '低于免运费门槛时收取的运费'),
('free_delivery',    '30.00',            '免运费门槛', 'order',    '订单金额达到此值免运费'),
('order_timeout',    '30',               '订单超时(分钟)', 'order','未付款订单自动取消时间'),
('rider_unit_price', '3.00',             '骑手每单收入(元)', 'order', '每完成一单配送记入该金额；与用户侧免运费无关'),
('low_stock_alert',  '10',               '默认低库存预警', 'stock', '商品库存低于此值时预警'),
('contact_phone',    '400-000-0000',     '客服电话',   'contact',  '用户端显示的客服电话'),
('contact_qq',       '',                 '客服QQ',    'contact',  ''),
('about_us',         '专注社区生鲜配送，品质保证，30分钟送达。', '关于我们', 'about', '');

-- 促销活动示例数据
INSERT IGNORE INTO `promotions` (`merchant_id`,`type`,`name`,`description`,`discount`,`min_amount`,`reduce_amount`,`gift_name`,`start_time`,`end_time`,`status`) VALUES
(1, 1, '周末特惠8折', '每周末生鲜全场8折优惠', 0.80, 0.00, NULL, NULL, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(1, 2, '满30减5', '单笔订单满30元减5元', NULL, 30.00, 5.00, NULL, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(1, 3, '满50赠鸡蛋', '满50元赠送鸡蛋一盒', NULL, 50.00, NULL, '土鸡蛋6枚', '2026-01-01 00:00:00', '2026-06-30 23:59:59', 1);
