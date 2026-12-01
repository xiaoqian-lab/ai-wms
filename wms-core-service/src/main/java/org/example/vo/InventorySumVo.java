package org.example.vo;

import lombok.Data;

/** 按商品汇总的库存数量。 */
@Data
public class InventorySumVo {
    private Long goodsId;
    private Long totalQty;
    private Long availableQty;
}
