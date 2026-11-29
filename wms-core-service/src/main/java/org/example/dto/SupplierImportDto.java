package org.example.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/** Excel导入行，状态保留原文以便逐行校验。 */
@Data
@ExcelIgnoreUnannotated
public class SupplierImportDto {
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
    @ExcelProperty(value = "状态", index = 5)
    private String status;
    @ExcelProperty(value = "备注", index = 6)
    private String remark;
    @ExcelIgnore
    private Integer rowNumber;
}
