package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "盘点单批量删除请求")
public record StockCheckBatchDeleteDto(
        @Schema(description = "待删除的盘点单ID，最多1000个") Long[] checkIds) {
}
