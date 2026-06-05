-- migrate_v7.sql
-- 修复 operation_logs 表结构：补充新版实体所需列
-- 请在 Navicat 中对 fresh_delivery 数据库执行此脚本

USE `fresh_delivery`;

-- 使用存储过程安全地添加列（若列已存在则跳过）
DROP PROCEDURE IF EXISTS `upgrade_operation_logs`;

DELIMITER //
CREATE PROCEDURE `upgrade_operation_logs`()
BEGIN
    -- 添加 operator_id
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'operation_logs' AND COLUMN_NAME = 'operator_id'
    ) THEN
        ALTER TABLE `operation_logs` ADD COLUMN `operator_id` BIGINT NULL COMMENT '操作人ID' AFTER `id`;
    END IF;

    -- 添加 operator_role
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'operation_logs' AND COLUMN_NAME = 'operator_role'
    ) THEN
        ALTER TABLE `operation_logs` ADD COLUMN `operator_role` VARCHAR(20) NULL COMMENT 'admin/merchant/user' AFTER `operator_id`;
    END IF;

    -- 添加 operator_name
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'operation_logs' AND COLUMN_NAME = 'operator_name'
    ) THEN
        ALTER TABLE `operation_logs` ADD COLUMN `operator_name` VARCHAR(50) NULL COMMENT '操作人名称' AFTER `operator_role`;
    END IF;

    -- 添加 description（用 NULL 兼容已有旧数据行）
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'operation_logs' AND COLUMN_NAME = 'description'
    ) THEN
        ALTER TABLE `operation_logs` ADD COLUMN `description` VARCHAR(500) NULL COMMENT '操作描述';
    END IF;

    -- 添加 result
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'operation_logs' AND COLUMN_NAME = 'result'
    ) THEN
        ALTER TABLE `operation_logs` ADD COLUMN `result` VARCHAR(20) NOT NULL DEFAULT 'SUCCESS' COMMENT 'SUCCESS/FAIL';
    END IF;
END //
DELIMITER ;

CALL `upgrade_operation_logs`();
DROP PROCEDURE IF EXISTS `upgrade_operation_logs`;

SELECT 'migrate_v7 completed: operation_logs 表结构已更新' AS status;
