package com.fresh.delivery.aspect;

import com.fresh.delivery.annotation.RecordLog;
import com.fresh.delivery.entity.Admin;
import com.fresh.delivery.entity.OperationLog;
import com.fresh.delivery.mapper.AdminMapper;
import com.fresh.delivery.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class RecordLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final AdminMapper adminMapper;

    @Around("@annotation(recordLog)")
    public Object around(ProceedingJoinPoint pjp, RecordLog recordLog) throws Throwable {
        String result = "SUCCESS";
        try {
            Object ret = pjp.proceed();
            return ret;
        } catch (Throwable t) {
            result = "FAIL";
            throw t;
        } finally {
            try {
                saveLog(recordLog, result);
            } catch (Exception e) {
                log.warn("操作日志记录失败: {}", e.getMessage());
            }
        }
    }

    private void saveLog(RecordLog recordLog, String result) {
        Long operatorId = null;
        String operatorName = "管理员";
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof Long id) {
                operatorId = id;
                Admin admin = adminMapper.selectById(id);
                if (admin != null) operatorName = admin.getName();
            }
        } catch (Exception ignored) {}

        String ip = "";
        try {
            ServletRequestAttributes attrs =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                ip = req.getHeader("X-Forwarded-For");
                if (ip == null || ip.isBlank()) ip = req.getRemoteAddr();
            }
        } catch (Exception ignored) {}

        OperationLog opLog = new OperationLog();
        opLog.setOperatorId(operatorId);
        opLog.setOperatorRole("admin");
        opLog.setOperatorName(operatorName);
        opLog.setOperator(operatorName);
        opLog.setRole("admin");
        opLog.setModule(recordLog.module());
        opLog.setAction(recordLog.action());
        opLog.setDescription(recordLog.desc());
        opLog.setResult(result);
        opLog.setIp(ip);
        operationLogMapper.insert(opLog);
    }
}
