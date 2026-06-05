package com.fresh.delivery.service;

import com.fresh.delivery.entity.Coupon;
import com.fresh.delivery.entity.Merchant;
import com.fresh.delivery.entity.Promotion;

import java.util.List;
import java.util.Map;

public interface MerchantService {

    // ── 店铺 ──────────────────────────────────────────────────────────────────
    Merchant getInfo(Long merchantId);
    void updateInfo(Long merchantId, Merchant merchant);
    void changePassword(Long merchantId, String oldPwd, String newPwd);
    Map<String, Object> toggleOpen(Long merchantId);
    Map<String, Object> dashboard(Long merchantId);

    // ── 订单 ──────────────────────────────────────────────────────────────────
    Map<String, Object> orderList(Long merchantId, int page, int size, Integer status);
    void acceptOrder(Long orderId, Long merchantId);
    void packOrder(Long orderId, Long merchantId);
    void dispatchOrder(Long orderId, Long merchantId);
    void rejectOrder(Long orderId, Long merchantId, String reason);

    // ── 优惠券 ────────────────────────────────────────────────────────────────
    List<Coupon> couponList(Long merchantId);
    Coupon createCoupon(Coupon coupon, Long merchantId);
    void updateCouponStatus(Long couponId, Integer status, Long merchantId);

    // ── 促销活动 ──────────────────────────────────────────────────────────────
    List<Promotion> promotionList(Long merchantId);
    Promotion addPromotion(Promotion promotion, Long merchantId);
    void updatePromotion(Long id, Promotion promotion, Long merchantId);
    void togglePromotion(Long id, Integer status, Long merchantId);
    void deletePromotion(Long id, Long merchantId);

    /** 促销活动效果统计：每个活动关联的订单数、优惠总额、使用优惠券数 */
    List<Map<String, Object>> promotionStats(Long merchantId);
}
