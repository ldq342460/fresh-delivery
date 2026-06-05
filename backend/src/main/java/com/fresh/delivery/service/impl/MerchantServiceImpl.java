package com.fresh.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fresh.delivery.entity.*;
import com.fresh.delivery.mapper.*;
import com.fresh.delivery.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final PromotionMapper promotionMapper;

    @Override
    public Merchant getInfo(Long merchantId) {
        Merchant m = merchantMapper.selectById(merchantId);
        if (m != null) m.setPassword(null);
        return m;
    }

    @Override
    public void updateInfo(Long merchantId, Merchant merchant) {
        merchant.setId(merchantId);
        merchant.setPassword(null);
        merchantMapper.updateById(merchant);
    }

    @Override
    public void changePassword(Long merchantId, String oldPwd, String newPwd) {
        if (oldPwd == null || newPwd == null || newPwd.length() < 6)
            throw new RuntimeException("参数不合法，新密码不能少于6位");
        Merchant m = merchantMapper.selectById(merchantId);
        if (m == null) throw new RuntimeException("账号不存在");
        if (!oldPwd.equals(m.getPassword())) throw new RuntimeException("原密码不正确");
        merchantMapper.update(null, new LambdaUpdateWrapper<Merchant>()
                .eq(Merchant::getId, merchantId).set(Merchant::getPassword, newPwd));
    }

    @Override
    public Map<String, Object> toggleOpen(Long merchantId) {
        Merchant m = merchantMapper.selectById(merchantId);
        int newState = m.getIsOpen() == 1 ? 0 : 1;
        merchantMapper.update(null, new LambdaUpdateWrapper<Merchant>()
                .eq(Merchant::getId, merchantId).set(Merchant::getIsOpen, newState));
        return Map.of("isOpen", newState);
    }

    @Override
    public Map<String, Object> dashboard(Long merchantId) {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();

        long totalOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId).ne(Order::getStatus, 5));
        long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId).ge(Order::getCreatedAt, todayStart).ne(Order::getStatus, 5));
        long pendingOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 1));

        BigDecimal totalSales = sumPayAmount(orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 4).select(Order::getPayAmount)));
        BigDecimal todaySales = sumPayAmount(orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 4)
                .ge(Order::getCreatedAt, todayStart).select(Order::getPayAmount)));

        List<Map<String, Object>> weekly = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dayStart = todayStart.minusDays(i);
            LocalDateTime dayEnd = dayStart.plusDays(1);
            long dayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getMerchantId, merchantId).ne(Order::getStatus, 5)
                    .ge(Order::getCreatedAt, dayStart).lt(Order::getCreatedAt, dayEnd));
            BigDecimal daySales = sumPayAmount(orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 4)
                    .ge(Order::getCreatedAt, dayStart).lt(Order::getCreatedAt, dayEnd)
                    .select(Order::getPayAmount)));
            Map<String, Object> day = new HashMap<>();
            day.put("date", dayStart.toLocalDate().toString().substring(5));
            day.put("orders", dayOrders);
            day.put("sales", daySales);
            weekly.add(day);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("totalOrders", totalOrders);
        data.put("todayOrders", todayOrders);
        data.put("pendingOrders", pendingOrders);
        data.put("totalSales", totalSales.setScale(2, RoundingMode.HALF_UP));
        data.put("todaySales", todaySales.setScale(2, RoundingMode.HALF_UP));
        data.put("weekly", weekly);
        return data;
    }

    // ── 订单 ──────────────────────────────────────────────────────────────────

    @Override
    public Map<String, Object> orderList(Long merchantId, int page, int size, Integer status) {
        Page<Order> orders = orderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getMerchantId, merchantId)
                        .eq(status != null, Order::getStatus, status)
                        .orderByDesc(Order::getCreatedAt));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Order order : orders.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("order", order);
            map.put("items", orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
            result.add(map);
        }
        return Map.of("records", result, "total", orders.getTotal());
    }

    @Override
    public void acceptOrder(Long orderId, Long merchantId) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 1)
                .set(Order::getStatus, 2));
    }

    @Override
    public void packOrder(Long orderId, Long merchantId) {
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 2)
                .set(Order::getStatus, 6));
        if (updated == 0) throw new RuntimeException("操作失败，请确认订单状态");
    }

    @Override
    public void dispatchOrder(Long orderId, Long merchantId) {
        // 支持从"已接单"(2，旧数据兼容)或"打包中"(6)出库
        int updated = orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getMerchantId, merchantId)
                .in(Order::getStatus, java.util.Arrays.asList(2, 6))
                .set(Order::getStatus, 3));
        if (updated == 0) throw new RuntimeException("操作失败，请确认订单状态");
    }

    @Override
    public void rejectOrder(Long orderId, Long merchantId, String reason) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getMerchantId, merchantId)
                .set(Order::getStatus, 5).set(Order::getCancelReason, reason));
    }

    // ── 优惠券 ────────────────────────────────────────────────────────────────

    @Override
    public List<Coupon> couponList(Long merchantId) {
        return couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getMerchantId, merchantId).orderByDesc(Coupon::getCreatedAt));
    }

    @Override
    public Coupon createCoupon(Coupon coupon, Long merchantId) {
        coupon.setMerchantId(merchantId);
        coupon.setRemain(coupon.getTotal());
        couponMapper.insert(coupon);
        return coupon;
    }

    @Override
    public void updateCouponStatus(Long couponId, Integer status, Long merchantId) {
        couponMapper.update(null, new LambdaUpdateWrapper<Coupon>()
                .eq(Coupon::getId, couponId).eq(Coupon::getMerchantId, merchantId)
                .set(Coupon::getStatus, status));
    }

    // ── 促销活动 ──────────────────────────────────────────────────────────────

    @Override
    public List<Promotion> promotionList(Long merchantId) {
        return promotionMapper.selectList(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getMerchantId, merchantId).orderByDesc(Promotion::getCreatedAt));
    }

    @Override
    public Promotion addPromotion(Promotion promotion, Long merchantId) {
        promotion.setMerchantId(merchantId);
        promotionMapper.insert(promotion);
        return promotion;
    }

    @Override
    public void updatePromotion(Long id, Promotion promotion, Long merchantId) {
        promotion.setId(id);
        promotion.setMerchantId(merchantId);
        promotionMapper.updateById(promotion);
    }

    @Override
    public void togglePromotion(Long id, Integer status, Long merchantId) {
        promotionMapper.update(null, new LambdaUpdateWrapper<Promotion>()
                .eq(Promotion::getId, id).eq(Promotion::getMerchantId, merchantId)
                .set(Promotion::getStatus, status));
    }

    @Override
    public void deletePromotion(Long id, Long merchantId) {
        promotionMapper.delete(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getId, id).eq(Promotion::getMerchantId, merchantId));
    }

    /**
     * 促销活动效果统计：
     * - 优惠券活动：统计关联优惠券的领取数、使用数、总优惠金额
     * - 满减/满赠：因无直接关联订单字段，统计活动时段内的订单数和总金额（近似）
     */
    @Override
    public List<Map<String, Object>> promotionStats(Long merchantId) {
        List<Promotion> promotions = promotionMapper.selectList(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getMerchantId, merchantId).orderByDesc(Promotion::getCreatedAt));

        // 预加载该商户所有优惠券及使用情况
        List<Coupon> coupons = couponMapper.selectList(new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getMerchantId, merchantId));
        Map<Long, Coupon> couponMap = new HashMap<>();
        coupons.forEach(c -> couponMap.put(c.getId(), c));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Promotion promo : promotions) {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("id", promo.getId());
            stat.put("name", promo.getName());
            stat.put("type", promo.getType());
            stat.put("status", promo.getStatus());
            stat.put("startTime", promo.getStartTime());
            stat.put("endTime", promo.getEndTime());

            if (promo.getType() == 1) {
                // 限时折扣：统计活动期间完成订单数和总金额
                LocalDateTime start = promo.getStartTime() != null ? promo.getStartTime() : LocalDateTime.MIN;
                LocalDateTime end = promo.getEndTime() != null ? promo.getEndTime() : LocalDateTime.now();
                long orderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                        .eq(Order::getMerchantId, merchantId)
                        .in(Order::getStatus, Arrays.asList(1, 2, 3, 4))
                        .ge(Order::getCreatedAt, start).le(Order::getCreatedAt, end));
                BigDecimal totalAmount = sumPayAmount(orderMapper.selectList(new LambdaQueryWrapper<Order>()
                        .eq(Order::getMerchantId, merchantId).eq(Order::getStatus, 4)
                        .ge(Order::getCreatedAt, start).le(Order::getCreatedAt, end)
                        .select(Order::getPayAmount)));
                stat.put("orderCount", orderCount);
                stat.put("totalAmount", totalAmount.setScale(2, RoundingMode.HALF_UP));
                stat.put("discountTotal", BigDecimal.ZERO);
            } else {
                // 满减/满赠：统计优惠券（同名）的使用情况作为近似指标
                long usedCount = userCouponMapper.selectCount(new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getStatus, 1));
                long totalClaimed = couponMap.values().stream()
                        .filter(c -> c.getMerchantId().equals(merchantId))
                        .mapToLong(c -> c.getTotal() != null ? c.getTotal() - (c.getRemain() != null ? c.getRemain() : 0) : 0)
                        .sum();
                BigDecimal discountTotal = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getStatus, 1))
                        .stream()
                        .map(uc -> {
                            Coupon c = couponMap.get(uc.getCouponId());
                            return c != null && c.getAmount() != null ? c.getAmount() : BigDecimal.ZERO;
                        })
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                stat.put("orderCount", usedCount);
                stat.put("totalClaimed", totalClaimed);
                stat.put("discountTotal", discountTotal.setScale(2, RoundingMode.HALF_UP));
            }
            result.add(stat);
        }
        return result;
    }

    private BigDecimal sumPayAmount(List<Order> orders) {
        return orders.stream().filter(o -> o.getPayAmount() != null)
                .map(Order::getPayAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
