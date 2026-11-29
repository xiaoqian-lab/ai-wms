package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "供应商批量删除请求")
public class SupplierBatchDeleteDto {
    @Schema(description = "待删除的供应商ID，最多1000个，重复ID仅删除一次", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> supplierIds;
}
