package com.fresh.delivery.controller;

import com.fresh.delivery.service.ProductService;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public R<?> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "sales") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        return R.ok(productService.listPublic(page, size, categoryId, keyword, sortBy, sortOrder));
    }

    @GetMapping("/hot")
    public R<?> hot() {
        return R.ok(productService.hotProducts());
    }

    @GetMapping("/new")
    public R<?> newProducts() {
        return R.ok(productService.newProducts());
    }

    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        try {
            return R.ok(productService.getDetail(id));
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @GetMapping("/search")
    public R<?> search(@RequestParam String keyword,
                       @RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) Long categoryId) {
        return R.ok(productService.search(keyword, page, size, categoryId));
    }

    @GetMapping("/compare")
    public R<?> compare(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long excludeMerchantId,
            @RequestParam(required = false) Long categoryId) {
        return R.ok(productService.compare(keyword, excludeMerchantId, categoryId));
    }
}
