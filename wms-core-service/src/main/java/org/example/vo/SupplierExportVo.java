package org.example.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;
import org.example.entity.Supplier;
import org.example.utils.ExcelStatusConverter;

import java.time.LocalDateTime;

/**
 * 供应商 Excel 导出行
 */
@Data
@ExcelIgnoreUnannotated
public class SupplierExportVo {

    @ExcelProperty(value = "供应商编码", index = 0)
    private String supplierCode;

    @ExcelProperty(value = "供应商名称", index = 1)
    private String supplierName;

    @ExcelProperty(value = "联系人", index = 2)
    private String contact;

    @ExcelProperty(value = "联系电话", index = 3)
    private String phone;

    @ExcelProperty(value = "地址", index = 4)
    private String address;

    @ExcelProperty(value = "状态", index = 5, converter = ExcelStatusConverter.class)
    private Integer status;

    @ExcelProperty(value = "备注", index = 6)
    private String remark;

    @ExcelProperty(value = "创建人", index = 7)
    private String createBy;

    @ExcelProperty(value = "创建时间", index = 8)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ExcelProperty(value = "更新人", index = 9)
    private String updateBy;

    @ExcelProperty(value = "更新时间", index = 10)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    public static SupplierExportVo fromSupplier(Supplier supplier) {
        SupplierExportVo row = new SupplierExportVo();
        row.setSupplierCode(supplier.getSupplierCode());
        row.setSupplierName(supplier.getSupplierName());
        row.setContact(supplier.getContact());
        row.setPhone(supplier.getPhone());
        row.setAddress(supplier.getAddress());
        row.setStatus(supplier.getStatus());
        row.setRemark(supplier.getRemark());
        row.setCreateBy(supplier.getCreateBy());
        row.setCreateTime(supplier.getCreateTime());
        row.setUpdateBy(supplier.getUpdateBy());
        row.setUpdateTime(supplier.getUpdateTime());
        return row;
    }
}
