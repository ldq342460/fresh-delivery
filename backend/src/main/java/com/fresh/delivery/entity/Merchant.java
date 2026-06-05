package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("merchants")
public class Merchant {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String logo;
    private String phone;
    private String openid;
    private String password;
    private String description;
    private String notice;
    private String shopAddress;
    private Integer isOpen;
    /** 0-待审核 1-已通过 2-已拒绝 3-已禁用 */
    private Integer status;
    /** 拒绝原因（status=2时填写） */
    private String rejectReason;
    private BigDecimal totalSales;
    private Integer totalOrders;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
