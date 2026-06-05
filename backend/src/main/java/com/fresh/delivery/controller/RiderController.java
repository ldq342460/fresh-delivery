package com.fresh.delivery.controller;

import com.fresh.delivery.entity.Order;
import com.fresh.delivery.mapper.OrderMapper;
import com.fresh.delivery.service.RiderService;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

import java.util.Map;

@RestController
@RequestMapping("/api/rider")
@RequiredArgsConstructor
public class RiderController {

    private final RiderService riderService;
    private final OrderMapper orderMapper;

    private Long currentRiderId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/info")
    public R<?> info() {
        return R.ok(riderService.getInfo(currentRiderId()));
    }

    @PutMapping("/info")
    public R<?> updateInfo(@RequestBody Map<String, String> body) {
        riderService.updateInfo(currentRiderId(), body);
        return R.ok();
    }

    @PutMapping("/toggle-online")
    public R<?> toggleOnline() {
        return R.ok(riderService.toggleOnline(currentRiderId()));
    }

    @GetMapping("/orders/available")
    public R<?> availableOrders() {
        return R.ok(riderService.availableOrders());
    }

    @GetMapping("/orders")
    public R<?> myOrders(@RequestParam(required = false) Integer status) {
        return R.ok(riderService.myOrders(currentRiderId(), status));
    }

    @GetMapping("/orders/{id}")
    public R<?> orderDetail(@PathVariable Long id) {
        try {
            return R.ok(riderService.orderDetail(id, currentRiderId()));
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PostMapping("/orders/{id}/grab")
    public R<?> grabOrder(@PathVariable Long id) {
        try {
            riderService.grabOrder(id, currentRiderId());
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @DeleteMapping("/orders/{id}/drop")
    public R<?> dropOrder(@PathVariable Long id) {
        try {
            riderService.dropOrder(id, currentRiderId());
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    /**
     * 确认取货（支持拍照上传）
     * Body: { "pickupPhoto": "https://..." }  （可选）
     */
    @PutMapping("/orders/{id}/pickup")
    public R<?> pickup(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String pickupPhoto = body != null ? body.get("pickupPhoto") : null;
        riderService.pickup(id, currentRiderId(), pickupPhoto);
        return R.ok();
    }

    @PutMapping("/orders/{id}/deliver")
    public R<?> deliver(@PathVariable Long id, @RequestBody Map<String, String> body) {
        riderService.deliver(id, currentRiderId(), body.get("photo"));
        return R.ok();
    }

    @PutMapping("/orders/{id}/exception")
    public R<?> exception(@PathVariable Long id, @RequestBody Map<String, String> body) {
        riderService.exception(id, currentRiderId(), body.get("remark"));
        return R.ok();
    }

    /**
     * 骑手上报实时位置，后端计算 ETA 并存入订单
     * Body: { "lat": 23.1, "lng": 113.2, "destLat": 23.2, "destLng": 113.3 }
     */
    @PostMapping("/orders/{id}/location")
    public R<?> reportLocation(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Order order = orderMapper.selectById(id);
        if (order == null || !currentRiderId().equals(order.getRiderId())) {
            return R.fail("无权操作");
        }
        double lat     = ((Number) body.get("lat")).doubleValue();
        double lng     = ((Number) body.get("lng")).doubleValue();
        double destLat = ((Number) body.get("destLat")).doubleValue();
        double destLng = ((Number) body.get("destLng")).doubleValue();

        // 用 Haversine 计算直线距离（km），按均速 25 km/h 估算 ETA
        double R2 = 6371.0;
        double dLat = Math.toRadians(destLat - lat);
        double dLng = Math.toRadians(destLng - lng);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat)) * Math.cos(Math.toRadians(destLat))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double distKm = R2 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        int etaMins = (int) Math.ceil(distKm / 25.0 * 60);

        Order update = new Order();
        update.setId(id);
        update.setRiderLat(lat);
        update.setRiderLng(lng);
        update.setRiderEtaMinutes(etaMins);
        update.setRiderEtaUpdated(LocalDateTime.now());
        orderMapper.updateById(update);

        return R.ok(java.util.Map.of("etaMinutes", etaMins, "distKm", Math.round(distKm * 10) / 10.0));
    }

    @GetMapping("/statistics")
    public R<?> statistics() {
        return R.ok(riderService.statistics(currentRiderId()));
    }
}
