package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "库存调整单批量删除请求")
public record StockAdjustBatchDeleteDto(
        @Schema(description = "待删除的草稿调整单ID，最多1000个") Long[] adjustIds) {
}
