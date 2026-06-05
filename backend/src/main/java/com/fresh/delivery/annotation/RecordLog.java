package com.fresh.delivery.annotation;

import java.lang.annotation.*;

/**
 * 标注在 Controller 方法上，触发操作日志记录。
 * 示例：@RecordLog(module = "商品管理", action = "CREATE", desc = "新增商品")
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RecordLog {

    /** 操作模块，如"商品管理"、"订单管理" */
    String module() default "";

    /** 操作类型：LOGIN / CREATE / UPDATE / DELETE / AUDIT / QUERY */
    String action() default "UPDATE";

    /** 操作描述 */
    String desc() default "";
}
