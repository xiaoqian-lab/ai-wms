package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

/**
 * 供应商对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("supplier")
@Schema(description = "供应商")
public class Supplier extends BaseTableData {

    // 供应商 ID
    @Schema(description = "供应商ID")
    @TableId(value = "supplier_id", type = IdType.AUTO)
    private Long supplierId;

    @Schema(description = "供应商编码")
    private String supplierCode;

    @Schema(description = "供应商名称")
    private String supplierName;

    @Schema(description = "联系人")
    private String contact;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "状态 0停用 1启用")
    private Integer status;

    @Schema(description = "创建人")
    private String createBy;

    @Schema(description = "更新人")
    private String updateBy;

    @Schema(description = "备注")
    private String remark;
}
