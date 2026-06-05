package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.delivery.entity.Coupon;
import com.fresh.delivery.entity.UserCoupon;
import com.fresh.delivery.mapper.CouponMapper;
import com.fresh.delivery.mapper.UserCouponMapper;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** 我的优惠券 */
    @GetMapping
    public R<?> myCoupons(@RequestParam(required = false) Integer status) {
        Long userId = currentUserId();
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(status != null, UserCoupon::getStatus, status)
                .orderByDesc(UserCoupon::getCreatedAt);
        List<UserCoupon> userCoupons = userCouponMapper.selectList(wrapper);
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon uc : userCoupons) {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null) continue;
            Map<String, Object> map = new HashMap<>();
            map.put("userCouponId", uc.getId());
            map.put("coupon", coupon);
            map.put("status", uc.getStatus());
            map.put("usedAt", uc.getUsedAt());
            result.add(map);
        }
        return R.ok(result);
    }

    /** 可领取的优惠券列表 */
    @GetMapping("/available")
    public R<?> available() {
        List<Coupon> coupons = couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>()
                        .eq(Coupon::getStatus, 1)
                        .gt(Coupon::getRemain, 0)
                        .le(Coupon::getStartTime, LocalDateTime.now())
                        .ge(Coupon::getEndTime, LocalDateTime.now()));
        return R.ok(coupons);
    }

    /** 领取优惠券 */
    @PostMapping("/{couponId}/claim")
    public R<?> claim(@PathVariable Long couponId) {
        Long userId = currentUserId();
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() == 0) return R.fail("优惠券不存在");
        if (coupon.getRemain() <= 0) return R.fail("优惠券已领完");
        if (LocalDateTime.now().isAfter(coupon.getEndTime())) return R.fail("优惠券已过期");

        Long alreadyClaimed = userCouponMapper.selectCount(
                new LambdaQueryWrapper<UserCoupon>()
                        .eq(UserCoupon::getUserId, userId)
                        .eq(UserCoupon::getCouponId, couponId));
        if (alreadyClaimed > 0) return R.fail("您已领取过该优惠券");

        UserCoupon uc = new UserCoupon();
        uc.setUserId(userId);
        uc.setCouponId(couponId);
        uc.setStatus(0);
        userCouponMapper.insert(uc);

        coupon.setRemain(coupon.getRemain() - 1);
        couponMapper.updateById(coupon);
        return R.ok();
    }
}
