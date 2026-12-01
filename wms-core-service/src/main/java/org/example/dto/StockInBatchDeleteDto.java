package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "入库单批量删除请求")
public record StockInBatchDeleteDto(
        @Schema(description = "待删除的草稿入库单ID，最多1000个") Long[] stockInIds) {
}
