-- =====================================================
-- 迁移脚本 v5：新增消息聊天表
-- 在 Navicat 中只运行此文件
-- =====================================================

USE fresh_delivery;

-- 聊天消息表
CREATE TABLE IF NOT EXISTS `messages` (
    `id`            BIGINT NOT NULL AUTO_INCREMENT COMMENT '消息ID',
    `sender_id`     BIGINT NOT NULL COMMENT '发送者ID',
    `sender_role`   TINYINT NOT NULL COMMENT '发送者角色 1=用户 2=商户 3=骑手',
    `receiver_id`   BIGINT NOT NULL COMMENT '接收者ID',
    `receiver_role` TINYINT NOT NULL COMMENT '接收者角色 1=用户 2=商户 3=骑手',
    `order_id`      BIGINT NULL COMMENT '关联订单ID（可为空）',
    `content`       TEXT NOT NULL COMMENT '消息内容',
    `msg_type`      TINYINT DEFAULT 1 COMMENT '消息类型 1=文本 2=图片',
    `is_read`       TINYINT DEFAULT 0 COMMENT '是否已读 0=未读 1=已读',
    `created_at`    DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted`       TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    INDEX `idx_sender`   (`sender_id`, `sender_role`),
    INDEX `idx_receiver` (`receiver_id`, `receiver_role`),
    INDEX `idx_order`    (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-商户-骑手聊天消息表';

SELECT '✅ 迁移完成！messages 表已创建。' AS 结果;
