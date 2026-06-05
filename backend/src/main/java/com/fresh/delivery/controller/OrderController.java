package com.fresh.delivery.controller;

import com.fresh.delivery.dto.OrderCreateDTO;
import com.fresh.delivery.service.OrderService;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public R<?> create(@RequestBody OrderCreateDTO dto) {
        try {
            return R.ok(orderService.createOrder(dto, currentUserId()));
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @GetMapping
    public R<?> list(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "10") int size,
                     @RequestParam(required = false) Integer status) {
        return R.ok(orderService.listUserOrders(currentUserId(), page, size, status));
    }

    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        try {
            return R.ok(orderService.getDetail(id));
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PostMapping("/{id}/pay")
    public R<?> pay(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            Integer payType = body.get("payType") != null ? (Integer) body.get("payType") : 1;
            orderService.pay(id, currentUserId(), payType);
            return R.ok(Map.of("message", "支付成功"));
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/cancel")
    public R<?> cancel(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            orderService.cancel(id, currentUserId(), body.get("reason"));
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/confirm")
    public R<?> confirm(@PathVariable Long id) {
        orderService.confirm(id, currentUserId());
        return R.ok();
    }

    @PostMapping("/{id}/refund")
    public R<?> applyRefund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            orderService.applyRefund(id, currentUserId(), body.get("reason"));
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PutMapping("/{id}/refund")
    public R<?> handleRefund(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        orderService.handleRefund(id, Boolean.TRUE.equals(body.get("approve")));
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        orderService.deleteOrder(id, currentUserId());
        return R.ok();
    }

    /** 用户轮询骑手位置和 ETA */
    @GetMapping("/{id}/eta")
    public R<?> eta(@PathVariable Long id) {
        try {
            return R.ok(orderService.getEta(id));
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }
}
