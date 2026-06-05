package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("messages")
public class Message {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long senderId;
    private Integer senderRole;   // 1=用户 2=商户 3=骑手
    private Long receiverId;
    private Integer receiverRole; // 1=用户 2=商户 3=骑手
    private Long orderId;
    private String content;
    private Integer msgType;      // 1=文本 2=图片
    private Integer isRead;       // 0未读 1已读
    private LocalDateTime createdAt;
    @TableLogic
    private Integer deleted;
}
