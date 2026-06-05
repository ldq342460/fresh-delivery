-- 迁移 v9：为 merchants / riders 添加 openid 字段（支持微信登录）
ALTER TABLE `merchants` ADD COLUMN IF NOT EXISTS `openid` VARCHAR(100) NULL COMMENT '微信openid';
ALTER TABLE `riders`    ADD COLUMN IF NOT EXISTS `openid` VARCHAR(100) NULL COMMENT '微信openid';
