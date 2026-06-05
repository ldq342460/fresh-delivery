package com.fresh.delivery.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.entity.Promotion;
import com.fresh.delivery.mapper.PromotionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 促销活动定时任务：每分钟自动检查活动时间，更新状态
 * - 未开始(status=0) 且 startTime <= now <= endTime → 进行中(1)
 * - 进行中(status=1) 且 endTime < now              → 已结束(2)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromotionScheduleTask {

    private final PromotionMapper promotionMapper;

    @Scheduled(fixedRate = 60_000)
    public void syncPromotionStatus() {
        LocalDateTime now = LocalDateTime.now();

        // 1. 到了开始时间但还是"未开始"状态 → 自动开启
        List<Promotion> toStart = promotionMapper.selectList(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getStatus, 0)
                .le(Promotion::getStartTime, now)
                .ge(Promotion::getEndTime, now));
        if (!toStart.isEmpty()) {
            promotionMapper.update(null, new LambdaUpdateWrapper<Promotion>()
                    .eq(Promotion::getStatus, 0)
                    .le(Promotion::getStartTime, now)
                    .ge(Promotion::getEndTime, now)
                    .set(Promotion::getStatus, 1));
            log.info("[促销定时] 自动开启 {} 个活动", toStart.size());
        }

        // 2. 已过结束时间但还是"进行中"状态 → 自动结束
        int ended = promotionMapper.update(null, new LambdaUpdateWrapper<Promotion>()
                .eq(Promotion::getStatus, 1)
                .lt(Promotion::getEndTime, now)
                .set(Promotion::getStatus, 2));
        if (ended > 0) {
            log.info("[促销定时] 自动结束 {} 个活动", ended);
        }
    }
}
