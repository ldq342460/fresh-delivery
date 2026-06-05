-- =====================================================
-- 迁移脚本 v2：新增促销/操作日志/系统配置三张表
-- 在 MySQL 中执行：source migrate_v2.sql
-- 或直接在 Navicat / DBeaver 中运行此文件
-- =====================================================

USE fresh_delivery;

-- ① 评价表追评字段（直接添加，首次执行用）
ALTER TABLE `reviews`
    ADD COLUMN `append_content` TEXT     NULL COMMENT '追评内容'  AFTER `is_anonymous`,
    ADD COLUMN `append_images`  TEXT     NULL COMMENT '追评图片'  AFTER `append_content`,
    ADD COLUMN `append_at`      DATETIME NULL COMMENT '追评时间'  AFTER `append_images`;

-- ① 配送表新增取货照片字段
ALTER TABLE `deliveries`
    ADD COLUMN `pickup_photo` VARCHAR(500) NULL COMMENT '取货凭证照片' AFTER `remark`;

-- ② 促销活动表
CREATE TABLE IF NOT EXISTS `promotions` (
    `id`            BIGINT         NOT NULL AUTO_INCREMENT,
    `merchant_id`   BIGINT         NOT NULL DEFAULT 1,
    `type`          TINYINT        NOT NULL COMMENT '1-限时折扣 2-满减 3-满赠',
    `name`          VARCHAR(100)   NOT NULL COMMENT '活动名称',
    `description`   VARCHAR(500)   NULL,
    `discount`      DECIMAL(4,2)   NULL     COMMENT '折扣率(如0.8=8折)',
    `min_amount`    DECIMAL(10,2)  NOT NULL DEFAULT 0,
    `reduce_amount` DECIMAL(10,2)  NULL,
    `gift_name`     VARCHAR(100)   NULL,
    `start_time`    DATETIME       NOT NULL,
    `end_time`      DATETIME       NOT NULL,
    `status`        TINYINT        NOT NULL DEFAULT 1 COMMENT '0-关闭 1-进行中',
    `created_at`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`       TINYINT        NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='促销活动表';

-- ③ 操作日志表
CREATE TABLE IF NOT EXISTS `operation_logs` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT,
    `operator_id`    BIGINT       NULL,
    `operator_role`  VARCHAR(20)  NULL,
    `operator_name`  VARCHAR(50)  NULL,
    `module`         VARCHAR(50)  NOT NULL,
    `action`         VARCHAR(50)  NOT NULL,
    `description`    VARCHAR(500) NOT NULL,
    `result`         VARCHAR(20)  NOT NULL DEFAULT 'SUCCESS',
    `ip`             VARCHAR(50)  NULL,
    `created_at`     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB COMMENT='操作日志表';

-- ④ 系统参数配置表
CREATE TABLE IF NOT EXISTS `system_configs` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT,
    `config_key`   VARCHAR(100) NOT NULL,
    `config_value` TEXT         NOT NULL,
    `config_name`  VARCHAR(100) NOT NULL,
    `config_group` VARCHAR(50)  NOT NULL DEFAULT 'basic',
    `remark`       VARCHAR(200) NULL,
    `created_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB COMMENT='系统参数配置表';

-- ⑤ 初始化系统参数（已存在则忽略）
INSERT IGNORE INTO `system_configs` (`config_key`,`config_value`,`config_name`,`config_group`,`remark`) VALUES
('site_name',        '社区生鲜',         '平台名称',       'basic',   '小程序显示的平台名称'),
('site_logo',        '',                 '平台Logo',      'basic',   'Logo图片URL'),
('delivery_fee',     '3.00',             '默认运费',       'order',   '低于免运费门槛时收取的运费'),
('free_delivery',    '30.00',            '免运费门槛',     'order',   '订单金额达到此值免运费'),
('order_timeout',    '30',               '订单超时(分钟)', 'order',   '未付款订单自动取消时间'),
('low_stock_alert',  '10',               '低库存预警值',   'stock',   '商品库存低于此值时预警'),
('contact_phone',    '400-000-0000',     '客服电话',       'contact', '用户端显示的客服电话'),
('contact_qq',       '',                 '客服QQ',        'contact', ''),
('about_us',         '专注社区生鲜配送，品质保证，30分钟送达。', '关于我们', 'about', '');

-- ⑥ 促销活动示例数据
INSERT IGNORE INTO `promotions` (`id`,`merchant_id`,`type`,`name`,`description`,`discount`,`min_amount`,`reduce_amount`,`gift_name`,`start_time`,`end_time`,`status`) VALUES
(1, 1, 1, '周末特惠8折', '每周末生鲜全场8折优惠', 0.80, 0.00, NULL, NULL, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(2, 1, 2, '满30减5',    '单笔订单满30元减5元',   NULL, 30.00, 5.00, NULL, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
(3, 1, 3, '满50赠鸡蛋', '满50元赠送鸡蛋一盒',   NULL, 50.00, NULL, '土鸡蛋6枚', '2026-01-01 00:00:00', '2026-06-30 23:59:59', 1);

SELECT '✅ 迁移完成！三张新表已创建，系统参数已初始化。' AS 结果;
