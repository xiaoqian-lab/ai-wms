package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.example.controller.GoodsController;
import org.example.entity.Goods;
import org.example.entity.GoodsCategory;
import org.example.exception.GlobalExceptionHandler;
import org.example.mapper.GoodsMapper;
import org.example.mapper.GoodsCategoryMapper;
import org.example.service.InventoryService;
import org.example.vo.InventorySumVo;
import org.example.service.impl.GoodsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GoodsTests {
    GoodsMapper mapper;
    GoodsCategoryMapper categories;
    InventoryService inventoryService;
    MockMvc mvc;
    AtomicReference<Goods> inserted;

    @BeforeEach
    void setup() {
        for (var type : List.of(Goods.class, GoodsCategory.class)) {
            TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), type);
        }
        mapper = mock(GoodsMapper.class);
        categories = mock(GoodsCategoryMapper.class);
        when(categories.selectById(13L)).thenReturn(category(13, 1));
        when(categories.selectList(any())).thenReturn(List.of(category(1, 0), category(13, 1), category(27, 13), category(28, 0)));
        inserted = new AtomicReference<>();
        when(mapper.insert(any(Goods.class))).thenAnswer(call -> {
            Goods goods = call.getArgument(0); goods.setGoodsId(1L); inserted.set(goods); return 1;
        });
        when(mapper.selectById(1L)).thenAnswer(call -> inserted.get());
        inventoryService = mock(InventoryService.class);
        var service = new GoodsServiceImpl(mapper, categories, inventoryService);
        mvc = MockMvcBuilders.standaloneSetup(new GoodsController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    private GoodsCategory category(long id, long parentId) {
        var category = new GoodsCategory();
        category.setCategoryId(id); category.setParentId(parentId); category.setCategoryName("分类" + id);
        return category;
    }

    private String body(String extra) {
        return "{\"goodsCode\":\" G001 \",\"goodsName\":\" 商品甲 \",\"categoryId\":13" + extra + "}";
    }

    @Test
    void detailMissingAndInvalidIdsReturnExpectedErrors() throws Exception {
        mvc.perform(get("/wms/goods/99")).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value(40404));
        mvc.perform(get("/wms/goods/0")).andExpect(status().isBadRequest());
        mvc.perform(get("/wms/goods").param("pageSize", "101")).andExpect(status().isBadRequest());
    }

    @Test
    void emptyPageAndPublicFieldsMatchContract() throws Exception {
        when(mapper.selectPage(any(Page.class), any())).thenAnswer(call -> call.getArgument(0));
        mvc.perform(get("/wms/goods")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isEmpty()).andExpect(jsonPath("$.data.total").value(0));
        var row = new Goods(); row.setGoodsId(1L); row.setGoodsCode("G1"); row.setGoodsName("商品");
        row.setCategoryId(13L); row.setMinStock(0); row.setCategoryIds(List.of(13L, 27L));
        when(mapper.selectPage(any(Page.class), any())).thenAnswer(call -> {
            Page<Goods> page = call.getArgument(0); page.setTotal(1); page.setRecords(List.of(row)); return page;
        });
        var sum = new InventorySumVo(); sum.setGoodsId(1L); sum.setTotalQty(20L); sum.setAvailableQty(17L);
        when(inventoryService.selectInventorySumByGoodsIds(List.of(1L))).thenReturn(List.of(sum));
        mvc.perform(get("/wms/goods")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records[0].categoryId").value(13))
                .andExpect(jsonPath("$.data.records[0].minStock").value(0))
                .andExpect(jsonPath("$.data.records[0].totalQty").value(20))
                .andExpect(jsonPath("$.data.records[0].availableQty").value(17))
                .andExpect(jsonPath("$.data.records[0].categoryIds").doesNotExist());
    }

    @Test
    void createTrimsFieldsDefaultsStockAndIgnoresForgedAuditFields() throws Exception {
        mvc.perform(post("/wms/goods").contentType("application/json")
                        .content(body(",\"goodsId\":99,\"createBy\":\"forged\",\"status\":0")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.goodsCode").value("G001"))
                .andExpect(jsonPath("$.data.goodsName").value("商品甲"))
                .andExpect(jsonPath("$.data.goodsId").value(1)).andExpect(jsonPath("$.data.minStock").value(0))
                .andExpect(jsonPath("$.data.maxStock").isEmpty()).andExpect(jsonPath("$.data.status").value(0))
                .andExpect(jsonPath("$.data.createBy").isEmpty());
        assertNull(inserted.get().getCreateTime());
    }

    @Test
    void createRejectsMissingCategoryInvalidStockAndDuplicates() throws Exception {
        mvc.perform(post("/wms/goods").contentType("application/json").content(body(",\"minStock\":-1")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/wms/goods").contentType("application/json").content(body(",\"minStock\":10,\"maxStock\":5")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/wms/goods").contentType("application/json").content(body("").replace("13", "999")))
                .andExpect(status().isBadRequest());
        when(mapper.selectCount(any())).thenReturn(1L);
        mvc.perform(post("/wms/goods").contentType("application/json").content(body("")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40005));
        verify(mapper, never()).insert(any(Goods.class));
    }

    @Test
    void updateCanClearMaxStockAndDoesNotOverwriteAuditFields() throws Exception {
        var old = new Goods(); old.setGoodsId(1L); old.setMaxStock(100); inserted.set(old);
        when(mapper.update(isNull(), any())).thenAnswer(call -> {
            LambdaUpdateWrapper<Goods> update = call.getArgument(1);
            String sql = update.getSqlSet();
            assertTrue(sql.contains("max_stock="));
            assertTrue(update.getParamNameValuePairs().containsValue(null));
            assertFalse(sql.contains("create_by")); assertFalse(sql.contains("create_time"));
            return 1;
        });
        mvc.perform(put("/wms/goods/1").contentType("application/json").content(body(",\"maxStock\":null")))
                .andExpect(status().isOk());
        verify(mapper).update(isNull(), any());
    }

    @Test
    void singleAndMultipleDeletesUseSameArrayEndpointAndValidateWholeBatch() throws Exception {
        when(mapper.selectCount(any())).thenReturn(1L);
        when(mapper.delete(any())).thenReturn(1);
        mvc.perform(delete("/wms/goods/1")).andExpect(status().isOk());
        when(mapper.selectCount(any())).thenReturn(2L);
        when(mapper.delete(any())).thenReturn(2);
        mvc.perform(delete("/wms/goods/1,2,2")).andExpect(status().isOk());
        clearInvocations(mapper);
        when(mapper.selectCount(any())).thenReturn(1L);
        mvc.perform(delete("/wms/goods/1,99")).andExpect(status().isNotFound());
        mvc.perform(delete("/wms/goods/0,1")).andExpect(status().isBadRequest());
        verify(mapper, never()).delete(any());
    }

    @Test
    void filteredListAndExportShareDescendantScopeAndStableSort() throws Exception {
        when(mapper.selectPage(any(Page.class), any())).thenAnswer(call -> {
            assertGoodsQuery(call.getArgument(1)); return call.getArgument(0);
        });
        when(mapper.selectList(any())).thenAnswer(call -> { assertGoodsQuery(call.getArgument(0)); return List.of(); });
        var request = get("/wms/goods").param("categoryId", "13").param("goodsName", " 商品 ").param("status", "0");
        mvc.perform(request).andExpect(status().isOk());
        var response = mvc.perform(get("/wms/goods/export").param("categoryId", "13").param("goodsName", " 商品 ").param("status", "0"))
                .andExpect(status().isOk()).andReturn().getResponse();
        try (var book = WorkbookFactory.create(new ByteArrayInputStream(response.getContentAsByteArray()))) {
            assertEquals("商品编码", book.getSheet("商品").getRow(0).getCell(0).getStringCellValue());
            assertEquals(0, book.getSheet("商品").getLastRowNum());
        }
    }

    private void assertGoodsQuery(LambdaQueryWrapper<Goods> query) {
        String sql = query.getSqlSegment();
        assertTrue(sql.contains("category_id IN")); assertTrue(sql.contains("goods_name LIKE"));
        assertTrue(sql.contains("ORDER BY goods_id ASC"));
        var params = query.getParamNameValuePairs().values();
        assertTrue(params.contains(13L)); assertTrue(params.contains(27L));
        assertFalse(params.contains(28L)); assertTrue(params.contains("%商品%")); assertTrue(params.contains(0));
    }

    private byte[] template() throws Exception {
        return mvc.perform(get("/wms/goods/importTemplate")).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
    }

    @Test
    void templateImportsWithRowFailuresAndDoesNotLoseValidRows() throws Exception {
        byte[] bytes;
        try (var book = WorkbookFactory.create(new ByteArrayInputStream(template()))) {
            assertNotNull(book.getSheet("填写说明"));
            var sheet = book.getSheet("商品");
            String[][] rows = {
                    {"G1", "商品一", "13", "型号", "个", "10", "100", "启用"},
                    {"G1", "重复", "13"}, {"G2", "无效分类", "999"},
                    {"G3", "无效库存", "13", "", "", "1.5"},
                    {"G4", "上限太低", "13", "", "", "10", "5"},
                    {"G5", "商品五", "13", "", "", "0", "", "0"},
                    {"G6", "无效状态", "13", "", "", "", "", "无效"},
                    {"G7", "分类溢出", "99999999999999999999999999"}
            };
            for (int i = 0; i < rows.length; i++) {
                var row = sheet.createRow(i + 1);
                for (int j = 0; j < rows[i].length; j++) row.createCell(j).setCellValue(rows[i][j]);
            }
            var out = new ByteArrayOutputStream(); book.write(out); bytes = out.toByteArray();
        }
        mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", "goods.xlsx", "application/octet-stream", bytes)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(2))
                .andExpect(jsonPath("$.data.failed").value(6))
                .andExpect(jsonPath("$.data.errors[0]").value(org.hamcrest.Matchers.containsString("第3行")));
        verify(mapper, times(2)).insert(any(Goods.class));
        assertEquals(0, inserted.get().getStatus()); assertNull(inserted.get().getMaxStock());
    }

    @Test
    void corruptEmptyOversizedAndWrongHeaderImportsAreRejected() throws Exception {
        for (byte[] bytes : List.of(new byte[0], "bad excel".getBytes(), new byte[5 * 1024 * 1024 + 1])) {
            mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", bytes)))
                    .andExpect(status().is4xxClientError());
        }
        try (var book = WorkbookFactory.create(new ByteArrayInputStream(template()))) {
            var sheet = book.getSheet("商品"); sheet.getRow(0).getCell(0).setCellValue("错误表头");
            var out = new ByteArrayOutputStream(); book.write(out);
            mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", out.toByteArray())))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(mapper);
    }

    @Test
    void exportedWorkbookKeepsCategoryStockAndStatusAndCanBeImported() throws Exception {
        var goods = new Goods(); goods.setGoodsCode("EXPORT1"); goods.setGoodsName("导出商品");
        goods.setCategoryId(13L); goods.setMinStock(10); goods.setMaxStock(null); goods.setStatus(0);
        when(mapper.selectList(any())).thenReturn(List.of(goods));
        byte[] bytes = mvc.perform(get("/wms/goods/export")).andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".xlsx")))
                .andReturn().getResponse().getContentAsByteArray();
        try (var book = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            var row = book.getSheet("商品").getRow(1);
            assertEquals("EXPORT1", row.getCell(0).getStringCellValue());
            assertEquals(13, row.getCell(2).getNumericCellValue());
            assertEquals("停用", row.getCell(7).getStringCellValue());
            assertEquals("分类13", row.getCell(9).getStringCellValue());
        }
        mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", bytes)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(1));
        assertNull(inserted.get().getMaxStock()); assertEquals(0, inserted.get().getStatus());
    }

    @Test
    void xlsTemplateIsAcceptedAndHeaderOnlyOrMissingSheetIsRejected() throws Exception {
        try (var book = new org.apache.poi.hssf.usermodel.HSSFWorkbook()) {
            var sheet = book.createSheet("商品");
            String[] names = {"商品编码", "商品名称", "分类ID", "规格型号", "基本单位", "安全库存下限", "库存上限", "状态", "备注"};
            var head = sheet.createRow(0);
            for (int i = 0; i < names.length; i++) head.createCell(i).setCellValue(names[i]);
            var out = new ByteArrayOutputStream(); book.write(out);
            mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", out.toByteArray())))
                    .andExpect(status().isBadRequest());
            var row = sheet.createRow(1); row.createCell(0).setCellValue("XLS001");
            row.createCell(1).setCellValue("旧版Excel"); row.createCell(2).setCellValue(13);
            out.reset(); book.write(out);
            mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", out.toByteArray())))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(1));
            book.setSheetName(0, "错误页"); out.reset(); book.write(out);
            mvc.perform(multipart("/wms/goods/import").file(new MockMultipartFile("file", out.toByteArray())))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(multipart("/wms/goods/import")).andExpect(status().isBadRequest());
    }

    @Test
    void concurrentDuplicateCodeReturnsGoodsError() throws Exception {
        when(mapper.insert(any(Goods.class))).thenThrow(new org.springframework.dao.DuplicateKeyException("uk_goods_code"));
        mvc.perform(post("/wms/goods").contentType("application/json").content(body("")))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40005));
    }
}
