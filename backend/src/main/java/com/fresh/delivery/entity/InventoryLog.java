package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inventory_logs")
public class InventoryLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    // change 是 MySQL 保留关键字，必须用反引号转义
    @TableField("`change`")
    private Integer change;
    private Integer beforeQty;
    private Integer afterQty;
    @TableField("`type`")
    private String type;
    private String remark;
    private String operator;
    private LocalDateTime createdAt;
}
