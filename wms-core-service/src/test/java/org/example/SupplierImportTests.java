package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.example.controller.SupplierController;
import org.example.entity.Supplier;
import org.example.exception.GlobalExceptionHandler;
import org.example.mapper.SupplierMapper;
import org.example.service.impl.SupplierServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

class SupplierImportTests {
    SupplierMapper mapper;
    MockMvc mvc;

    @BeforeEach
    void setup() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), Supplier.class);
        mapper = mock(SupplierMapper.class);
        var service = new SupplierServiceImpl();
        ReflectionTestUtils.setField(service, "supplierMapper", mapper);
        mvc = MockMvcBuilders.standaloneSetup(new SupplierController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    byte[] template() throws Exception {
        return mvc.perform(get("/wms/supplier/importTemplate")).andReturn().getResponse().getContentAsByteArray();
    }

    MockMultipartFile file(byte[] bytes) {
        return new MockMultipartFile("file", "suppliers.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", bytes);
    }

    @Test
    void downloadsTemplateAndImportsSupplierSheet() throws Exception {
        when(mapper.selectCount(any())).thenReturn(0L);
        when(mapper.insert(any(Supplier.class))).thenReturn(1);
        mvc.perform(multipart("/wms/supplier/import").file(file(template())))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(1))
                .andExpect(jsonPath("$.data.failed").value(0));
        verify(mapper).insert(argThat((Supplier supplier) -> "DEMO_SUP001".equals(supplier.getSupplierCode())
                && supplier.getStatus() == 1 && supplier.getCreateTime() == null));
    }

    @Test
    void importsValidRowsAndReportsPhysicalRowNumbersForAllFailures() throws Exception {
        byte[] bytes;
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(template()))) {
            var sheet = workbook.getSheet("供应商");
            String[][] data = {
                    {" SUP001 ", "供应商一", "张三", "0012345", "地址", "启用"},
                    {"SUP002", ""},
                    {"SUP001", "文件中重复"},
                    {"EXIST", "数据库重复"},
                    {"BAD", "状态错误", "", "", "", "无效状态"},
                    {"SUP003", "供应商三", "", "", "", "0"},
                    {},
                    {"", "没有编码"}
            };
            for (int i = 0; i < data.length; i++) {
                var row = sheet.createRow(i + 1);
                for (int j = 0; j < data[i].length; j++) row.createCell(j).setCellValue(data[i][j]);
            }
            var output = new ByteArrayOutputStream();
            workbook.write(output);
            bytes = output.toByteArray();
        }
        when(mapper.selectCount(any())).thenAnswer(invocation -> {
            var query = (LambdaQueryWrapper<Supplier>) invocation.getArgument(0);
            query.getSqlSegment();
            return query.getParamNameValuePairs().containsValue("EXIST") ? 1L : 0L;
        });
        when(mapper.insert(any(Supplier.class))).thenReturn(1);
        mvc.perform(multipart("/wms/supplier/import").file(file(bytes)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(2))
                .andExpect(jsonPath("$.data.failed").value(5))
                .andExpect(jsonPath("$.data.errors[0]").value(org.hamcrest.Matchers.containsString("第3行")))
                .andExpect(jsonPath("$.data.errors[1]").value(org.hamcrest.Matchers.containsString("文件中重复")))
                .andExpect(jsonPath("$.data.errors[4]").value(org.hamcrest.Matchers.containsString("第9行")));
        verify(mapper, times(2)).insert(any(Supplier.class));
        verify(mapper).insert(argThat((Supplier supplier) -> "SUP003".equals(supplier.getSupplierCode()) && supplier.getStatus() == 0));
    }

    @Test
    void emptyOrCorruptFileReturns400() throws Exception {
        mvc.perform(multipart("/wms/supplier/import").file(file(new byte[0])))
                .andExpect(status().isBadRequest());
        mvc.perform(multipart("/wms/supplier/import").file(file("not excel".getBytes())))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(mapper);
    }

    @Test
    void headerOnlyAndWrongHeaderDoNotInsert() throws Exception {
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(template()))) {
            var sheet = workbook.getSheet("供应商");
            sheet.removeRow(sheet.getRow(1));
            var output = new ByteArrayOutputStream();
            workbook.write(output);
            mvc.perform(multipart("/wms/supplier/import").file(file(output.toByteArray())))
                    .andExpect(status().isBadRequest());
            sheet.getRow(0).getCell(0).setCellValue("错误表头");
            output.reset();
            workbook.write(output);
            mvc.perform(multipart("/wms/supplier/import").file(file(output.toByteArray())))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(mapper);
    }
    @Test
    void missingFileAndOversizedFileReturnUsefulErrors() throws Exception {
        mvc.perform(multipart("/wms/supplier/import"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40001));
        mvc.perform(multipart("/wms/supplier/import").file(file(new byte[5 * 1024 * 1024 + 1])))
                .andExpect(status().isPayloadTooLarge()).andExpect(jsonPath("$.code").value(41301));
        verifyNoInteractions(mapper);
    }

    @Test
    void missingSupplierSheetAndTinyCorruptFileReturn400() throws Exception {
        mvc.perform(multipart("/wms/supplier/import").file(file(new byte[]{1,2,3})))
                .andExpect(status().isBadRequest());
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(template()))) {
            workbook.removeSheetAt(workbook.getSheetIndex("供应商"));
            var output = new ByteArrayOutputStream();
            workbook.write(output);
            mvc.perform(multipart("/wms/supplier/import").file(file(output.toByteArray())))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("供应商工作表")));
        }
        verifyNoInteractions(mapper);
    }

}
