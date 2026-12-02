package org.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class StockWarning {
    private Long goodsId;

    private String goodsCode;

    private String goodsName;

    private String categoryName;

    private String spec;

    private String unit;

    private Integer minStock;

    private Integer maxStock;

    private Integer totalQty;

    // 预警类型
    // 1: 低于最小库存
    // 2: 高于最大库存
    // 0: 正常范围
    private Integer warningType;
    // 差异数量
    private Integer diffQty;

    @JsonIgnore
    private String goodsKeyword;

}
