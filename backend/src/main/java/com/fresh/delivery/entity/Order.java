package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long merchantId;
    private Long riderId;
    private Long addressId;
    private String addressInfo;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal deliveryFee;
    /** 骑手本单收入，送达时按系统配置 rider_unit_price 写入，统计与 deliveryFee 独立 */
    private BigDecimal riderIncome;
    private BigDecimal payAmount;
    private Long couponId;
    private Integer payType;
    private LocalDateTime payTime;
    private String deliveryTime;
    private String remark;
    private Integer status;
    private String cancelReason;
    private Integer refundStatus;  // 0无 1申请中 2已通过 3已拒绝
    private String refundReason;
    private LocalDateTime finishTime;
    private Double riderLat;
    private Double riderLng;
    private Integer riderEtaMinutes;
    private LocalDateTime riderEtaUpdated;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
