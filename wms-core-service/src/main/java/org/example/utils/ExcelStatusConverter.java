package org.example.utils;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;


/**
 * excel状态转换类
 * 将数据库中状态参数转换成中文
 */


public class ExcelStatusConverter implements Converter<Integer> {

    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<Integer> context) {
        // context是EasyExcel包中传入的上下文包，当前要写的值
        Integer status = context.getValue();

        if (status != null && status == 1) {
            return new WriteCellData<>("启用");
        }
        return new WriteCellData<>("停用");
    }

    /**
     * 导入Excel时调用，将表中的单元格的内容转换为Java的数字
     */
    @Override
    public Integer convertToJavaData(ReadConverterContext<?> context) {
        // 先拿到excel中的字符串数据（启用/停用，0/1）
        ReadCellData<?> cellData = context.getReadCellData();
        String value;
        if (cellData.getType() == CellDataTypeEnum.NUMBER) {
            // 数字型单元个，取对应的数字转换为字符串，并去掉可能的小数点
            value = cellData.getNumberValue().stripTrailingZeros().toPlainString();
        } else {
            // 字符串单元格
            value = cellData.getStringValue() == null ? "" : cellData.getStringValue().trim();
        }
        if ("启用".equals(value) || "1".equals(value)) {
            return 1;
        }
        return 0;
    }
}
