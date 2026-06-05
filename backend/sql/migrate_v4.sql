-- =====================================================
-- 迁移脚本 v4：商户审核流程完善
-- 在 Navicat 中只运行此文件
-- =====================================================

USE fresh_delivery;

-- merchants 表新增拒绝原因字段
ALTER TABLE `merchants`
    ADD COLUMN `reject_reason` VARCHAR(200) NULL COMMENT '审核拒绝原因' AFTER `status`;

-- 把原 status=0（禁用）的商户改为 status=3，与新语义对齐
-- 原语义：0=禁用 1=通过 2=拒绝
-- 新语义：0=待审核 1=通过 2=拒绝 3=禁用
UPDATE `merchants` SET `status` = 3 WHERE `status` = 0;

SELECT '✅ 迁移完成！merchants 表已新增 reject_reason 字段，status 语义已更新。' AS 结果;
