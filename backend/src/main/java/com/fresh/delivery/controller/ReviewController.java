package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.entity.Review;
import com.fresh.delivery.entity.User;
import com.fresh.delivery.mapper.ReviewMapper;
import com.fresh.delivery.mapper.UserMapper;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewMapper reviewMapper;
    private final UserMapper   userMapper;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 提交评价
     * POST /api/reviews
     */
    @PostMapping
    public R<?> submit(@RequestBody Review review) {
        Long userId = currentUserId();
        review.setUserId(userId);
        review.setCreatedAt(LocalDateTime.now());
        review.setDeleted(0);

        // 重复评价检查：用 orderId + userId（不依赖 orderItemId）
        LambdaQueryWrapper<Review> dupCheck = new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, review.getOrderId())
                .eq(Review::getUserId, userId);
        if (review.getProductId() != null) {
            dupCheck.eq(Review::getProductId, review.getProductId());
        }
        if (reviewMapper.selectCount(dupCheck) > 0) return R.fail("已评价过该订单");

        reviewMapper.insert(review);
        return R.ok();
    }

    /**
     * 商品评价列表（用户侧/商品详情页）
     * GET /api/reviews/product/{productId}
     */
    @GetMapping("/product/{productId}")
    public R<?> productReviews(@PathVariable Long productId) {
        List<Review> reviews = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getProductId, productId)
                        .eq(Review::getDeleted, 0)
                        .orderByDesc(Review::getCreatedAt));

        // 批量查用户昵称和头像
        Set<Long> userIds = reviews.stream().map(Review::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> nicknameMap = new HashMap<>();
        Map<Long, String> avatarMap   = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectList(new LambdaQueryWrapper<User>().in(User::getId, userIds))
                    .forEach(u -> {
                        nicknameMap.put(u.getId(),
                                u.getNickname() != null && !u.getNickname().isEmpty()
                                        ? u.getNickname() : "用户" + u.getId());
                        avatarMap.put(u.getId(), u.getAvatar() != null ? u.getAvatar() : "");
                    });
        }

        List<Map<String, Object>> result = reviews.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",            r.getId());
            m.put("userId",        r.getUserId());
            boolean anon = r.getIsAnonymous() != null && r.getIsAnonymous() == 1;
            // 匿名评价展示"匿名用户"且不返回头像，否则返回真实昵称和头像
            m.put("nickname",      anon ? "匿名用户" : nicknameMap.getOrDefault(r.getUserId(), "用户" + r.getUserId()));
            m.put("avatar",        anon ? "" : avatarMap.getOrDefault(r.getUserId(), ""));
            m.put("isAnonymous",   r.getIsAnonymous());
            m.put("rating",        r.getRating());
            m.put("qualityRating", r.getQualityRating());
            m.put("speedRating",   r.getSpeedRating());
            m.put("serviceRating", r.getServiceRating());
            m.put("content",       r.getContent());
            m.put("images",        r.getImages());
            m.put("tags",          r.getTags());
            m.put("reply",         r.getReply());
            m.put("appendContent", r.getAppendContent());
            m.put("appendImages",  r.getAppendImages());
            m.put("appendAt",      r.getAppendAt());
            m.put("createdAt",     r.getCreatedAt());
            return m;
        }).collect(Collectors.toList());

        return R.ok(result);
    }

    /**
     * 订单评价（用户查看自己的评价）
     * GET /api/reviews/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public R<?> orderReviews(@PathVariable Long orderId) {
        return R.ok(reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, orderId)
                        .eq(Review::getDeleted, 0)));
    }

    /**
     * 商家查看评价列表（含用户昵称）
     * rating: 0=全部 5=好评(4-5星) 3=中评(3星) 1=差评(1-2星)
     */
    @GetMapping("/merchant")
    public R<?> merchantReviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "0") int rating) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getDeleted, 0)
                .orderByDesc(Review::getCreatedAt);
        // 评分区间筛选
        if (rating == 5)      wrapper.eq(Review::getRating, 5);                                      // 好评：5星
        else if (rating == 3) wrapper.ge(Review::getRating, 3).le(Review::getRating, 4);             // 中评：3-4星
        else if (rating == 1) wrapper.le(Review::getRating, 2);                                      // 差评：1-2星

        com.baomidou.mybatisplus.core.metadata.IPage<Review> pageResult =
                reviewMapper.selectPage(
                        new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size), wrapper);

        // 批量查用户昵称和头像
        List<Review> records = pageResult.getRecords();
        Set<Long> userIds = records.stream().map(Review::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> nicknameMap = new HashMap<>();
        Map<Long, String> avatarMap   = new HashMap<>();
        if (!userIds.isEmpty()) {
            userMapper.selectList(new LambdaQueryWrapper<User>().in(User::getId, userIds))
                    .forEach(u -> {
                        nicknameMap.put(u.getId(),
                                u.getNickname() != null && !u.getNickname().isEmpty() ? u.getNickname() : "用户" + u.getId());
                        avatarMap.put(u.getId(), u.getAvatar() != null ? u.getAvatar() : "");
                    });
        }

        // 构建返回结果，附加 nickname 和 avatar 字段
        List<Map<String, Object>> result = records.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id",            r.getId());
            m.put("orderId",       r.getOrderId());
            m.put("userId",        r.getUserId());
            boolean anon = r.getIsAnonymous() != null && r.getIsAnonymous() == 1;
            m.put("nickname",      anon ? "匿名用户" : nicknameMap.getOrDefault(r.getUserId(), "用户" + r.getUserId()));
            m.put("avatar",        anon ? "" : avatarMap.getOrDefault(r.getUserId(), ""));
            m.put("isAnonymous",   r.getIsAnonymous());
            m.put("rating",        r.getRating());
            m.put("content",       r.getContent());
            m.put("images",        r.getImages());
            m.put("tags",          r.getTags());
            m.put("reply",         r.getReply());
            m.put("appendContent",  r.getAppendContent());
            m.put("appendImages",   r.getAppendImages());
            m.put("appendAt",       r.getAppendAt());
            m.put("createdAt",      r.getCreatedAt());
            return m;
        }).collect(Collectors.toList());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("records", result);
        resp.put("total",   pageResult.getTotal());
        resp.put("pages",   pageResult.getPages());
        return R.ok(resp);
    }

    /**
     * 商家回复评价
     * POST /api/reviews/{id}/reply
     */
    @PostMapping("/{id}/reply")
    public R<?> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String replyContent = body.get("reply");
        if (replyContent == null || replyContent.trim().isEmpty()) return R.fail("回复内容不能为空");
        reviewMapper.update(null, new LambdaUpdateWrapper<Review>()
                .eq(Review::getId, id)
                .set(Review::getReply, replyContent.trim()));
        return R.ok();
    }

    /**
     * 当前用户已评价的订单ID列表（用于前端标记"已评价"）
     * GET /api/reviews/reviewed-orders
     */
    @GetMapping("/reviewed-orders")
    public R<?> reviewedOrders() {
        Long userId = currentUserId();
        List<Long> ids = reviewMapper.selectList(
                new LambdaQueryWrapper<Review>()
                        .select(Review::getOrderId)
                        .eq(Review::getUserId, userId)
                        .eq(Review::getDeleted, 0))
                .stream().map(Review::getOrderId).distinct().collect(Collectors.toList());
        return R.ok(ids);
    }

    /**
     * 追评
     * POST /api/reviews/{id}/append
     */
    @PostMapping("/{id}/append")
    public R<?> append(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Review review = reviewMapper.selectOne(new LambdaQueryWrapper<Review>()
                .eq(Review::getId, id).eq(Review::getUserId, currentUserId()));
        if (review == null) return R.fail("评价不存在");
        if (review.getAppendContent() != null || review.getAppendImages() != null) return R.fail("已追评，不可重复追评");
        reviewMapper.update(null, new LambdaUpdateWrapper<Review>()
                .eq(Review::getId, id)
                .set(Review::getAppendContent, body.get("content"))
                .set(Review::getAppendImages, body.get("images"))
                .set(Review::getAppendAt, LocalDateTime.now()));
        return R.ok();
    }
}
