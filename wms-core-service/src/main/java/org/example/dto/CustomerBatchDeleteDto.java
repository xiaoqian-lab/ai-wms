package org.example.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "客户批量删除请求")
public class CustomerBatchDeleteDto {
    @Schema(description = "待删除的客户ID，最多1000个，重复ID仅删除一次", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> customerIds;
}
