package org.example;

import org.example.controller.GoodsCategoryController;
import org.example.entity.GoodsCategory;
import org.example.enums.BaseCode;
import org.example.exception.GlobalExceptionHandler;
import org.example.exception.GoodsCategoryException;
import org.example.service.GoodsCategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.AdditionalMatchers.aryEq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class GoodsCategoryControllerTests {
    private GoodsCategoryService service;
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        service = mock(GoodsCategoryService.class);
        mvc = MockMvcBuilders.standaloneSetup(new GoodsCategoryController(service))
                .setControllerAdvice(new GlobalExceptionHandler()).build();
    }

    private GoodsCategory category() {
        var category = new GoodsCategory();
        category.setCategoryId(1L);
        category.setParentId(0L);
        category.setCategoryName("电子产品");
        category.setSort(1);
        return category;
    }

    @Test
    void listBindsFiltersAndReturnsEmptyArray() throws Exception {
        when(service.listGoodsCategories(any())).thenReturn(List.of());
        mvc.perform(get("/wms/goodsCategory").param("parentId", "0").param("categoryName", "电子"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").isEmpty()).andExpect(jsonPath("$.data").isArray());
        verify(service).listGoodsCategories(argThat(filter -> Long.valueOf(0).equals(filter.getParentId())
                && "电子".equals(filter.getCategoryName())));
    }

    @Test
    void detailReturnsCategoryFieldsAndChildren() throws Exception {
        when(service.selectGoodsCategoryById(1L)).thenReturn(category());
        mvc.perform(get("/wms/goodsCategory/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.categoryId").value(1))
                .andExpect(jsonPath("$.data.parentId").value(0))
                .andExpect(jsonPath("$.data.categoryName").value("电子产品"))
                .andExpect(jsonPath("$.data.sort").value(1))
                .andExpect(jsonPath("$.data.children").isArray())
                .andExpect(jsonPath("$.data.status").doesNotExist())
                .andExpect(jsonPath("$.data.updateTime").doesNotExist());
    }

    @Test
    void missingDetailReturns404() throws Exception {
        when(service.selectGoodsCategoryById(99L))
                .thenThrow(new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NOT_FOUND));
        mvc.perform(get("/wms/goodsCategory/99"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value(40403));
    }

    @Test
    void createAndUpdateBindJsonAndUsePathId() throws Exception {
        when(service.insertGoodsCategory(any())).thenReturn(category());
        when(service.updateGoodsCategory(eq(1L), any())).thenReturn(category());
        mvc.perform(post("/wms/goodsCategory").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryName\":\"电子产品\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.categoryId").value(1));
        verify(service).insertGoodsCategory(argThat(input -> "电子产品".equals(input.getCategoryName())));
        mvc.perform(put("/wms/goodsCategory/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryId\":99,\"categoryName\":\"电子产品\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.categoryId").value(1));
        verify(service).updateGoodsCategory(eq(1L), any());
    }

    @Test
    void deleteRoutesBindSingleAndBatchIds() throws Exception {
        mvc.perform(delete("/wms/goodsCategory/1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        verify(service).deleteGoodsCategory(aryEq(new Long[]{1L}));
        mvc.perform(delete("/wms/goodsCategory/batch").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryIds\":[2,3]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(0));
        verify(service).deleteGoodsCategory(aryEq(new Long[]{2L, 3L}));
    }

    @Test
    void duplicateNameReturns400() throws Exception {
        when(service.insertGoodsCategory(any()))
                .thenThrow(new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NAME_EXISTS));
        mvc.perform(post("/wms/goodsCategory").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"categoryName\":\"电子产品\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value(40004));
    }
}
