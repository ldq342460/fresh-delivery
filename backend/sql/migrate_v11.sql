-- v11：骑手每单收入（与用户实付运费独立，管理员在「订单设置」中配置 rider_unit_price）
ALTER TABLE orders ADD COLUMN rider_income DECIMAL(10,2) NULL COMMENT '骑手本单收入(送达时按配置写入)';

INSERT IGNORE INTO system_configs (`config_key`,`config_value`,`config_name`,`config_group`,`remark`) VALUES
('rider_unit_price', '3.00', '骑手每单收入(元)', 'order', '每完成一单配送记入该金额；与用户侧免运费无关，统计收入以此为准');
