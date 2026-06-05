-- =====================================================
-- 迁移脚本 v6：修复 reviews 表（可重复执行）
-- 在 Navicat 中只运行此文件
-- =====================================================

USE fresh_delivery;

-- 1. order_item_id 改为可空
ALTER TABLE `reviews`
    MODIFY COLUMN `order_item_id` BIGINT NULL DEFAULT NULL COMMENT '订单明细ID（可为空）';

-- 2. product_id 改为可空
ALTER TABLE `reviews`
    MODIFY COLUMN `product_id` BIGINT NULL DEFAULT NULL COMMENT '商品ID（可为空）';

-- 3. 补充分项评分字段（已存在会报 1060，忽略即可）
ALTER TABLE `reviews` ADD COLUMN `quality_rating` TINYINT DEFAULT 5 COMMENT '商品质量评分';
ALTER TABLE `reviews` ADD COLUMN `speed_rating`   TINYINT DEFAULT 5 COMMENT '配送速度评分';
ALTER TABLE `reviews` ADD COLUMN `service_rating` TINYINT DEFAULT 5 COMMENT '服务态度评分';
ALTER TABLE `reviews` ADD COLUMN `tags`           VARCHAR(200) NULL COMMENT '评价标签';

SELECT '✅ 迁移完成！reviews 表已修复。' AS 结果;
