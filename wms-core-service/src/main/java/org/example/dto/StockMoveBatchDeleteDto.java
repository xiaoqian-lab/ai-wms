package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "移库单批量删除请求")
public record StockMoveBatchDeleteDto(
        @Schema(description = "待删除的待移库单ID，最多1000个") Long[] moveIds) {
}
