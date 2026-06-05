package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fresh.delivery.entity.Cart;
import com.fresh.delivery.entity.Product;
import com.fresh.delivery.mapper.CartMapper;
import com.fresh.delivery.mapper.ProductMapper;
import com.fresh.delivery.util.R;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** 获取购物车（含商品信息） */
    @GetMapping
    public R<?> list() {
        Long userId = currentUserId();
        List<Cart> carts = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        List<Map<String, Object>> result = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Cart cart : carts) {
            Product p = productMapper.selectById(cart.getProductId());
            if (p == null || p.getStatus() == 0) continue;
            Map<String, Object> item = new HashMap<>();
            item.put("id", cart.getId());
            item.put("productId", p.getId());
            item.put("merchantId", p.getMerchantId());
            item.put("name", p.getName());
            item.put("image", p.getImage());
            item.put("spec", p.getSpec());
            item.put("price", p.getPrice());
            item.put("quantity", cart.getQuantity());
            item.put("selected", cart.getSelected());
            item.put("stock", p.getStock());
            BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()));
            item.put("subtotal", subtotal);
            if (cart.getSelected() == 1) total = total.add(subtotal);
            result.add(item);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("list", result);
        res.put("total", total);
        res.put("count", result.size());
        return R.ok(res);
    }

    /** 添加商品到购物车 */
    @PostMapping
    public R<?> add(@RequestBody CartRequest req) {
        Long userId = currentUserId();
        Product product = productMapper.selectById(req.getProductId());
        if (product == null || product.getStatus() == 0) return R.fail("商品不存在");
        if (product.getStock() <= 0) return R.fail("商品库存不足");

        Cart exists = cartMapper.selectOne(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, req.getProductId()));
        if (exists != null) {
            int newQty = exists.getQuantity() + (req.getQuantity() != null ? req.getQuantity() : 1);
            if (newQty > product.getStock()) return R.fail("超出库存上限");
            cartMapper.update(null, new LambdaUpdateWrapper<Cart>()
                    .eq(Cart::getId, exists.getId())
                    .set(Cart::getQuantity, newQty));
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(req.getProductId());
            cart.setQuantity(req.getQuantity() != null ? req.getQuantity() : 1);
            cart.setSelected(1);
            cartMapper.insert(cart);
        }
        return R.ok();
    }

    /** 修改数量 */
    @PutMapping("/{id}")
    public R<?> update(@PathVariable Long id, @RequestBody CartRequest req) {
        cartMapper.update(null, new LambdaUpdateWrapper<Cart>()
                .eq(Cart::getId, id)
                .eq(Cart::getUserId, currentUserId())
                .set(req.getQuantity() != null, Cart::getQuantity, req.getQuantity())
                .set(req.getSelected() != null, Cart::getSelected, req.getSelected()));
        return R.ok();
    }

    /** 删除购物车项 */
    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        cartMapper.delete(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getId, id)
                .eq(Cart::getUserId, currentUserId()));
        return R.ok();
    }

    /** 清空购物车 */
    @DeleteMapping("/clear")
    public R<?> clear() {
        cartMapper.delete(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, currentUserId()));
        return R.ok();
    }

    /** 获取购物车数量 */
    @GetMapping("/count")
    public R<?> count() {
        Long count = cartMapper.selectCount(
                new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, currentUserId()));
        return R.ok(count);
    }

    @Data
    static class CartRequest {
        private Long productId;
        private Integer quantity;
        private Integer selected;
    }
}
