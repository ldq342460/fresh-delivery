package com.fresh.delivery.service;

import com.fresh.delivery.dto.OrderCreateDTO;

import java.util.Map;

public interface OrderService {

    /** 创建订单（含库存扣减、优惠券核销，事务保证） */
    Map<String, Object> createOrder(OrderCreateDTO dto, Long userId);

    /** 用户订单列表 */
    Map<String, Object> listUserOrders(Long userId, int page, int size, Integer status);

    /** 订单详情（含商品、配送信息、骑手信息） */
    Map<String, Object> getDetail(Long orderId);

    /** 模拟支付 */
    void pay(Long orderId, Long userId, Integer payType);

    /** 取消订单（含库存回滚） */
    void cancel(Long orderId, Long userId, String reason);

    /** 确认收货 */
    void confirm(Long orderId, Long userId);

    /** 申请退款 */
    void applyRefund(Long orderId, Long userId, String reason);

    /** 商家处理退款 */
    void handleRefund(Long orderId, boolean approve);

    /** 删除订单 */
    void deleteOrder(Long orderId, Long userId);

    /** 用户查询骑手实时位置和 ETA */
    Map<String, Object> getEta(Long orderId);
}
