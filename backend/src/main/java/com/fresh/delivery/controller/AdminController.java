package com.fresh.delivery.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fresh.delivery.annotation.RecordLog;
import com.fresh.delivery.entity.*;
import com.fresh.delivery.mapper.*;
import com.fresh.delivery.util.R;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final RiderMapper riderMapper;
    private final AdminMapper adminMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final BannerMapper bannerMapper;
    private final CouponMapper couponMapper;
    private final OperationLogMapper operationLogMapper;
    private final SystemConfigMapper systemConfigMapper;
    private final PromotionMapper promotionMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${backup.path:${user.dir}/backups/}")
    private String backupPath;

    @Value("${backup.db.host:localhost}")
    private String dbHost;

    @Value("${backup.db.port:3306}")
    private String dbPort;

    @Value("${backup.db.name:fresh_delivery}")
    private String dbName;

    @Value("${backup.db.username:root}")
    private String dbUser;

    @Value("${backup.db.password:123456}")
    private String dbPass;

    private Long currentAdminId() {
        try {
            return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        } catch (Exception e) { return null; }
    }

    /** 记录操作日志 */
    private void log(String module, String action, String description) {
        try {
            Long adminId = currentAdminId();
            Admin admin = adminId != null ? adminMapper.selectById(adminId) : null;
            String opName = admin != null ? admin.getName() : "管理员";
            OperationLog log = new OperationLog();
            log.setOperatorId(adminId);
            log.setOperatorRole("admin");
            log.setOperatorName(opName);
            log.setOperator(opName);
            log.setRole("admin");
            log.setModule(module);
            log.setAction(action);
            log.setDescription(description);
            log.setResult("SUCCESS");
            operationLogMapper.insert(log);
        } catch (Exception ignored) {}
    }

    // ==================== 数据总览 ====================

    @GetMapping("/dashboard")
    public R<?> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userCount", userMapper.selectCount(null));
        data.put("merchantCount", merchantMapper.selectCount(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getStatus, 1)));
        data.put("pendingMerchants", merchantMapper.selectCount(
                new LambdaQueryWrapper<Merchant>().eq(Merchant::getStatus, 0)));
        data.put("riderCount", riderMapper.selectCount(null));
        data.put("orderCount", orderMapper.selectCount(null));
        data.put("todayOrderCount", orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .ge(Order::getCreatedAt, LocalDateTime.now().toLocalDate().atStartOfDay())));
        data.put("productCount", productMapper.selectCount(null));
        return R.ok(data);
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public R<?> users(@RequestParam(defaultValue = "1") int page,
                      @RequestParam(defaultValue = "10") int size,
                      @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .like(keyword != null && !keyword.isEmpty(), User::getPhone, keyword)
                .or(keyword != null && !keyword.isEmpty(), w -> w.like(User::getNickname, keyword))
                .orderByAsc(User::getId);
        Page<User> result = userMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(u -> u.setPassword(null));
        return R.ok(result);
    }

    @RecordLog(module = "用户管理", action = "UPDATE", desc = "修改用户状态（禁用/启用）")
    @PutMapping("/users/{id}/status")
    public R<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, id).set(User::getStatus, body.get("status")));
        return R.ok();
    }

    @DeleteMapping("/users/{id}")
    public R<?> deleteUser(@PathVariable Long id) {
        userMapper.deleteById(id);
        log("用户管理", "DELETE", "删除用户[" + id + "]");
        return R.ok();
    }

    // ==================== 商户管理 ====================

    @GetMapping("/merchants")
    public R<?> merchants(@RequestParam(defaultValue = "1") int page,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) Integer status,
                          @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<Merchant>()
                .eq(status != null, Merchant::getStatus, status)
                .like(keyword != null && !keyword.isEmpty(), Merchant::getName, keyword)
                .orderByAsc(Merchant::getId);
        Page<Merchant> result = merchantMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(m -> m.setPassword(null));
        return R.ok(result);
    }

    @RecordLog(module = "商户管理", action = "CREATE", desc = "新增商户账号")
    @PostMapping("/merchants")
    public R<?> addMerchant(@RequestBody Merchant merchant) {
        merchant.setPassword(passwordEncoder.encode(merchant.getPassword()));
        merchantMapper.insert(merchant);
        return R.ok(merchant);
    }

    @RecordLog(module = "商户管理", action = "AUDIT", desc = "审核商户状态变更")
    @PutMapping("/merchants/{id}/status")
    public R<?> auditMerchant(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = (Integer) body.get("status");
        String rejectReason = (String) body.get("rejectReason");
        LambdaUpdateWrapper<Merchant> wrapper = new LambdaUpdateWrapper<Merchant>()
                .eq(Merchant::getId, id)
                .set(Merchant::getStatus, status);
        if (rejectReason != null && !rejectReason.isBlank()) {
            wrapper.set(Merchant::getRejectReason, rejectReason);
        }
        merchantMapper.update(null, wrapper);
        return R.ok();
    }

    @DeleteMapping("/merchants/{id}")
    public R<?> deleteMerchant(@PathVariable Long id) {
        merchantMapper.deleteById(id);
        log("商户管理", "DELETE", "删除商户[" + id + "]");
        return R.ok();
    }

    // ==================== 骑手管理 ====================

    @GetMapping("/riders")
    public R<?> riders(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Rider> wrapper = new LambdaQueryWrapper<Rider>()
                .eq(status != null, Rider::getStatus, status)
                .orderByAsc(Rider::getId);
        Page<Rider> result = riderMapper.selectPage(new Page<>(page, size), wrapper);
        result.getRecords().forEach(r -> r.setPassword(null));
        return R.ok(result);
    }

    @RecordLog(module = "骑手管理", action = "CREATE", desc = "新增骑手账号")
    @PostMapping("/riders")
    public R<?> addRider(@RequestBody Rider rider) {
        rider.setPassword(passwordEncoder.encode(rider.getPassword()));
        riderMapper.insert(rider);
        return R.ok(rider);
    }

    @RecordLog(module = "骑手管理", action = "UPDATE", desc = "修改骑手状态")
    @PutMapping("/riders/{id}/status")
    public R<?> updateRiderStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        riderMapper.update(null, new LambdaUpdateWrapper<Rider>()
                .eq(Rider::getId, id).set(Rider::getStatus, body.get("status")));
        return R.ok();
    }

    @DeleteMapping("/riders/{id}")
    public R<?> deleteRider(@PathVariable Long id) {
        riderMapper.deleteById(id);
        log("骑手管理", "DELETE", "删除骑手[" + id + "]");
        return R.ok();
    }

    // ==================== 商品分类管理 ====================

    @PostMapping("/categories")
    public R<?> addCategory(@RequestBody Category category) {
        categoryMapper.insert(category);
        return R.ok(category);
    }

    @PutMapping("/categories/{id}")
    public R<?> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryMapper.updateById(category);
        return R.ok();
    }

    @DeleteMapping("/categories/{id}")
    public R<?> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return R.ok();
    }

    // ==================== 杞挱鍥剧鐞?====================

    @GetMapping("/banners")
    public R<?> banners() {
        return R.ok(bannerMapper.selectList(
                new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSortOrder)));
    }

    @PostMapping("/banners")
    public R<?> addBanner(@RequestBody Banner banner) {
        bannerMapper.insert(banner);
        return R.ok(banner);
    }

    @PutMapping("/banners/{id}")
    public R<?> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        bannerMapper.updateById(banner);
        return R.ok();
    }

    @DeleteMapping("/banners/{id}")
    public R<?> deleteBanner(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return R.ok();
    }

    // ==================== 商品管理 ====================

    @GetMapping("/products")
    public R<?> products(@RequestParam(defaultValue = "1") int page,
                         @RequestParam(defaultValue = "15") int size,
                         @RequestParam(required = false) String keyword,
                         @RequestParam(required = false) Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .like(keyword != null && !keyword.isEmpty(), Product::getName, keyword)
                .eq(status != null, Product::getStatus, status)
                .orderByAsc(Product::getId);
        return R.ok(productMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/products/{id}/inventory-logs")
    public R<?> productInventoryLogs(@PathVariable Long id) {
        return R.ok(inventoryLogMapper.selectList(
                new LambdaQueryWrapper<InventoryLog>()
                        .eq(InventoryLog::getProductId, id)
                        .orderByDesc(InventoryLog::getCreatedAt)));
    }

    @DeleteMapping("/products/{id}")
    public R<?> deleteProduct(@PathVariable Long id) {
        productMapper.deleteById(id);
        log("商品管理", "DELETE", "删除商品[" + id + "]");
        return R.ok();
    }

    @PutMapping("/products/{id}/status")
    public R<?> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id).set(Product::getStatus, body.get("status")));
        log("商品管理", "UPDATE", "修改商品[" + id + "]状态为" + body.get("status"));
        return R.ok();
    }

    // ==================== 订单管理 ====================

    @GetMapping("/orders")
    public R<?> orders(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(status != null, Order::getStatus, status)
                .like(keyword != null && !keyword.isEmpty(), Order::getOrderNo, keyword)
                .orderByDesc(Order::getId);
        return R.ok(orderMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/orders/{id}")
    public R<?> orderDetail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) return R.fail(404, "订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));
        Map<String, Object> data = new HashMap<>();
        data.put("id", order.getId());
        data.put("orderNo", order.getOrderNo());
        data.put("status", order.getStatus());
        data.put("totalAmount", order.getTotalAmount());
        data.put("discountAmount", order.getDiscountAmount());
        data.put("deliveryFee", order.getDeliveryFee());
        data.put("payAmount", order.getPayAmount());
        data.put("addressInfo", order.getAddressInfo());
        data.put("remark", order.getRemark());
        data.put("cancelReason", order.getCancelReason());
        data.put("createdAt", order.getCreatedAt());
        data.put("items", items);
        return R.ok(data);
    }

    @PutMapping("/orders/{id}/cancel")
    public R<?> cancelOrder(@PathVariable Long id, @RequestBody Map<String, String> body) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, id)
                .set(Order::getStatus, 5)
                .set(Order::getCancelReason, body.getOrDefault("reason", "管理员取消")));
        log("订单管理", "CANCEL", "取消订单[" + id + "]");
        return R.ok();
    }

    // ==================== 促销活动管理 ====================

    @GetMapping("/promotions")
    public R<?> promotions(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) Long merchantId) {
        LambdaQueryWrapper<Promotion> wrapper = new LambdaQueryWrapper<Promotion>()
                .eq(merchantId != null, Promotion::getMerchantId, merchantId)
                .orderByDesc(Promotion::getCreatedAt);
        return R.ok(promotionMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @PutMapping("/promotions/{id}/status")
    public R<?> updatePromotionStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        promotionMapper.update(null, new LambdaUpdateWrapper<Promotion>()
                .eq(Promotion::getId, id).set(Promotion::getStatus, body.get("status")));
        log("促销活动", "UPDATE", "修改促销活动[" + id + "]状态为" + body.get("status"));
        return R.ok();
    }

    // ==================== 鎿嶄綔鏃ュ織 ====================

    @GetMapping("/logs")
    public R<?> logs(@RequestParam(defaultValue = "1") int page,
                     @RequestParam(defaultValue = "20") int size,
                     @RequestParam(required = false) String module,
                     @RequestParam(required = false) String action,
                     @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .eq(module != null && !module.isEmpty(), OperationLog::getModule, module)
                .eq(action != null && !action.isEmpty(), OperationLog::getAction, action)
                .like(keyword != null && !keyword.isEmpty(), OperationLog::getDescription, keyword)
                .orderByDesc(OperationLog::getCreatedAt);
        return R.ok(operationLogMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @DeleteMapping("/logs")
    public R<?> clearLogs() {
        operationLogMapper.delete(new LambdaQueryWrapper<OperationLog>()
                .lt(OperationLog::getCreatedAt, LocalDateTime.now().minusDays(30)));
        log("操作日志", "DELETE", "清理30天前的操作日志");
        return R.ok();
    }

    // ==================== 绯荤粺鍙傛暟閰嶇疆 ====================

    @GetMapping("/config")
    public R<?> getConfigs(@RequestParam(required = false) String group) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<SystemConfig>()
                .eq(group != null, SystemConfig::getConfigGroup, group)
                .orderByAsc(SystemConfig::getConfigGroup)
                .orderByAsc(SystemConfig::getId);
        return R.ok(systemConfigMapper.selectList(wrapper));
    }

    @PutMapping("/config/{key}")
    public R<?> updateConfig(@PathVariable String key, @RequestBody Map<String, String> body) {
        String value = body.get("configValue");
        systemConfigMapper.update(null, new LambdaUpdateWrapper<SystemConfig>()
                .eq(SystemConfig::getConfigKey, key)
                .set(SystemConfig::getConfigValue, value));
        log("系统配置", "UPDATE", "修改配置项[" + key + "]值为" + value);
        return R.ok();
    }

    @PostMapping("/config")
    public R<?> addConfig(@RequestBody SystemConfig config) {
        systemConfigMapper.insert(config);
        log("绯荤粺閰嶇疆", "CREATE", "鏂板閰嶇疆椤癸細" + config.getConfigKey());
        return R.ok(config);
    }

    // ==================== 管理员账号管理 ====================

    @GetMapping("/admins")
    public R<?> admins() {
        List<Admin> list = adminMapper.selectList(
                new LambdaQueryWrapper<Admin>().orderByAsc(Admin::getId));
        list.forEach(a -> a.setPassword(null));
        return R.ok(list);
    }

    @PostMapping("/admins")
    public R<?> addAdmin(@RequestBody Admin admin) {
        admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        adminMapper.insert(admin);
        log("管理员", "CREATE", "新增管理员账号" + admin.getUsername());
        return R.ok(admin);
    }

    @PutMapping("/admins/{id}/status")
    public R<?> updateAdminStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        adminMapper.update(null, new LambdaUpdateWrapper<Admin>()
                .eq(Admin::getId, id).set(Admin::getStatus, body.get("status")));
        log("管理员", "UPDATE", "修改管理员[" + id + "]状态");
        return R.ok();
    }

    // ==================== API 接口监控 ====================

    // ==================== 数据库备份 ====================

    /** 小程序端兼容路径 GET /api/admin/backups */
    @GetMapping("/backups")
    public R<?> backupListAlias() { return backupList(); }

    @GetMapping("/backup/list")
    public R<?> backupList() {
        File dir = new File(backupPath);
        if (!dir.exists()) {
            dir.mkdirs();
            return R.ok(Collections.emptyList());
        }
        File[] files = dir.listFiles((d, name) -> name.endsWith(".sql"));
        if (files == null || files.length == 0) return R.ok(Collections.emptyList());
        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Map<String, Object>> list = new ArrayList<>();
        for (File f : files) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("filename", f.getName());
            m.put("size", String.format("%.1f KB", f.length() / 1024.0));
            m.put("time", new java.util.Date(f.lastModified()).toString());
            list.add(m);
        }
        return R.ok(list);
    }

    @PostMapping("/backup")
    public R<?> backup() {
        File dir = new File(backupPath);
        if (!dir.exists()) dir.mkdirs();

        String filename = "backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
        String filePath = backupPath + filename;

        // 尝试调用 mysqldump
        String[] cmd = {
            "mysqldump",
            "-h" + dbHost, "-P" + dbPort,
            "-u" + dbUser, "-p" + dbPass,
            "--single-transaction", "--routines", "--triggers",
            dbName
        };
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectOutput(new File(filePath));
            pb.redirectErrorStream(false);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                new File(filePath).delete();
                return R.fail("备份失败，请确认服务器已安装 mysqldump 并配置正确");
            }
            log("数据库备份", "BACKUP", "创建备份文件：" + filename);
            File savedFile = new File(filePath);
            String size = String.format("%.1f KB", savedFile.length() / 1024.0);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("filename", filename);
            result.put("size", size);
            return R.ok(result);
        } catch (Exception e) {
            new File(filePath).delete();
            return R.fail("备份失败：" + e.getMessage());
        }
    }

    /** 小程序端兼容路径 POST /api/admin/restore */
    @PostMapping("/restore")
    public R<?> restoreAlias(@RequestBody Map<String, String> body) { return restore(body); }

    @PostMapping("/backup/restore")
    public R<?> restore(@RequestBody Map<String, String> body) {
        String filename = body.get("filename");
        if (filename == null || !filename.endsWith(".sql")) return R.fail("无效的备份文件名");
        File file = new File(backupPath + filename);
        if (!file.exists()) return R.fail("备份文件不存在");

        String[] cmd = {
            "mysql",
            "-h" + dbHost, "-P" + dbPort,
            "-u" + dbUser, "-p" + dbPass,
            dbName
        };
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectInput(file);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) return R.fail("恢复失败，请检查备份文件是否有效");
            log("数据库备份", "RESTORE", "从备份文件恢复：" + filename);
            return R.ok();
        } catch (Exception e) {
            return R.fail("恢复失败：" + e.getMessage());
        }
    }

    @GetMapping("/api-stats")
    public R<?> apiStats() {
        Map<String, Object> data = new HashMap<>();
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();

        long todayCount = operationLogMapper.selectCount(
                new LambdaQueryWrapper<OperationLog>().ge(OperationLog::getCreatedAt, todayStart));
        long totalCount = operationLogMapper.selectCount(null);
        long successCount = operationLogMapper.selectCount(
                new LambdaQueryWrapper<OperationLog>()
                        .ge(OperationLog::getCreatedAt, todayStart)
                        .eq(OperationLog::getResult, "SUCCESS"));

        data.put("todayCount", todayCount);
        data.put("totalCount", totalCount);
        data.put("successCount", successCount);
        data.put("failCount", todayCount - successCount);
        data.put("successRate", todayCount > 0 ? Math.round(successCount * 100.0 / todayCount) : 100);

        // 今日各模块操作分布
        List<OperationLog> todayLogs = operationLogMapper.selectList(
                new LambdaQueryWrapper<OperationLog>().ge(OperationLog::getCreatedAt, todayStart));
        Map<String, Long> moduleMap = todayLogs.stream()
                .collect(Collectors.groupingBy(l -> l.getModule() != null ? l.getModule() : "其他", Collectors.counting()));
        List<Map<String, Object>> modules = moduleMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(6)
                .map(e -> { Map<String, Object> m = new LinkedHashMap<>(); m.put("module", e.getKey()); m.put("count", e.getValue()); return m; })
                .collect(Collectors.toList());
        data.put("modules", modules);

        // 近7天趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dStart = LocalDateTime.now().minusDays(i).toLocalDate().atStartOfDay();
            LocalDateTime dEnd = dStart.plusDays(1);
            long cnt = operationLogMapper.selectCount(new LambdaQueryWrapper<OperationLog>()
                    .ge(OperationLog::getCreatedAt, dStart).lt(OperationLog::getCreatedAt, dEnd));
            Map<String, Object> day = new LinkedHashMap<>();
            day.put("date", dStart.toLocalDate().toString().substring(5));
            day.put("count", cnt);
            trend.add(day);
        }
        data.put("trend", trend);

        return R.ok(data);
    }
}
