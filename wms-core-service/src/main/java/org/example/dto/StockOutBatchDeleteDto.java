package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "出库单批量删除请求")
public record StockOutBatchDeleteDto(
        @Schema(description = "待删除的草稿出库单ID，最多1000个") Long[] stockOutIds) {
}
