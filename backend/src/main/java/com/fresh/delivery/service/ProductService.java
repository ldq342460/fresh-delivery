package com.fresh.delivery.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fresh.delivery.entity.InventoryLog;
import com.fresh.delivery.entity.Product;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Map;

public interface ProductService {

    /** 公开商品列表（分页+筛选+排序） */
    Map<String, Object> listPublic(int page, int size, Long categoryId, String keyword,
                                   String sortBy, String sortOrder);

    /** 热销商品 */
    List<Map<String, Object>> hotProducts();

    /** 新品 */
    List<Map<String, Object>> newProducts();

    /** 商品详情 */
    Map<String, Object> getDetail(Long id);

    /** 搜索 */
    Map<String, Object> search(String keyword, int page, int size, Long categoryId);

    /** 货比三家 */
    List<Map<String, Object>> compare(String keyword, Long excludeMerchantId, Long categoryId);

    // ── 商户端 ──────────────────────────────────────────────────────────────

    /** 商户商品列表 */
    IPage<Product> merchantList(Long merchantId, int page, int size,
                                Long categoryId, Integer status, String keyword);

    /** 新增商品 */
    Product addProduct(Product product, Long merchantId);

    /** 编辑商品 */
    void updateProduct(Long id, Product product, Long merchantId);

    /** 删除商品 */
    void deleteProduct(Long id, Long merchantId);

    /** 上下架 */
    void updateStatus(Long id, Integer status, Long merchantId);

    /** 调整库存 */
    void updateStock(Long id, int newStock, String remark, Long merchantId);

    /** 低库存预警列表 */
    List<Product> lowStockList(Long merchantId);

    /** 库存变动记录 */
    List<InventoryLog> inventoryLogs(Long productId);

    // ── 批量导入/导出 ─────────────────────────────────────────────────────────

    /** 导出为 CSV 字符串 */
    String exportCsv(Long merchantId);

    /**
     * 从 JSON 数组批量导入商品；每行必须包含 name、price、stock 字段，
     * 返回 {success, failed, errors} 汇总信息
     */
    Map<String, Object> importFromJson(List<Map<String, Object>> rows, Long merchantId);

    /** 导出商品为 Excel(.xlsx)，写入 OutputStream */
    void exportExcel(Long merchantId, OutputStream out) throws IOException;

    /** 从上传的 Excel 文件流批量导入商品，返回 {success, failed, errors} */
    Map<String, Object> importFromExcel(InputStream in, Long merchantId) throws IOException;
}
