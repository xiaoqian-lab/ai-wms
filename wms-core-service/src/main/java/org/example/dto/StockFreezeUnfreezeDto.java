package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "库存解冻请求")
public record StockFreezeUnfreezeDto(
        @Schema(description = "本次解冻数量，必须为正整数") Integer thisUnfreezeQty) {
}
