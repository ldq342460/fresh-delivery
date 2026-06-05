package com.fresh.delivery.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.entity.InventoryLog;
import com.fresh.delivery.entity.Order;
import com.fresh.delivery.entity.OrderItem;
import com.fresh.delivery.entity.Product;
import com.fresh.delivery.mapper.InventoryLogMapper;
import com.fresh.delivery.mapper.OrderItemMapper;
import com.fresh.delivery.mapper.OrderMapper;
import com.fresh.delivery.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 未支付订单自动取消定时任务：每分钟扫描一次，
 * 对状态=0（待付款）且下单超过 15 分钟的订单自动取消并回滚库存。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCancelTask {

    private final OrderMapper       orderMapper;
    private final OrderItemMapper   orderItemMapper;
    private final ProductMapper     productMapper;
    private final InventoryLogMapper inventoryLogMapper;

    /** 未支付超时时长：15 分钟 */
    private static final int TIMEOUT_MINUTES = 15;

    @Scheduled(fixedRate = 60_000)
    @Transactional(rollbackFor = Exception.class)
    public void cancelExpiredOrders() {
        LocalDateTime deadline = LocalDateTime.now().minusMinutes(TIMEOUT_MINUTES);

        List<Order> expired = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0)
                .lt(Order::getCreatedAt, deadline));

        if (expired.isEmpty()) return;

        for (Order order : expired) {
            // 将订单状态改为 5（已取消）
            orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                    .eq(Order::getId, order.getId())
                    .set(Order::getStatus, 5)
                    .set(Order::getCancelReason, "超时未支付，系统自动取消"));

            // 回滚各商品库存
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
            for (OrderItem item : items) {
                Product p = productMapper.selectById(item.getProductId());
                if (p == null) continue;
                int restored = p.getStock() + item.getQuantity();
                productMapper.update(null, new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, p.getId())
                        .set(Product::getStock, restored));
                InventoryLog iLog = new InventoryLog();
                iLog.setProductId(p.getId());
                iLog.setChange(item.getQuantity());
                iLog.setBeforeQty(p.getStock());
                iLog.setAfterQty(restored);
                iLog.setType("cancel");
                iLog.setRemark("超时未支付自动取消: " + order.getOrderNo());
                inventoryLogMapper.insert(iLog);
            }
            log.info("[订单自动取消] 订单 {} 已超时取消", order.getOrderNo());
        }
        log.info("[订单自动取消] 本次共取消 {} 笔超时未支付订单", expired.size());
    }
}
