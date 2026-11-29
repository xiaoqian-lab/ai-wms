package org.example.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;
import org.example.entity.Customer;
import org.example.utils.ExcelStatusConverter;

import java.time.LocalDateTime;

/**
 * 客户 Excel 导出行
 */
@Data
@ExcelIgnoreUnannotated
public class CustomerExportVo {


    @ExcelProperty(value = "客户名称", index = 0)
    private String customerName;

    @ExcelProperty(value = "联系人", index = 1)
    private String contact;

    @ExcelProperty(value = "联系电话", index = 2)
    private String phone;

    @ExcelProperty(value = "地址", index = 3)
    private String address;

    @ExcelProperty(value = "状态", index = 4, converter = ExcelStatusConverter.class)
    private Integer status;

    @ExcelProperty(value = "备注", index = 5)
    private String remark;

    @ExcelProperty(value = "创建人", index = 6)
    private String createBy;

    @ExcelProperty(value = "创建时间", index = 7)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @ExcelProperty(value = "更新人", index = 8)
    private String updateBy;

    @ExcelProperty(value = "更新时间", index = 9)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    public static CustomerExportVo fromCustomer(Customer customer) {
        CustomerExportVo row = new CustomerExportVo();
        row.setCustomerName(customer.getCustomerName());
        row.setContact(customer.getContact());
        row.setPhone(customer.getPhone());
        row.setAddress(customer.getAddress());
        row.setStatus(customer.getStatus());
        row.setRemark(customer.getRemark());
        row.setCreateBy(customer.getCreateBy());
        row.setCreateTime(customer.getCreateTime());
        row.setUpdateBy(customer.getUpdateBy());
        row.setUpdateTime(customer.getUpdateTime());
        return row;
    }
}
