package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reviews")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long orderItemId;
    private Long userId;
    private Long productId;
    private Integer rating;
    private String content;
    private String images;
    private String reply;
    private Integer isAnonymous;
    private LocalDateTime createdAt;
    /** 分项评分 */
    private Integer qualityRating;
    private Integer speedRating;
    private Integer serviceRating;
    /** 评价标签（逗号分隔） */
    private String tags;
    /** 追评内容 */
    private String appendContent;
    /** 追评图片 */
    private String appendImages;
    /** 追评时间 */
    private LocalDateTime appendAt;
    @TableLogic
    private Integer deleted;
}
