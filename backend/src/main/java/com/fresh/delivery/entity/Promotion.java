package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("promotions")
public class Promotion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    /** 1-限时折扣 2-满减 3-满赠 */
    private Integer type;
    private String name;
    private String description;
    /** 折扣率（type=1时使用，如0.8表示8折） */
    private BigDecimal discount;
    /** 满减/满赠门槛金额 */
    private BigDecimal minAmount;
    /** 减免金额（type=2时使用） */
    private BigDecimal reduceAmount;
    /** 赠品名称（type=3时使用） */
    private String giftName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    /** 0-未开始 1-进行中 2-已结束 3-已关闭 */
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
