package com.fresh.delivery.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品 Excel 导入/导出 映射类
 * 列顺序与表头对应，导入时按列名匹配（不区分位置）
 */
@Data
@HeadRowHeight(20)
@ColumnWidth(16)
public class ProductExcelDTO {

    @ExcelProperty("商品名称")
    @ColumnWidth(24)
    private String name;

    @ExcelProperty("分类ID")
    private Long categoryId;

    @ExcelProperty("售价")
    private BigDecimal price;

    @ExcelProperty("原价")
    private BigDecimal originalPrice;

    @ExcelProperty("库存")
    private Integer stock;

    @ExcelProperty("单位")
    private String unit;

    @ExcelProperty("规格")
    @ColumnWidth(20)
    private String spec;

    @ExcelProperty("热销(0否/1是)")
    private Integer isHot;

    @ExcelProperty("新品(0否/1是)")
    private Integer isNew;

    @ExcelProperty("低库存预警")
    private Integer lowStock;
}
