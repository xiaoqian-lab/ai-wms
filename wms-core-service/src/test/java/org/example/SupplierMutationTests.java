package org.example;

import org.example.controller.SupplierController;
import org.example.entity.Supplier;
import org.example.exception.GlobalExceptionHandler;
import org.example.mapper.SupplierMapper;
import org.example.service.impl.SupplierServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import org.apache.ibatis.builder.MapperBuilderAssistant;

import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SupplierMutationTests {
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

    Supplier existing() {
        Supplier supplier = new Supplier();
        supplier.setSupplierId(1L);
        supplier.setSupplierCode("SUP001");
        supplier.setSupplierName("供应商");
        supplier.setCreateBy("original");
        supplier.setStatus(1);
        return supplier;
    }

    @Test
    void updateReturnsSupplierAndIgnoresClientAuditFields() throws Exception {
        when(mapper.selectById(1L)).thenReturn(existing());
        when(mapper.selectCount(any())).thenReturn(0L);
        mvc.perform(put("/wms/supplier/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"supplierCode\":\"SUP001\",\"supplierName\":\"供应商\",\"createBy\":\"forged\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.supplierId").value(1))
                .andExpect(jsonPath("$.data.createBy").value("original"));
        verify(mapper).update(isNull(), any(com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper.class));
    }

    @Test
    void duplicateCodeRejected() throws Exception {
        when(mapper.selectById(1L)).thenReturn(existing());
        when(mapper.selectCount(any())).thenReturn(1L);
        mvc.perform(put("/wms/supplier/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"supplierCode\":\"SUP002\",\"supplierName\":\"供应商\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40002));
    }

    @Test
    void missingResourceReturns404ForMutations() throws Exception {
        mvc.perform(delete("/wms/supplier/999")).andExpect(status().isNotFound());
        mvc.perform(put("/wms/supplier/999").contentType(MediaType.APPLICATION_JSON)
                .content("{}" )).andExpect(status().isNotFound());
        verify(mapper, never()).deleteById(any(java.io.Serializable.class));
    }

    @Test
    void deleteReturnsSuccess() throws Exception {
        when(mapper.selectById(1L)).thenReturn(existing());
        when(mapper.deleteById(1L)).thenReturn(1);
        mvc.perform(delete("/wms/supplier/1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
    @Test
    void exportDownloadsWorkbookWithFiltersAndIgnoresPagination() throws Exception {
        when(mapper.selectList(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenAnswer(invocation -> {
                    var query = (com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Supplier>) invocation.getArgument(0);
                    String sql = query.getSqlSegment();
                    org.junit.jupiter.api.Assertions.assertTrue(sql.contains("supplier_code LIKE"));
                    org.junit.jupiter.api.Assertions.assertTrue(sql.contains("supplier_name LIKE"));
                    org.junit.jupiter.api.Assertions.assertTrue(sql.contains("status ="));
                    org.junit.jupiter.api.Assertions.assertTrue(sql.contains("AND"));
                    org.junit.jupiter.api.Assertions.assertTrue(sql.contains("ORDER BY supplier_id ASC"));
                    var values = query.getParamNameValuePairs().values();
                    org.junit.jupiter.api.Assertions.assertTrue(values.contains("%SUP%"));
                    org.junit.jupiter.api.Assertions.assertTrue(values.contains("%供应%"));
                    org.junit.jupiter.api.Assertions.assertTrue(values.contains(1));
                    return java.util.List.of(existing(), existing());
                });
        var response = mvc.perform(get("/wms/supplier/export")
                        .param("supplierCode", " SUP ").param("supplierName", "供应")
                        .param("status", "1").param("pageNum", "2").param("pageSize", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString("attachment")))
                .andReturn().getResponse();
        try (var workbook = org.apache.poi.ss.usermodel.WorkbookFactory.create(
                new java.io.ByteArrayInputStream(response.getContentAsByteArray()))) {
            var sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("供应商", sheet.getSheetName());
            org.junit.jupiter.api.Assertions.assertEquals(2, sheet.getLastRowNum());
            org.junit.jupiter.api.Assertions.assertEquals("状态", sheet.getRow(0).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("启用", sheet.getRow(1).getCell(5).getStringCellValue());
        }
    }

    @Test
    void emptyExportStillContainsHeaders() throws Exception {
        when(mapper.selectList(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class)))
                .thenReturn(java.util.List.of());
        var response = mvc.perform(get("/wms/supplier/export"))
                .andExpect(status().isOk()).andReturn().getResponse();
        try (var workbook = org.apache.poi.ss.usermodel.WorkbookFactory.create(
                new java.io.ByteArrayInputStream(response.getContentAsByteArray()))) {
            var sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals(1, sheet.getPhysicalNumberOfRows());
            org.junit.jupiter.api.Assertions.assertEquals(11, sheet.getRow(0).getLastCellNum());
        }
    }

    @Test
    void invalidExportStatusReturnsJsonError() throws Exception {
        mvc.perform(get("/wms/supplier/export").param("status", "2"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40001));
        verify(mapper, never()).selectList(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class));
    }

    @Test
    void batchDeleteDeduplicatesIdsAndDeletesOnce() throws Exception {
        when(mapper.selectCount(any())).thenReturn(2L);
        when(mapper.delete(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(2);
        mvc.perform(delete("/wms/supplier/batch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierIds\":[1,2,1]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        verify(mapper).delete(argThat(query -> {
            var wrapper = (com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Supplier>) query;
            wrapper.getSqlSegment();
            return wrapper.getParamNameValuePairs().size() == 2;
        }));
    }

    @Test
    void invalidBatchIdsAreRejectedBeforeDatabaseAccess() throws Exception {
        for (String body : java.util.List.of("{}", "{\"supplierIds\":[]}",
                "{\"supplierIds\":[1,null]}", "{\"supplierIds\":[0]}", "{\"supplierIds\":[-1]}")) {
            mvc.perform(delete("/wms/supplier/batch").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40001));
        }
        var tooMany = java.util.Collections.nCopies(1001, "1");
        mvc.perform(delete("/wms/supplier/batch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierIds\":[" + String.join(",", tooMany) + "]}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(mapper);
    }

    @Test
    void missingBatchResourceDoesNotDeleteOtherSuppliers() throws Exception {
        when(mapper.selectCount(any())).thenReturn(1L);
        mvc.perform(delete("/wms/supplier/batch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"supplierIds\":[1,999]}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value(40401));
        verify(mapper, never()).delete(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class));
    }

    @Test
    void concurrentDeletionTriggersTransactionRollback() {
        var service = new SupplierServiceImpl();
        ReflectionTestUtils.setField(service, "supplierMapper", mapper);
        var transactionManager = mock(org.springframework.transaction.PlatformTransactionManager.class);
        var transaction = mock(org.springframework.transaction.TransactionStatus.class);
        when(transactionManager.getTransaction(any())).thenReturn(transaction);
        var interceptor = new org.springframework.transaction.interceptor.TransactionInterceptor(
                transactionManager, new org.springframework.transaction.annotation.AnnotationTransactionAttributeSource());
        var factory = new org.springframework.aop.framework.ProxyFactory(service);
        factory.addAdvice(interceptor);
        var proxy = (org.example.service.SupplierService) factory.getProxy();
        when(mapper.selectCount(any())).thenReturn(2L);
        when(mapper.delete(any(com.baomidou.mybatisplus.core.conditions.Wrapper.class))).thenReturn(1);
        org.junit.jupiter.api.Assertions.assertThrows(org.example.exception.SupplierException.class,
                () -> proxy.deleteSuppliers(java.util.List.of(1L, 2L)));
        verify(transactionManager).rollback(transaction);
        verify(transactionManager, never()).commit(any());
    }

}
