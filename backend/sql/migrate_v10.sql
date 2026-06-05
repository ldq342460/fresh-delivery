-- 骑手实时位置 + 预计送达（分钟）
ALTER TABLE orders ADD COLUMN rider_lat  DOUBLE       NULL COMMENT '骑手实时纬度';
ALTER TABLE orders ADD COLUMN rider_lng  DOUBLE       NULL COMMENT '骑手实时经度';
ALTER TABLE orders ADD COLUMN rider_eta_minutes INT   NULL COMMENT '骑手预计剩余配送分钟数';
ALTER TABLE orders ADD COLUMN rider_eta_updated DATETIME NULL COMMENT '骑手位置最后更新时间';
