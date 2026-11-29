package org.example.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.example.entity.base.BaseTableData;

/**
 * 客户对象
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("customer")
@Schema(description = "客户")
public class Customer extends BaseTableData {

    // 客户 ID
    @Schema(description = "客户ID")
    @TableId(value = "customer_id", type = IdType.AUTO)
    private Long customerId;


    @Schema(description = "客户名称")
    private String customerName;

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
