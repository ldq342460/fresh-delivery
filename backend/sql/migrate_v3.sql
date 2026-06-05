-- =====================================================
-- 迁移脚本 v3：配送表新增取货照片字段
-- 在 Navicat / DBeaver 中运行此文件即可
-- =====================================================

USE fresh_delivery;

-- 配送表新增取货凭证照片字段
ALTER TABLE `deliveries`
    ADD COLUMN `pickup_photo` VARCHAR(500) NULL COMMENT '取货凭证照片' AFTER `remark`;

SELECT '✅ 迁移完成！deliveries 表已新增 pickup_photo 字段。' AS 结果;
