package org.example;

import com.alibaba.excel.EasyExcel;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.example.entity.Supplier;
import org.example.vo.SupplierExportVo;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupplierExportTests {
    @Test
    void writesOrderedColumnsWithChineseStatusAndFormattedDates() throws Exception {
        Supplier supplier = new Supplier();
        supplier.setSupplierId(123L);
        supplier.setSupplierCode("SUP001");
        supplier.setSupplierName("测试供应商");
        supplier.setPhone("00123456789");
        supplier.setStatus(1);
        supplier.setCreateTime(LocalDateTime.of(2026, 11, 29, 9, 30, 0));
        SupplierExportVo enabled = SupplierExportVo.fromSupplier(supplier);
        supplier.setStatus(0);
        SupplierExportVo disabled = SupplierExportVo.fromSupplier(supplier);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        EasyExcel.write(output, SupplierExportVo.class).sheet("供应商")
                .doWrite(List.of(enabled, disabled));

        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(output.toByteArray()))) {
            var sheet = workbook.getSheetAt(0);
            var header = sheet.getRow(0);
            assertEquals(11, header.getLastCellNum());
            assertEquals("供应商编码", header.getCell(0).getStringCellValue());
            assertEquals("状态", header.getCell(5).getStringCellValue());
            assertEquals("更新时间", header.getCell(10).getStringCellValue());
            assertEquals("SUP001", sheet.getRow(1).getCell(0).getStringCellValue());
            assertEquals("00123456789", sheet.getRow(1).getCell(3).getStringCellValue());
            assertEquals("启用", sheet.getRow(1).getCell(5).getStringCellValue());
            assertEquals("停用", sheet.getRow(2).getCell(5).getStringCellValue());
            assertEquals("2026-11-29 09:30:00", new org.apache.poi.ss.usermodel.DataFormatter().formatCellValue(sheet.getRow(1).getCell(8)));
        }
    }
}
