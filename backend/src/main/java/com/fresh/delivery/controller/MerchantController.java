package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fresh.delivery.annotation.RecordLog;
import com.fresh.delivery.entity.*;
import com.fresh.delivery.mapper.*;
import com.fresh.delivery.service.MerchantService;
import com.fresh.delivery.service.OrderService;
import com.fresh.delivery.service.ProductService;
import com.fresh.delivery.util.R;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;
    private final ProductService productService;
    private final OrderService orderService;
    private final ProductMapper productMapper;
    private final MerchantMapper merchantMapper;
    private final RiderMapper riderMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final AddressMapper addressMapper;
    private final PromotionMapper promotionMapper;

    private Long currentMerchantId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    // ==================== 鍏紑鎺ュ彛 ====================

    @GetMapping("/open-list")
    public R<?> openList() {
        List<Merchant> list = merchantMapper.selectList(
                new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getStatus, 1).eq(Merchant::getIsOpen, 1)
                        .select(Merchant::getId, Merchant::getName, Merchant::getLogo,
                                Merchant::getDescription, Merchant::getNotice, Merchant::getIsOpen,
                                Merchant::getTotalOrders, Merchant::getTotalSales));
        list.forEach(m -> m.setPassword(null));
        return R.ok(list);
    }

    @GetMapping("/all")
    public R<?> allMerchants() {
        List<Merchant> list = merchantMapper.selectList(
                new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getStatus, 1)
                        .select(Merchant::getId, Merchant::getName, Merchant::getLogo,
                                Merchant::getDescription, Merchant::getIsOpen, Merchant::getTotalOrders));
        list.forEach(m -> m.setPassword(null));
        return R.ok(list);
    }

    /** 公开：按ID查单个商户基础信息 */
    @GetMapping("/{merchantId}/info")
    public R<?> merchantInfo(@PathVariable Long merchantId) {
        Merchant m = merchantMapper.selectOne(
                new LambdaQueryWrapper<Merchant>()
                        .eq(Merchant::getId, merchantId)
                        .eq(Merchant::getStatus, 1)
                        .select(Merchant::getId, Merchant::getName, Merchant::getLogo,
                                Merchant::getDescription, Merchant::getNotice,
                                Merchant::getIsOpen, Merchant::getTotalOrders, Merchant::getTotalSales));
        if (m == null) return R.fail("商户不存在");
        m.setPassword(null);
        return R.ok(m);
    }

    @GetMapping("/{merchantId}/products")
    public R<?> merchantProducts(@PathVariable Long merchantId,
                                  @RequestParam(defaultValue = "1") int page,
                                  @RequestParam(defaultValue = "20") int size,
                                  @RequestParam(required = false) Long categoryId) {
        // 不传 status，返回该商户全部商品（含下架），前端显示对应状态蒙层
        return R.ok(productService.merchantList(merchantId, page, size, categoryId, null, null));
    }

    @GetMapping("/{merchantId}/promotions")
    public R<?> merchantPromotions(@PathVariable Long merchantId) {
        LocalDateTime now = LocalDateTime.now();
        List<Promotion> list = promotionMapper.selectList(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getMerchantId, merchantId)
                .eq(Promotion::getStatus, 1)
                .le(Promotion::getStartTime, now)
                .ge(Promotion::getEndTime, now));
        return R.ok(list);
    }

    // ==================== 店铺管理 ====================

    @GetMapping("/info")
    public R<?> info() {
        return R.ok(merchantService.getInfo(currentMerchantId()));
    }

    @PutMapping("/info")
    public R<?> updateInfo(@RequestBody Merchant merchant) {
        merchantService.updateInfo(currentMerchantId(), merchant);
        return R.ok();
    }

    @PutMapping("/password")
    public R<?> changePassword(@RequestBody Map<String, String> body) {
        try {
            merchantService.changePassword(currentMerchantId(), body.get("oldPassword"), body.get("newPassword"));
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PutMapping("/toggle-open")
    public R<?> toggleOpen() {
        return R.ok(merchantService.toggleOpen(currentMerchantId()));
    }

    @GetMapping("/dashboard")
    public R<?> dashboard() {
        return R.ok(merchantService.dashboard(currentMerchantId()));
    }

    // ==================== 商品管理 ====================

    @GetMapping("/products")
    public R<?> products(@RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "10") int size,
                         @RequestParam(required = false) Long categoryId,
                         @RequestParam(required = false) Integer status,
                         @RequestParam(required = false) String keyword) {
        return R.ok(productService.merchantList(currentMerchantId(), page, size, categoryId, status, keyword));
    }

    @RecordLog(module = "商品管理", action = "CREATE", desc = "新增商品")
    @PostMapping("/products")
    public R<?> addProduct(@RequestBody Product product) {
        return R.ok(productService.addProduct(product, currentMerchantId()));
    }

    @PutMapping("/products/{id}")
    public R<?> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        productService.updateProduct(id, product, currentMerchantId());
        return R.ok();
    }

    @RecordLog(module = "商品管理", action = "DELETE", desc = "删除商品")
    @DeleteMapping("/products/{id}")
    public R<?> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id, currentMerchantId());
        return R.ok();
    }

    @PutMapping("/products/{id}/status")
    public R<?> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        productService.updateStatus(id, body.get("status"), currentMerchantId());
        return R.ok();
    }

    @PutMapping("/products/{id}/stock")
    public R<?> updateStock(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            int newStock = Integer.parseInt(body.get("stock").toString());
            String remark = (String) body.getOrDefault("remark", "手动调整");
            String stockDateStr = (String) body.getOrDefault("stockDate", null);
            productService.updateStock(id, newStock, remark, currentMerchantId());
            // 如果前端传了入库日期，同步更新商品的入库日期
            if (stockDateStr != null && !stockDateStr.isEmpty()) {
                LocalDate stockDate = LocalDate.parse(stockDateStr);
                Product p = new Product();
                p.setId(id);
                p.setStockDate(stockDate);
                productMapper.updateById(p);
            }
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @GetMapping("/products/low-stock")
    public R<?> lowStock() {
        return R.ok(productService.lowStockList(currentMerchantId()));
    }

    @GetMapping("/products/{id}/inventory-logs")
    public R<?> inventoryLogs(@PathVariable Long id) {
        return R.ok(productService.inventoryLogs(id));
    }

    // ── 批量导入/导出 ──────────────────────────────────────────────────────────

    /**
     * 导出商品为 CSV 文件
     * GET /api/merchant/products/export
     */
    @GetMapping("/products/export")
    public R<?> exportProducts() {
        String csv = productService.exportCsv(currentMerchantId());
        return R.ok(csv);
    }

    /**
     * 批量导入商品JSON 数组
     * POST /api/merchant/products/import
     */
    @RecordLog(module = "商品管理", action = "CREATE", desc = "批量导入商品(JSON)")
    @PostMapping("/products/import")
    public R<?> importProducts(@RequestBody List<Map<String, Object>> rows) {
        return R.ok(productService.importFromJson(rows, currentMerchantId()));
    }

    /**
     * 导出商品为 Excel(.xlsx)，浏览器直接下载
     * GET /api/merchant/products/export-excel
     */
    @GetMapping("/products/export-excel")
    public void exportProductsExcel(HttpServletResponse response) {
        try {
            String fileName = URLEncoder.encode("商品列表", StandardCharsets.UTF_8).replace("+", "%20");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
            productService.exportExcel(currentMerchantId(), response.getOutputStream());
            response.getOutputStream().flush();
        } catch (Exception e) {
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(500);
            try { response.getWriter().write("{\"code\":500,\"msg\":\"导出失败:" + e.getMessage() + "\"}"); }
            catch (Exception ignored) {}
        }
    }

    /**
     * 导出商品为 Excel，返回 Base64 字符串（供微信小程序使用）
     * GET /api/merchant/products/export-excel-base64
     */
    @GetMapping("/products/export-excel-base64")
    public R<?> exportProductsExcelBase64() {
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            productService.exportExcel(currentMerchantId(), baos);
            String base64 = java.util.Base64.getEncoder().encodeToString(baos.toByteArray());
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("base64", base64);
            result.put("fileName", "商品列表.xlsx");
            return R.ok(result);
        } catch (Exception e) {
            return R.fail("导出失败：" + e.getMessage());
        }
    }

    /**
     * 上传 Excel 批量导入商品
     * POST /api/merchant/products/import-excel
     */
    @RecordLog(module = "商品管理", action = "CREATE", desc = "批量导入商品(Excel)")
    @PostMapping("/products/import-excel")
    public R<?> importProductsExcel(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return R.fail("文件不能为空");
        try {
            return R.ok(productService.importFromExcel(file.getInputStream(), currentMerchantId()));
        } catch (Exception e) {
            return R.fail("解析失败：" + e.getMessage());
        }
    }

    // ==================== 订单管理 ====================

    @GetMapping("/orders")
    public R<?> orders(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) Integer status) {
        return R.ok(merchantService.orderList(currentMerchantId(), page, size, status));
    }

    @PutMapping("/orders/{id}/accept")
    public R<?> acceptOrder(@PathVariable Long id) {
        merchantService.acceptOrder(id, currentMerchantId());
        return R.ok();
    }

    @PutMapping("/orders/{id}/pack")
    public R<?> packOrder(@PathVariable Long id) {
        try {
            merchantService.packOrder(id, currentMerchantId());
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PutMapping("/orders/{id}/dispatch")
    public R<?> dispatch(@PathVariable Long id) {
        try {
            merchantService.dispatchOrder(id, currentMerchantId());
            return R.ok();
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        }
    }

    @PutMapping("/orders/{id}/reject")
    public R<?> rejectOrder(@PathVariable Long id, @RequestBody Map<String, String> body) {
        merchantService.rejectOrder(id, currentMerchantId(), body.get("reason"));
        return R.ok();
    }

    @GetMapping("/orders/{id}")
    public R<?> orderDetail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) return R.fail("订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));

        // 查收货地址详情
        Map<String, Object> addressDetail = new LinkedHashMap<>();
        if (order.getAddressId() != null) {
            Address addr = addressMapper.selectById(order.getAddressId());
            if (addr != null) {
                addressDetail.put("receiverName", addr.getName());
                addressDetail.put("receiverPhone", addr.getPhone());
                addressDetail.put("fullAddress",
                        (addr.getProvince() != null ? addr.getProvince() : "") +
                        (addr.getCity()     != null ? addr.getCity()     : "") +
                        (addr.getDistrict() != null ? addr.getDistrict() : "") +
                        (addr.getDetail()   != null ? addr.getDetail()   : ""));
            }
        }
        // 地址表查不到时，解析 addressInfo JSON 字符串兜底
        if (addressDetail.isEmpty() && order.getAddressInfo() != null) {
            try {
                // addressInfo 可能是 JSON 字符串
                com.fasterxml.jackson.databind.ObjectMapper om = new com.fasterxml.jackson.databind.ObjectMapper();
                @SuppressWarnings("unchecked")
                Map<String, Object> ai = om.readValue(order.getAddressInfo(), Map.class);
                String province = ai.getOrDefault("province", "").toString();
                String city     = ai.getOrDefault("city",     "").toString();
                String district = ai.getOrDefault("district", "").toString();
                String detail   = ai.getOrDefault("detail",   "").toString();
                addressDetail.put("receiverName",  ai.getOrDefault("name",  ""));
                addressDetail.put("receiverPhone", ai.getOrDefault("phone", ""));
                addressDetail.put("fullAddress",   province + city + district + detail);
            } catch (Exception ex) {
                // addressInfo 不是 JSON，直接显示原文
                addressDetail.put("fullAddress", order.getAddressInfo());
            }
        }

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("order", order);
        data.put("items", items);
        data.put("address", addressDetail);
        return R.ok(data);
    }

    @PostMapping("/orders/{id}/refund")
    public R<?> handleRefund(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boolean approve = Boolean.TRUE.equals(body.get("approve"));
        orderService.handleRefund(id, approve);
        return R.ok();
    }

    @GetMapping("/orders/new-count")
    public R<?> newOrderCount() {
        return R.ok(merchantService.dashboard(currentMerchantId()).get("pendingOrders"));
    }

    // ==================== 浼樻儬鍒哥鐞?====================

    @GetMapping("/coupons")
    public R<?> coupons() {
        return R.ok(merchantService.couponList(currentMerchantId()));
    }

    @PostMapping("/coupons")
    public R<?> createCoupon(@RequestBody Coupon coupon) {
        return R.ok(merchantService.createCoupon(coupon, currentMerchantId()));
    }

    @PutMapping("/coupons/{id}/status")
    public R<?> updateCouponStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        merchantService.updateCouponStatus(id, body.get("status"), currentMerchantId());
        return R.ok();
    }

    @GetMapping("/riders")
    public R<?> availableRiders() {
        return R.ok(riderMapper.selectList(
                new LambdaQueryWrapper<com.fresh.delivery.entity.Rider>()
                        .eq(com.fresh.delivery.entity.Rider::getStatus, 1)
                        .eq(com.fresh.delivery.entity.Rider::getIsOnline, 1)));
    }

    // ==================== 促销管理 ====================

    @GetMapping("/promotions")
    public R<?> promotions() {
        return R.ok(merchantService.promotionList(currentMerchantId()));
    }

    @PostMapping("/promotions")
    public R<?> addPromotion(@RequestBody Promotion promotion) {
        return R.ok(merchantService.addPromotion(promotion, currentMerchantId()));
    }

    @PutMapping("/promotions/{id}")
    public R<?> updatePromotion(@PathVariable Long id, @RequestBody Promotion promotion) {
        merchantService.updatePromotion(id, promotion, currentMerchantId());
        return R.ok();
    }

    @PutMapping("/promotions/{id}/status")
    public R<?> togglePromotion(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        merchantService.togglePromotion(id, body.get("status"), currentMerchantId());
        return R.ok();
    }

    @DeleteMapping("/promotions/{id}")
    public R<?> deletePromotion(@PathVariable Long id) {
        merchantService.deletePromotion(id, currentMerchantId());
        return R.ok();
    }

    /**
     * 促销活动效果统计
     * GET /api/merchant/promotions/stats
     */
    @GetMapping("/promotions/stats")
    public R<?> promotionStats() {
        return R.ok(merchantService.promotionStats(currentMerchantId()));
    }
}
