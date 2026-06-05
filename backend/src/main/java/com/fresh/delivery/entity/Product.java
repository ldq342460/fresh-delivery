package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("products")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private Long categoryId;
    private String name;
    private String image;
    private String images;
    private String detail;
    private String spec;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer sales;
    private String unit;
    private Integer isHot;
    private Integer isNew;
    private Integer status;
    private Integer lowStock;
    private Integer shelfLife;
    private LocalDate stockDate;
    /** 每日上架时间，NULL 表示全天上架，格式 HH:mm:ss */
    private String saleStartTime;
    /** 每日下架时间，NULL 表示全天上架，格式 HH:mm:ss */
    private String saleEndTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
