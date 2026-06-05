package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.delivery.entity.Favorite;
import com.fresh.delivery.entity.Product;
import com.fresh.delivery.mapper.FavoriteMapper;
import com.fresh.delivery.mapper.ProductMapper;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping
    public R<?> list() {
        Long userId = currentUserId();
        List<Favorite> favs = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId)
                        .orderByDesc(Favorite::getCreatedAt));
        List<Map<String, Object>> result = new ArrayList<>();
        for (Favorite fav : favs) {
            Product p = productMapper.selectById(fav.getProductId());
            if (p == null) continue;
            Map<String, Object> map = new HashMap<>();
            map.put("favId", fav.getId());
            map.put("product", p);
            result.add(map);
        }
        return R.ok(result);
    }

    @PostMapping("/{productId}")
    public R<?> toggle(@PathVariable Long productId) {
        Long userId = currentUserId();
        Favorite fav = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, productId));
        if (fav != null) {
            favoriteMapper.deleteById(fav.getId());
            return R.ok(Map.of("favorited", false));
        } else {
            Favorite newFav = new Favorite();
            newFav.setUserId(userId);
            newFav.setProductId(productId);
            favoriteMapper.insert(newFav);
            return R.ok(Map.of("favorited", true));
        }
    }

    @GetMapping("/{productId}/check")
    public R<?> check(@PathVariable Long productId) {
        Long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, currentUserId()).eq(Favorite::getProductId, productId));
        return R.ok(Map.of("favorited", count > 0));
    }
}
