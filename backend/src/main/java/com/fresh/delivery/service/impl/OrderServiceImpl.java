package com.fresh.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fresh.delivery.dto.OrderCreateDTO;
import com.fresh.delivery.entity.*;
import com.fresh.delivery.mapper.*;
import com.fresh.delivery.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final CartMapper cartMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final DeliveryMapper deliveryMapper;
    private final RiderMapper riderMapper;
    private final ObjectMapper objectMapper;
    private final PromotionMapper promotionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(OrderCreateDTO dto, Long userId) {
        Address address = addressMapper.selectById(dto.getAddressId());
        if (address == null) throw new RuntimeException("收货地址不存在");

        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        if (dto.getItems() != null && !dto.getItems().isEmpty()) {
            for (OrderCreateDTO.OrderItemDTO itemDTO : dto.getItems()) {
                Product p = productMapper.selectById(itemDTO.getProductId());
                if (p == null || p.getStatus() == 0) throw new RuntimeException("商品不存在");
                if (p.getStock() < itemDTO.getQuantity()) throw new RuntimeException("商品[" + p.getName() + "]库存不足");
                OrderItem item = buildOrderItem(p, itemDTO.getQuantity());
                items.add(item);
                totalAmount = totalAmount.add(item.getSubtotal());
            }
        } else if (dto.getCartIds() != null && !dto.getCartIds().isEmpty()) {
            for (Long cartId : dto.getCartIds()) {
                Cart cart = cartMapper.selectById(cartId);
                if (cart == null || !cart.getUserId().equals(userId)) continue;
                Product p = productMapper.selectById(cart.getProductId());
                if (p == null || p.getStatus() == 0) throw new RuntimeException("商品不存在");
                if (p.getStock() < cart.getQuantity()) throw new RuntimeException("商品[" + p.getName() + "]库存不足");
                OrderItem item = buildOrderItem(p, cart.getQuantity());
                items.add(item);
                totalAmount = totalAmount.add(item.getSubtotal());
            }
        }

        if (items.isEmpty()) throw new RuntimeException("订单商品不能为空");

        Product firstProd = productMapper.selectById(items.get(0).getProductId());
        Long merchantId = (firstProd != null && firstProd.getMerchantId() != null) ? firstProd.getMerchantId() : 1L;

        // 第一步：计算促销折扣
        BigDecimal promoDiscount = BigDecimal.ZERO;
        Long promotionId = dto.getPromotionId();
        if (promotionId != null) {
            Promotion promo = promotionMapper.selectOne(new LambdaQueryWrapper<Promotion>()
                    .eq(Promotion::getId, promotionId)
                    .eq(Promotion::getMerchantId, merchantId)
                    .eq(Promotion::getStatus, 1));
            if (promo != null) {
                LocalDateTime now = LocalDateTime.now();
                boolean inTime = !now.isBefore(promo.getStartTime()) && !now.isAfter(promo.getEndTime());
                if (inTime) {
                    if (promo.getType() == 1) {
                        // 限时折扣：折扣额 = 原价 × (1 - 折扣率)
                        promoDiscount = totalAmount.subtract(totalAmount.multiply(promo.getDiscount()));
                    } else if (promo.getType() == 2 && promo.getMinAmount() != null
                            && totalAmount.compareTo(promo.getMinAmount()) >= 0) {
                        // 满减
                        promoDiscount = promo.getReduceAmount() != null ? promo.getReduceAmount() : BigDecimal.ZERO;
                    }
                    // type=3 满赠：不抵金额
                }
            }
        }

        // 第二步：计算优惠券折扣（门槛检查用"促销折后价"，实现叠加语义）
        BigDecimal couponDiscount = BigDecimal.ZERO;
        Long couponId = dto.getCouponId();
        if (couponId != null) {
            UserCoupon uc = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                    .eq(UserCoupon::getId, couponId).eq(UserCoupon::getUserId, userId).eq(UserCoupon::getStatus, 0));
            if (uc != null) {
                Coupon coupon = couponMapper.selectById(uc.getCouponId());
                if (coupon != null) {
                    // 用促销折后价判断是否达到优惠券门槛
                    BigDecimal priceAfterPromo = totalAmount.subtract(promoDiscount);
                    if (priceAfterPromo.compareTo(coupon.getMinAmount()) >= 0) {
                        // 折后价满足门槛 → 叠加
                        couponDiscount = coupon.getType() == 1
                                ? coupon.getAmount()
                                : priceAfterPromo.subtract(priceAfterPromo.multiply(coupon.getDiscount().divide(BigDecimal.TEN)));
                    } else if (totalAmount.compareTo(coupon.getMinAmount()) >= 0) {
                        // 原价满足门槛但折后价不满足 → 取促销与优惠券中较大的那个
                        BigDecimal couponDiscountOnOriginal = coupon.getType() == 1
                                ? coupon.getAmount()
                                : totalAmount.subtract(totalAmount.multiply(coupon.getDiscount().divide(BigDecimal.TEN)));
                        if (couponDiscountOnOriginal.compareTo(promoDiscount) > 0) {
                            couponDiscount = couponDiscountOnOriginal;
                            promoDiscount = BigDecimal.ZERO; // 取优惠券，放弃促销
                        } else {
                            couponId = null; // 取促销，放弃优惠券
                        }
                    }
                }
            }
        }

        // 最终折扣 = 促销折扣 + 优惠券折扣（叠加或二选一）
        BigDecimal discountAmount = promoDiscount.add(couponDiscount);

        BigDecimal deliveryFee = totalAmount.compareTo(new BigDecimal("30")) >= 0 ? BigDecimal.ZERO : new BigDecimal("3");
        BigDecimal payAmount = totalAmount.subtract(discountAmount).add(deliveryFee);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) payAmount = BigDecimal.ZERO;

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setAddressId(dto.getAddressId());
        try { order.setAddressInfo(objectMapper.writeValueAsString(address)); } catch (Exception e) { order.setAddressInfo("{}"); }
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setDeliveryFee(deliveryFee);
        order.setPayAmount(payAmount);
        order.setCouponId(couponId);
        order.setDeliveryTime(dto.getDeliveryTime());
        order.setRemark(dto.getRemark());
        order.setStatus(0);
        orderMapper.insert(order);

        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
            Product p = productMapper.selectById(item.getProductId());
            int newStock = p.getStock() - item.getQuantity();
            InventoryLog log = new InventoryLog();
            log.setProductId(p.getId()); log.setChange(-item.getQuantity());
            log.setBeforeQty(p.getStock()); log.setAfterQty(newStock);
            log.setType("order"); log.setRemark("订单号: " + order.getOrderNo());
            inventoryLogMapper.insert(log);
            productMapper.update(null, new LambdaUpdateWrapper<Product>()
                    .eq(Product::getId, p.getId())
                    .set(Product::getStock, newStock)
                    .set(Product::getSales, p.getSales() + item.getQuantity()));
        }

        if (dto.getCartIds() != null && !dto.getCartIds().isEmpty())
            cartMapper.deleteByIds(dto.getCartIds());

        if (couponId != null) {
            userCouponMapper.update(null, new LambdaUpdateWrapper<UserCoupon>()
                    .eq(UserCoupon::getId, couponId)
                    .set(UserCoupon::getStatus, 1)
                    .set(UserCoupon::getUsedAt, LocalDateTime.now())
                    .set(UserCoupon::getOrderId, order.getId()));
        }

        return Map.of("orderId", order.getId(), "orderNo", order.getOrderNo(), "payAmount", payAmount);
    }

    @Override
    public Map<String, Object> listUserOrders(Long userId, int page, int size, Integer status) {
        Page<Order> orders = orderMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Order>()
                        .eq(Order::getUserId, userId)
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
        return Map.of("records", result, "total", orders.getTotal(), "pages", orders.getPages());
    }

    @Override
    public Map<String, Object> getDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        Delivery delivery = deliveryMapper.selectOne(
                new LambdaQueryWrapper<Delivery>().eq(Delivery::getOrderId, orderId).last("LIMIT 1"));
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        if (delivery != null) {
            Map<String, Object> dInfo = new HashMap<>();
            dInfo.put("pickupPhoto", delivery.getPickupPhoto());
            dInfo.put("deliverPhoto", delivery.getPhoto());
            dInfo.put("pickupTime", delivery.getPickupTime());
            dInfo.put("deliverTime", delivery.getDeliverTime());
            result.put("delivery", dInfo);
            if (delivery.getRiderId() != null) {
                Rider rider = riderMapper.selectById(delivery.getRiderId());
                if (rider != null) {
                    Map<String, Object> rInfo = new HashMap<>();
                    rInfo.put("id", rider.getId()); rInfo.put("name", rider.getName());
                    rInfo.put("phone", rider.getPhone()); rInfo.put("avatar", rider.getAvatar());
                    rInfo.put("totalDelivery", rider.getTotalDelivery());
                    result.put("rider", rInfo);
                }
            }
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pay(Long orderId, Long userId, Integer payType) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getUserId, userId));
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 0) throw new RuntimeException("订单状态异常");
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId)
                .set(Order::getStatus, 1)
                .set(Order::getPayType, payType != null ? payType : 1)
                .set(Order::getPayTime, LocalDateTime.now()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long orderId, Long userId, String reason) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getUserId, userId));
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() > 2) throw new RuntimeException("当前状态不可取消");
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).set(Order::getStatus, 5).set(Order::getCancelReason, reason));
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null) {
                InventoryLog log = new InventoryLog();
                log.setProductId(p.getId()); log.setChange(item.getQuantity());
                log.setBeforeQty(p.getStock()); log.setAfterQty(p.getStock() + item.getQuantity());
                log.setType("cancel"); log.setRemark("取消订单: " + order.getOrderNo());
                inventoryLogMapper.insert(log);
                productMapper.update(null, new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, p.getId()).set(Product::getStock, p.getStock() + item.getQuantity()));
            }
        }
    }

    @Override
    public void confirm(Long orderId, Long userId) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getUserId, userId).eq(Order::getStatus, 3)
                .set(Order::getStatus, 4).set(Order::getFinishTime, LocalDateTime.now()));
    }

    @Override
    public void applyRefund(Long orderId, Long userId, String reason) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getUserId, userId));
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 4) throw new RuntimeException("只有已完成的订单才能申请退款");
        if (order.getRefundStatus() != null && order.getRefundStatus() > 0) throw new RuntimeException("已提交过退款申请");
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).set(Order::getRefundStatus, 1).set(Order::getRefundReason, reason));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleRefund(Long orderId, boolean approve) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, orderId).set(Order::getRefundStatus, approve ? 2 : 3));

        if (approve) {
            // 退款通过：回滚库存
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
            Order order = orderMapper.selectById(orderId);
            for (OrderItem item : items) {
                Product p = productMapper.selectById(item.getProductId());
                if (p == null) continue;
                int restored = p.getStock() + item.getQuantity();
                productMapper.update(null, new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, p.getId())
                        .set(Product::getStock, restored)
                        .set(Product::getSales, Math.max(0, p.getSales() - item.getQuantity())));
                InventoryLog log = new InventoryLog();
                log.setProductId(p.getId());
                log.setChange(item.getQuantity());
                log.setBeforeQty(p.getStock());
                log.setAfterQty(restored);
                log.setType("refund");
                log.setRemark("退款回滚，订单号: " + (order != null ? order.getOrderNo() : orderId));
                inventoryLogMapper.insert(log);
            }
        }
    }

    @Override
    public void deleteOrder(Long orderId, Long userId) {
        orderMapper.delete(new LambdaQueryWrapper<Order>()
                .eq(Order::getId, orderId).eq(Order::getUserId, userId)
                .in(Order::getStatus, Arrays.asList(4, 5)));
    }

    @Override
    public java.util.Map<String, Object> getEta(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("status",          order.getStatus());
        result.put("riderLat",        order.getRiderLat());
        result.put("riderLng",        order.getRiderLng());
        result.put("riderEtaMinutes", order.getRiderEtaMinutes());
        result.put("riderEtaUpdated", order.getRiderEtaUpdated() != null
                ? order.getRiderEtaUpdated().toString() : null);
        return result;
    }

    private OrderItem buildOrderItem(Product p, int qty) {
        OrderItem item = new OrderItem();
        item.setProductId(p.getId()); item.setProductName(p.getName());
        item.setProductImage(p.getImage()); item.setSpec(p.getSpec());
        item.setPrice(p.getPrice()); item.setQuantity(qty);
        item.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(qty)));
        return item;
    }

    private String generateOrderNo() {
        return DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
