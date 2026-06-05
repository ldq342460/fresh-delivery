package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("riders")
public class Rider {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String phone;
    private String password;
    private String avatar;
    private String openid;
    private Integer status;
    private Integer isOnline;
    private Integer totalDelivery;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    @TableLogic
    private Integer deleted;
}
