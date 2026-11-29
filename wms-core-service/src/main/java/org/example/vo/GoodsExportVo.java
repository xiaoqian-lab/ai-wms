package org.example.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
@ExcelIgnoreUnannotated
public class GoodsExportVo {
    @ExcelProperty(value = "商品编码", index = 0)
    private String goodsCode;

    @ExcelProperty(value = "商品名称", index = 1)
    private String goodsName;

    @ExcelProperty(value = "分类ID", index = 2)
    private Long categoryId;

    @ExcelProperty(value = "规格型号", index = 3)
    private String spec;

    @ExcelProperty(value = "基本单位", index = 4)
    private String unit;

    @ExcelProperty(value = "安全库存下限", index = 5)
    private Integer minStock;

    @ExcelProperty(value = "库存上限", index = 6)
    private Integer maxStock;

    @ExcelProperty(value = "状态", index = 7, converter = org.example.utils.ExcelStatusConverter.class)
    private Integer status;

    @ExcelProperty(value = "备注", index = 8)
    private String remark;

    @ExcelProperty(value = "分类名称", index = 9)
    private String categoryName;

    @ExcelProperty(value = "创建时间", index = 10)
    @com.alibaba.excel.annotation.format.DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private java.time.LocalDateTime createTime;

    public static GoodsExportVo fromGoods(org.example.entity.Goods goods, String categoryName) {
        GoodsExportVo row = new GoodsExportVo();
        row.setGoodsCode(goods.getGoodsCode());
        row.setGoodsName(goods.getGoodsName());
        row.setCategoryId(goods.getCategoryId());
        row.setSpec(goods.getSpec());
        row.setUnit(goods.getUnit());
        row.setMinStock(goods.getMinStock());
        row.setMaxStock(goods.getMaxStock());
        row.setStatus(goods.getStatus());
        row.setRemark(goods.getRemark());
        row.setCategoryName(categoryName);
        row.setCreateTime(goods.getCreateTime());
        return row;
    }
}
