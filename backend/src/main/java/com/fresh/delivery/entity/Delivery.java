package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("deliveries")
public class Delivery {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long riderId;
    private LocalDateTime pickupTime;
    private LocalDateTime deliverTime;
    private Integer status;
    private String remark;
    /** 取货凭证照片 */
    private String pickupPhoto;
    /** 送达凭证照片 */
    private String photo;
    /** 是否超时（0正常 1超时） */
    private Integer isTimeout;
    /** 超时分钟数 */
    private Integer timeoutMinutes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
