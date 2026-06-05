package com.fresh.delivery.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("operation_logs")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 操作人ID */
    private Long operatorId;
    /** 操作人角色（扩展列）：admin/merchant/user */
    private String operatorRole;
    /** 操作人名称（扩展列） */
    private String operatorName;
    /** 操作人（数据库 NOT NULL 列，与 operatorName 同值） */
    private String operator;
    /** 角色（数据库 NOT NULL 列，与 operatorRole 同值） */
    private String role;
    /** 操作模块 */
    private String module;
    /** 操作类型：LOGIN/CREATE/UPDATE/DELETE/AUDIT */
    private String action;
    /** 操作描述 */
    private String description;
    /** 操作结果：SUCCESS/FAIL */
    private String result;
    /** 客户端IP */
    private String ip;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
