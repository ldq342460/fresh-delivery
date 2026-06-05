-- v12: 商品表增加保质期和入库日期字段，用于生鲜新鲜度管理
ALTER TABLE products ADD COLUMN shelf_life INT NULL COMMENT '保质期(天)' AFTER low_stock;
ALTER TABLE products ADD COLUMN stock_date DATE NULL COMMENT '入库日期' AFTER shelf_life;
