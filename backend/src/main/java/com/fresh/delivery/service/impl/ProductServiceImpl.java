package com.fresh.delivery.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.read.listener.ReadListener;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fresh.delivery.dto.ProductExcelDTO;
import com.fresh.delivery.entity.InventoryLog;
import com.fresh.delivery.entity.Product;
import com.fresh.delivery.entity.Category;
import com.fresh.delivery.mapper.CategoryMapper;
import com.fresh.delivery.mapper.InventoryLogMapper;
import com.fresh.delivery.mapper.MerchantMapper;
import com.fresh.delivery.mapper.ProductMapper;
import com.fresh.delivery.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final MerchantMapper merchantMapper;
    private final InventoryLogMapper inventoryLogMapper;
    private final CategoryMapper categoryMapper;

    // ── 商家名称拼装 ─────────────────────────────────────────────────────────
    private List<Map<String, Object>> enrichWithMerchant(List<Product> products) {
        Set<Long> ids = products.stream().map(Product::getMerchantId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> names = new HashMap<>();
        if (!ids.isEmpty()) {
            merchantMapper.selectBatchIds(ids).forEach(m -> names.put(m.getId(), m.getName()));
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", p.getId());
            map.put("merchantId", p.getMerchantId());
            map.put("merchantName", names.getOrDefault(p.getMerchantId(), ""));
            map.put("categoryId", p.getCategoryId());
            map.put("name", p.getName());
            map.put("image", p.getImage());
            map.put("spec", p.getSpec());
            map.put("detail", p.getDetail());
            map.put("price", p.getPrice());
            map.put("originalPrice", p.getOriginalPrice());
            map.put("stock", p.getStock());
            map.put("sales", p.getSales());
            map.put("unit", p.getUnit());
            map.put("isHot", p.getIsHot());
            map.put("isNew", p.getIsNew());
            map.put("status", p.getStatus());
            map.put("lowStock", p.getLowStock());
            map.put("shelfLife", p.getShelfLife());
            map.put("stockDate", p.getStockDate());
            map.put("saleStartTime", p.getSaleStartTime());
            map.put("saleEndTime", p.getSaleEndTime());
            map.put("createdAt", p.getCreatedAt());
            result.add(map);
        }
        return result;
    }

    @Override
    public Map<String, Object> listPublic(int page, int size, Long categoryId, String keyword,
                                           String sortBy, String sortOrder) {
        // 不过滤 status，前端展示所有商品并根据状态显示蒙层
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .in(Product::getStatus, java.util.Arrays.asList(0, 1))
                .eq(categoryId != null, Product::getCategoryId, categoryId)
                .like(StringUtils.hasText(keyword), Product::getName, keyword);
        if ("price".equals(sortBy)) {
            wrapper.orderBy(true, "asc".equals(sortOrder), Product::getPrice);
        } else if ("new".equals(sortBy)) {
            wrapper.orderByDesc(Product::getCreatedAt);
        } else {
            wrapper.orderByDesc(Product::getSales);
        }
        Page<Product> pg = productMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", enrichWithMerchant(pg.getRecords()));
        result.put("total", pg.getTotal());
        result.put("current", pg.getCurrent());
        result.put("size", pg.getSize());
        return result;
    }

    @Override
    public List<Map<String, Object>> hotProducts() {
        return enrichWithMerchant(productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getIsHot, 1)
                        .in(Product::getStatus, java.util.Arrays.asList(0, 1))
                        .orderByDesc(Product::getSales).last("LIMIT 10")));
    }

    @Override
    public List<Map<String, Object>> newProducts() {
        return enrichWithMerchant(productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getIsNew, 1).eq(Product::getStatus, 1)
                        .orderByDesc(Product::getCreatedAt).last("LIMIT 10")));
    }

    @Override
    public Map<String, Object> getDetail(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null || p.getStatus() == 0) throw new RuntimeException("商品不存在");
        return enrichWithMerchant(List.of(p)).get(0);
    }

    @Override
    public Map<String, Object> search(String keyword, int page, int size, Long categoryId) {
        // 先按分类名匹配，找出相关分类ID
        List<Long> matchedCategoryIds = new ArrayList<>();
        if (StringUtils.hasText(keyword)) {
            List<Category> cats = categoryMapper.selectList(
                    new LambdaQueryWrapper<Category>().like(Category::getName, keyword));
            cats.forEach(c -> matchedCategoryIds.add(c.getId()));
        }

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .and(w -> w.like(Product::getName, keyword)
                            .or(StringUtils.hasText(keyword), p -> p.like(Product::getSpec, keyword))
                            .or(!matchedCategoryIds.isEmpty(), p -> p.in(Product::getCategoryId, matchedCategoryIds)));
        if (categoryId != null) wrapper.eq(Product::getCategoryId, categoryId);
        wrapper.orderByDesc(Product::getSales);
        Page<Product> pg = productMapper.selectPage(new Page<>(page, size), wrapper);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("records", enrichWithMerchant(pg.getRecords()));
        result.put("total", pg.getTotal());
        return result;
    }

    @Override
    public List<Map<String, Object>> compare(String keyword, Long excludeMerchantId, Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .ne(excludeMerchantId != null, Product::getMerchantId, excludeMerchantId);
        if (categoryId != null) {
            // 优先按分类查找同类商品（覆盖面更广，真正对比同品类）
            wrapper.eq(Product::getCategoryId, categoryId);
        } else if (StringUtils.hasText(keyword)) {
            // 无分类时降级为名称前2字模糊匹配
            String kw = keyword.length() > 2 ? keyword.substring(0, 2) : keyword;
            wrapper.like(Product::getName, kw);
        }
        wrapper.orderByAsc(Product::getPrice).last("LIMIT 8");
        return enrichWithMerchant(productMapper.selectList(wrapper));
    }

    @Override
    public IPage<Product> merchantList(Long merchantId, int page, int size,
                                        Long categoryId, Integer status, String keyword) {
        // 自动下架已过期商品（保质期不为空且已超过到期日）
        autoTakedownExpired(merchantId);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .eq(categoryId != null, Product::getCategoryId, categoryId)
                .eq(status != null, Product::getStatus, status)
                .like(StringUtils.hasText(keyword), Product::getName, keyword)
                .orderByDesc(Product::getCreatedAt);
        return productMapper.selectPage(new Page<>(page, size), wrapper);
    }

    private void autoTakedownExpired(Long merchantId) {
        try {
            LocalDate today = LocalDate.now();
            // 查出该商户所有上架且有保质期的商品
            List<Product> candidates = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                    .eq(Product::getMerchantId, merchantId)
                    .eq(Product::getStatus, 1)
                    .isNotNull(Product::getShelfLife)
                    .isNotNull(Product::getStockDate)
            );
            for (Product p : candidates) {
                LocalDate expireDate = p.getStockDate().plusDays(p.getShelfLife());
                if (!today.isBefore(expireDate)) {
                    productMapper.update(null, new LambdaUpdateWrapper<Product>()
                        .eq(Product::getId, p.getId())
                        .set(Product::getStatus, 0));
                }
            }
        } catch (Exception ignored) {}
    }

    @Override
    public Product addProduct(Product product, Long merchantId) {
        product.setMerchantId(merchantId);
        productMapper.insert(product);
        return product;
    }

    @Override
    public void updateProduct(Long id, Product product, Long merchantId) {
        product.setId(id);
        product.setMerchantId(merchantId);
        productMapper.updateById(product);
    }

    @Override
    public void deleteProduct(Long id, Long merchantId) {
        productMapper.delete(new LambdaQueryWrapper<Product>()
                .eq(Product::getId, id).eq(Product::getMerchantId, merchantId));
    }

    @Override
    public void updateStatus(Long id, Integer status, Long merchantId) {
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id).eq(Product::getMerchantId, merchantId)
                .set(Product::getStatus, status));
    }

    @Override
    public void updateStock(Long id, int newStock, String remark, Long merchantId) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new RuntimeException("商品不存在");
        InventoryLog log = new InventoryLog();
        log.setProductId(id);
        log.setChange(newStock - p.getStock());
        log.setBeforeQty(p.getStock());
        log.setAfterQty(newStock);
        log.setType("adjust");
        log.setRemark(remark != null ? remark : "手动调整");
        inventoryLogMapper.insert(log);
        productMapper.update(null, new LambdaUpdateWrapper<Product>()
                .eq(Product::getId, id).set(Product::getStock, newStock));
    }

    @Override
    public List<Product> lowStockList(Long merchantId) {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .eq(Product::getStatus, 1)
                .apply("stock <= low_stock"));
    }

    @Override
    public List<InventoryLog> inventoryLogs(Long productId) {
        return inventoryLogMapper.selectList(new LambdaQueryWrapper<InventoryLog>()
                .eq(InventoryLog::getProductId, productId)
                .orderByDesc(InventoryLog::getCreatedAt).last("LIMIT 50"));
    }

    // ── 批量导入/导出 ──────────────────────────────────────────────────────────

    private static final String CSV_HEADER =
            "商品名称,分类ID,售价,原价,库存,单位,规格,热销(1/0),新品(1/0),低库存预警数";

    @Override
    public String exportCsv(Long merchantId) {
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .orderByDesc(Product::getCreatedAt));
        StringBuilder sb = new StringBuilder(CSV_HEADER).append("\n");
        for (Product p : products) {
            sb.append(escape(p.getName())).append(",")
              .append(p.getCategoryId() != null ? p.getCategoryId() : "").append(",")
              .append(p.getPrice() != null ? p.getPrice() : "").append(",")
              .append(p.getOriginalPrice() != null ? p.getOriginalPrice() : "").append(",")
              .append(p.getStock() != null ? p.getStock() : 0).append(",")
              .append(escape(p.getUnit())).append(",")
              .append(escape(p.getSpec())).append(",")
              .append(p.getIsHot() != null ? p.getIsHot() : 0).append(",")
              .append(p.getIsNew() != null ? p.getIsNew() : 0).append(",")
              .append(p.getLowStock() != null ? p.getLowStock() : 5).append("\n");
        }
        return sb.toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    @Override
    public Map<String, Object> importFromJson(List<Map<String, Object>> rows, Long merchantId) {
        int success = 0, failed = 0;
        List<String> errors = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            try {
                String name = (String) row.get("name");
                if (!StringUtils.hasText(name)) throw new IllegalArgumentException("name 不能为空");
                Object priceObj = row.get("price");
                if (priceObj == null) throw new IllegalArgumentException("price 不能为空");
                Product p = new Product();
                p.setMerchantId(merchantId);
                p.setName(name);
                p.setPrice(new BigDecimal(priceObj.toString()));
                if (row.containsKey("originalPrice") && row.get("originalPrice") != null)
                    p.setOriginalPrice(new BigDecimal(row.get("originalPrice").toString()));
                if (row.containsKey("categoryId") && row.get("categoryId") != null)
                    p.setCategoryId(Long.parseLong(row.get("categoryId").toString()));
                p.setStock(row.containsKey("stock") ? Integer.parseInt(row.get("stock").toString()) : 0);
                p.setUnit(row.containsKey("unit") ? (String) row.get("unit") : "件");
                p.setSpec(row.containsKey("spec") ? (String) row.get("spec") : null);
                p.setIsHot(row.containsKey("isHot") ? Integer.parseInt(row.get("isHot").toString()) : 0);
                p.setIsNew(row.containsKey("isNew") ? Integer.parseInt(row.get("isNew").toString()) : 0);
                p.setLowStock(row.containsKey("lowStock") ? Integer.parseInt(row.get("lowStock").toString()) : 5);
                p.setStatus(1);
                p.setSales(0);
                productMapper.insert(p);
                success++;
            } catch (Exception e) {
                failed++;
                errors.add("第" + (i + 1) + "行: " + e.getMessage());
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", success);
        result.put("failed", failed);
        result.put("errors", errors);
        return result;
    }

    // ── Excel 导出 ────────────────────────────────────────────────────────────

    @Override
    public void exportExcel(Long merchantId, OutputStream out) throws IOException {
        List<Product> products = productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getMerchantId, merchantId)
                .eq(Product::getDeleted, 0)
                .orderByAsc(Product::getId));

        List<ProductExcelDTO> dtoList = products.stream().map(p -> {
            ProductExcelDTO dto = new ProductExcelDTO();
            dto.setName(p.getName());
            dto.setCategoryId(p.getCategoryId());
            dto.setPrice(p.getPrice());
            dto.setOriginalPrice(p.getOriginalPrice());
            dto.setStock(p.getStock() != null ? p.getStock() : 0);
            dto.setUnit(p.getUnit());
            dto.setSpec(p.getSpec());
            dto.setIsHot(p.getIsHot() != null ? p.getIsHot() : 0);
            dto.setIsNew(p.getIsNew() != null ? p.getIsNew() : 0);
            dto.setLowStock(p.getLowStock() != null ? p.getLowStock() : 5);
            return dto;
        }).collect(Collectors.toList());

        EasyExcel.write(out, ProductExcelDTO.class).sheet("商品列表").doWrite(dtoList);
    }

    // ── Excel 导入 ────────────────────────────────────────────────────────────

    @Override
    public Map<String, Object> importFromExcel(InputStream in, Long merchantId) throws IOException {
        List<ProductExcelDTO> rows = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        EasyExcel.read(in, ProductExcelDTO.class, new ReadListener<ProductExcelDTO>() {
            @Override
            public void invoke(ProductExcelDTO data, AnalysisContext context) {
                rows.add(data);
            }
            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {}
        }).sheet().doRead();

        int success = 0, failed = 0;
        for (int i = 0; i < rows.size(); i++) {
            ProductExcelDTO dto = rows.get(i);
            try {
                if (!StringUtils.hasText(dto.getName()))
                    throw new IllegalArgumentException("商品名称不能为空");
                if (dto.getPrice() == null)
                    throw new IllegalArgumentException("售价不能为空");

                Product p = new Product();
                p.setMerchantId(merchantId);
                p.setName(dto.getName().trim());
                p.setPrice(dto.getPrice());
                p.setOriginalPrice(dto.getOriginalPrice());
                p.setCategoryId(dto.getCategoryId());
                p.setStock(dto.getStock() != null ? dto.getStock() : 0);
                p.setUnit(StringUtils.hasText(dto.getUnit()) ? dto.getUnit() : "件");
                p.setSpec(dto.getSpec());
                p.setIsHot(dto.getIsHot() != null ? dto.getIsHot() : 0);
                p.setIsNew(dto.getIsNew() != null ? dto.getIsNew() : 0);
                p.setLowStock(dto.getLowStock() != null ? dto.getLowStock() : 5);
                p.setStatus(1);
                p.setSales(0);
                productMapper.insert(p);
                success++;
            } catch (Exception e) {
                failed++;
                errors.add("第" + (i + 1) + "行: " + e.getMessage());
            }
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("success", success);
        result.put("failed", failed);
        result.put("errors", errors);
        return result;
    }
}
