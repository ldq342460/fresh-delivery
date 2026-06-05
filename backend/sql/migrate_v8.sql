-- migrate_v8.sql
-- 为商户表添加店铺地址字段，供骑手取货导航使用
-- 请在 Navicat 中对 fresh_delivery 数据库执行此脚本

USE `fresh_delivery`;

DROP PROCEDURE IF EXISTS `upgrade_merchants_v8`;

DELIMITER //
CREATE PROCEDURE `upgrade_merchants_v8`()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'merchants' AND COLUMN_NAME = 'shop_address'
    ) THEN
        ALTER TABLE `merchants` ADD COLUMN `shop_address` VARCHAR(500) NULL COMMENT '店铺地址' AFTER `notice`;
    END IF;
END //
DELIMITER ;

CALL `upgrade_merchants_v8`();
DROP PROCEDURE IF EXISTS `upgrade_merchants_v8`;

SELECT 'migrate_v8 completed: merchants 表已添加 shop_address 字段' AS status;
