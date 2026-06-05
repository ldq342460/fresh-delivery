package com.fresh.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.entity.*;
import com.fresh.delivery.mapper.*;
import com.fresh.delivery.service.RiderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RiderServiceImpl implements RiderService {

    private final RiderMapper riderMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final DeliveryMapper deliveryMapper;
    private final MerchantMapper merchantMapper;
    private final UserMapper userMapper;
    private final SystemConfigMapper systemConfigMapper;

    @Override
    public Rider getInfo(Long riderId) {
        Rider rider = riderMapper.selectById(riderId);
        if (rider != null) rider.setPassword(null);
        return rider;
    }

    @Override
    public void updateInfo(Long riderId, Map<String, String> body) {
        LambdaUpdateWrapper<Rider> wrapper = new LambdaUpdateWrapper<Rider>().eq(Rider::getId, riderId);
        if (body.containsKey("name") && body.get("name") != null) {
            wrapper.set(Rider::getName, body.get("name"));
        }
        if (body.containsKey("avatar") && body.get("avatar") != null) {
            wrapper.set(Rider::getAvatar, body.get("avatar"));
        }
        riderMapper.update(null, wrapper);
    }

    @Override
    public Map<String, Object> toggleOnline(Long riderId) {
        Rider rider = riderMapper.selectById(riderId);
        int newStatus = rider.getIsOnline() == 1 ? 0 : 1;
        riderMapper.update(null, new LambdaUpdateWrapper<Rider>()
                .eq(Rider::getId, riderId).set(Rider::getIsOnline, newStatus));
        return Map.of("isOnline", newStatus);
    }

    @Override
    public List<Map<String, Object>> availableOrders() {
        return buildOrderList(orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 3).isNull(Order::getRiderId)
                .orderByAsc(Order::getCreatedAt).last("LIMIT 20")));
    }

    @Override
    public List<Map<String, Object>> myOrders(Long riderId, Integer status) {
        return buildOrderList(orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getRiderId, riderId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getCreatedAt)));
    }

    @Override
    public Map<String, Object> orderDetail(Long orderId, Long riderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        Delivery delivery = deliveryMapper.selectOne(
                new LambdaQueryWrapper<Delivery>().eq(Delivery::getOrderId, orderId).last("LIMIT 1"));
        // 补充商户信息（店铺名、店铺地址），供骑手取货导航使用
        Map<String, Object> shopInfo = new HashMap<>();
        if (order.getMerchantId() != null) {
            Merchant merchant = merchantMapper.selectById(order.getMerchantId());
            if (merchant != null) {
                shopInfo.put("id", merchant.getId());
                shopInfo.put("name", merchant.getName());
                shopInfo.put("phone", merchant.getPhone());
                shopInfo.put("address", merchant.getShopAddress() != null ? merchant.getShopAddress() : "");
                shopInfo.put("logo", merchant.getLogo());
            }
        }
        Map<String, Object> result = new HashMap<>();
        // 补充用户信息（头像、昵称），用于骑手端显示收货人
        Map<String, Object> userInfo = new HashMap<>();
        if (order.getUserId() != null) {
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                userInfo.put("avatar", user.getAvatar() != null ? user.getAvatar() : "");
                userInfo.put("nickname", user.getNickname() != null ? user.getNickname() : "");
            }
        }
        result.put("order", order);
        result.put("items", items);
        result.put("delivery", delivery != null ? delivery : new Delivery());
        result.put("shop", shopInfo);
        result.put("userInfo", userInfo);
        result.put("riderEarning", resolveDisplayRiderEarning(order, resolveRiderUnitPrice()));
        return result;
    }

    @Override
    public void grabOrder(Long orderId, Long riderId) {
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getStatus, 3).isNull(Order::getRiderId)
                .set(Order::getRiderId, riderId));
        if (updated == 0) throw new RuntimeException("抢单失败，订单已被抢走");
        Delivery delivery = new Delivery();
        delivery.setOrderId(orderId);
        delivery.setRiderId(riderId);
        delivery.setStatus(0);
        deliveryMapper.insert(delivery);
    }

    @Override
    public void dropOrder(Long orderId, Long riderId) {
        Delivery delivery = deliveryMapper.selectOne(new LambdaQueryWrapper<Delivery>()
                .eq(Delivery::getOrderId, orderId).eq(Delivery::getRiderId, riderId).eq(Delivery::getStatus, 0));
        if (delivery == null) throw new RuntimeException("只有待取货状态的订单可以放弃");
        deliveryMapper.deleteById(delivery.getId());
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).set(Order::getRiderId, null).set(Order::getStatus, 3));
    }

    @Override
    public void pickup(Long orderId, Long riderId, String pickupPhoto) {
        deliveryMapper.update(null, new LambdaUpdateWrapper<Delivery>()
                .eq(Delivery::getOrderId, orderId).eq(Delivery::getRiderId, riderId)
                .set(Delivery::getStatus, 1)
                .set(Delivery::getPickupTime, LocalDateTime.now())
                .set(pickupPhoto != null, Delivery::getPickupPhoto, pickupPhoto));
    }

    @Override
    public void deliver(Long orderId, Long riderId, String photo) {
        LocalDateTime now = LocalDateTime.now();

        // 查询订单获取下单时间，判断是否超时（90分钟限制）
        Order order = orderMapper.selectById(orderId);
        int timeoutMinutes = 0;
        boolean isTimeout = false;
        if (order != null && order.getCreatedAt() != null) {
            long elapsedMinutes = java.time.Duration.between(order.getCreatedAt(), now).toMinutes();
            if (elapsedMinutes > 90) {
                isTimeout = true;
                timeoutMinutes = (int)(elapsedMinutes - 90);
            }
        }

        // 更新配送记录
        deliveryMapper.update(null, new LambdaUpdateWrapper<Delivery>()
                .eq(Delivery::getOrderId, orderId).eq(Delivery::getRiderId, riderId)
                .set(Delivery::getStatus, 2)
                .set(Delivery::getDeliverTime, now)
                .set(photo != null, Delivery::getPhoto, photo)
                .set(Delivery::getIsTimeout, isTimeout ? 1 : 0)
                .set(isTimeout, Delivery::getTimeoutMinutes, timeoutMinutes));

        // 超时扣10%收入
        BigDecimal riderIncome = resolveRiderUnitPrice();
        if (isTimeout) {
            riderIncome = riderIncome.multiply(new BigDecimal("0.9"))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
        }

        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .set(Order::getStatus, 4)
                .set(Order::getFinishTime, now)
                .set(Order::getRiderIncome, riderIncome));
        riderMapper.update(null, new LambdaUpdateWrapper<Rider>()
                .eq(Rider::getId, riderId).setSql("total_delivery = total_delivery + 1"));
    }

    /** 管理员配置 rider_unit_price，缺省 3 元 */
    private BigDecimal resolveRiderUnitPrice() {
        SystemConfig c = systemConfigMapper.selectOne(new LambdaQueryWrapper<SystemConfig>()
                .eq(SystemConfig::getConfigKey, "rider_unit_price"));
        if (c == null || c.getConfigValue() == null || c.getConfigValue().isBlank()) {
            return new BigDecimal("3.00");
        }
        try {
            return new BigDecimal(c.getConfigValue().trim());
        } catch (Exception e) {
            return new BigDecimal("3.00");
        }
    }

    /** 统计收入：优先 rider_income，历史订单无该字段时用 delivery_fee */
    private double orderRiderEarningAmount(Order o) {
        if (o.getRiderIncome() != null) return o.getRiderIncome().doubleValue();
        if (o.getDeliveryFee() != null) return o.getDeliveryFee().doubleValue();
        return 0;
    }

    @Override
    public void exception(Long orderId, Long riderId, String remark) {
        deliveryMapper.update(null, new LambdaUpdateWrapper<Delivery>()
                .eq(Delivery::getOrderId, orderId).eq(Delivery::getRiderId, riderId)
                .set(Delivery::getRemark, remark));
    }

    @Override
    public Map<String, Object> statistics(Long riderId) {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();

        long totalDelivery = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getRiderId, riderId).eq(Order::getStatus, 4));
        long todayDelivery = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getRiderId, riderId).eq(Order::getStatus, 4).ge(Order::getFinishTime, todayStart));
        long delivering = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getRiderId, riderId).eq(Order::getStatus, 3));

        double totalEarnings = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getRiderId, riderId).eq(Order::getStatus, 4)
                .select(Order::getRiderIncome, Order::getDeliveryFee))
                .stream().mapToDouble(this::orderRiderEarningAmount).sum();

        double todayEarnings = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getRiderId, riderId).eq(Order::getStatus, 4)
                .ge(Order::getFinishTime, todayStart)
                .select(Order::getRiderIncome, Order::getDeliveryFee))
                .stream().mapToDouble(this::orderRiderEarningAmount).sum();

        // 超时配送次数（通过 delivery 表统计）
        long timeoutCount = deliveryMapper.selectCount(new LambdaQueryWrapper<Delivery>()
                .eq(Delivery::getRiderId, riderId).eq(Delivery::getIsTimeout, 1));
        // 准时率
        String onTimeRate = totalDelivery > 0
                ? String.format("%.1f", (1.0 - (double)timeoutCount / totalDelivery) * 100) + "%"
                : "100%";

        Map<String, Object> result = new HashMap<>();
        result.put("totalDelivery", totalDelivery);
        result.put("todayDelivery", todayDelivery);
        result.put("delivering", delivering);
        result.put("totalEarnings", String.format("%.2f", totalEarnings));
        result.put("todayEarnings", String.format("%.2f", todayEarnings));
        result.put("timeoutCount", timeoutCount);
        result.put("onTimeRate", onTimeRate);
        return result;
    }

    private List<Map<String, Object>> buildOrderList(List<Order> orders) {
        BigDecimal unitPrice = resolveRiderUnitPrice();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order order : orders) {
            Map<String, Object> map = new HashMap<>();
            map.put("order", order);
            map.put("items", orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
            Delivery delivery = deliveryMapper.selectOne(new LambdaQueryWrapper<Delivery>()
                    .eq(Delivery::getOrderId, order.getId()).last("LIMIT 1"));
            map.put("delivery", delivery != null ? delivery : new Delivery());
            map.put("riderEarning", resolveDisplayRiderEarning(order, unitPrice));
            result.add(map);
        }
        return result;
    }

    private BigDecimal resolveDisplayRiderEarning(Order order, BigDecimal unitPrice) {
        if (order.getRiderIncome() != null) return order.getRiderIncome();
        if (order.getStatus() != null && order.getStatus() == 4 && order.getDeliveryFee() != null) {
            return order.getDeliveryFee();
        }
        return unitPrice;
    }
}
