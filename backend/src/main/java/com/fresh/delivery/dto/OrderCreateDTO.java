package com.fresh.delivery.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class OrderCreateDTO {
    @NotNull(message = "收货地址不能为空")
    private Long addressId;
    private Long couponId;
    private Long promotionId;
    private String deliveryTime;
    private String remark;
    private Integer payType;
    private List<Long> cartIds;
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        private Long productId;
        private Integer quantity;
    }
}
