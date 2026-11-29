package org.example.dto;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
@ExcelIgnoreUnannotated
public class GoodsImportDto {
    @ExcelProperty(value = "商品编码", index = 0)
    private String goodsCode;

    @ExcelProperty(value = "商品名称", index = 1)
    private String goodsName;

    @ExcelProperty(value = "分类ID", index = 2)
    private String categoryId;

    @ExcelProperty(value = "规格型号", index = 3)
    private String spec;

    @ExcelProperty(value = "基本单位", index = 4)
    private String unit;

    @ExcelProperty(value = "安全库存下限", index = 5)
    private String minStock;

    @ExcelProperty(value = "库存上限", index = 6)
    private String maxStock;

    @ExcelProperty(value = "状态", index = 7)
    private String status;

    @ExcelProperty(value = "备注", index = 8)
    private String remark;

    @com.alibaba.excel.annotation.ExcelIgnore
    private Integer rowNumber;
}
