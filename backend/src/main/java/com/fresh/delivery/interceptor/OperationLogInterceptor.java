package com.fresh.delivery.interceptor;

import com.fresh.delivery.annotation.RecordLog;
import com.fresh.delivery.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 操作日志拦截器：拦截带 @OperationLog 注解的 Controller 方法，
 * 在请求完成后自动写入 operation_logs 表。
 * 使用 Spring MVC HandlerInterceptor，无需 AspectJ 依赖。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogInterceptor implements HandlerInterceptor {

    private final OperationLogMapper operationLogMapper;

    private static final String ATTR_START = "_oplog_start";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod hm && hm.hasMethodAnnotation(RecordLog.class)) {
            request.setAttribute(ATTR_START, System.currentTimeMillis());
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        if (!(handler instanceof HandlerMethod hm)) return;
        RecordLog ann = hm.getMethodAnnotation(RecordLog.class);
        if (ann == null) return;

        com.fresh.delivery.entity.OperationLog entity = new com.fresh.delivery.entity.OperationLog();
        entity.setModule(ann.module());
        entity.setAction(ann.action());

        // 操作描述
        String desc = ann.desc().isBlank()
                ? ann.module() + " - " + ann.action()
                : ann.desc();
        entity.setDescription(desc.length() > 200 ? desc.substring(0, 200) : desc);

        // 操作结果
        entity.setResult(ex == null && response.getStatus() < 400 ? "SUCCESS" : "FAIL");

        // 获取操作人信息
        try {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Long id) {
                entity.setOperatorId(id);
            }
            if (auth != null) {
                entity.setOperatorRole(resolveRole(auth.getAuthorities().toString()));
            }
        } catch (Exception ignored) {}

        // 客户端 IP
        try {
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isBlank()) ip = request.getRemoteAddr();
            entity.setIp(ip.length() > 45 ? ip.substring(0, 45) : ip);
        } catch (Exception ignored) {}

        try {
            operationLogMapper.insert(entity);
        } catch (Exception e) {
            log.warn("操作日志写入失败: {}", e.getMessage());
        }
    }

    private String resolveRole(String authorities) {
        if (authorities.contains("ROLE_ADMIN"))    return "admin";
        if (authorities.contains("ROLE_MERCHANT")) return "merchant";
        if (authorities.contains("ROLE_RIDER"))    return "rider";
        return "user";
    }
}
