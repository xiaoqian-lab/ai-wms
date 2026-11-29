package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "商品分类批量删除请求")
public class GoodsCategoryBatchDeleteDto {

    @Schema(description = "待删除的分类ID，重复ID仅删除一次", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long[] categoryIds;
}
