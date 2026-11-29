package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.entity.GoodsCategory;
import org.example.enums.BaseCode;
import org.example.exception.GoodsCategoryException;
import org.example.mapper.GoodsCategoryMapper;
import org.example.service.impl.GoodsCategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class GoodsCategoryServiceTests {
    private GoodsCategoryMapper mapper;
    private GoodsCategoryServiceImpl service;

    @BeforeEach
    void setup() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), GoodsCategory.class);
        mapper = mock(GoodsCategoryMapper.class);
        service = new GoodsCategoryServiceImpl(mapper);
    }

    private GoodsCategory category(long id, long parentId) {
        var category = new GoodsCategory();
        category.setCategoryId(id);
        category.setParentId(parentId);
        category.setCategoryName("分类");
        return category;
    }

    @Test
    void missingDetailUsesNotFoundCode() {
        var error = assertThrows(GoodsCategoryException.class, () -> service.selectGoodsCategoryById(1L));
        assertEquals(BaseCode.GOODS_CATEGORY_NOT_FOUND, error.getBaseCode());
    }

    @Test
    void categoryReferencedByGoodsReturnsBusinessError() {
        when(mapper.selectCount(any())).thenReturn(1L, 0L);
        when(mapper.delete(any())).thenThrow(new org.springframework.dao.DataIntegrityViolationException("fk_goods_category"));
        var error = assertThrows(GoodsCategoryException.class, () -> service.deleteGoodsCategory(new Long[]{13L}));
        assertEquals(BaseCode.GOODS_CATEGORY_HAS_GOODS, error.getBaseCode());
    }

    @Test
    void insertIgnoresClientGeneratedFieldsAndReadsDatabaseDefaults() {
        var input = category(99, 0);
        input.setParentId(null);
        input.setCreateTime(LocalDateTime.of(2000, 1, 1, 0, 0));
        input.setCategoryName("  分类  ");
        var saved = category(1, 0);
        saved.setCreateTime(LocalDateTime.now());
        when(mapper.insert(any(GoodsCategory.class))).thenAnswer(call -> {
            GoodsCategory record = call.getArgument(0);
            assertNull(record.getCategoryId());
            assertNull(record.getCreateTime());
            assertEquals("分类", record.getCategoryName());
            assertEquals(0, record.getSort());
            assertEquals(0L, record.getParentId());
            record.setCategoryId(1L);
            return 1;
        });
        when(mapper.selectById(1L)).thenReturn(saved);
        assertSame(saved, service.insertGoodsCategory(input));
    }

    @Test
    void missingParentPreventsInsert() {
        assertThrows(GoodsCategoryException.class, () -> service.insertGoodsCategory(category(1, 99)));
        verify(mapper, never()).insert(any(GoodsCategory.class));
    }

    @Test
    void duplicateRootNameIsRejectedWithMissingParentId() {
        var input = category(99, 0);
        input.setParentId(null);
        input.setCategoryName("  分类  ");
        when(mapper.selectCount(any())).thenAnswer(call -> {
            LambdaQueryWrapper<GoodsCategory> query = call.getArgument(0);
            assertTrue(query.getSqlSegment().contains("parent_id ="));
            assertTrue(query.getSqlSegment().contains("category_name ="));
            assertTrue(query.getParamNameValuePairs().containsValue(0L));
            assertTrue(query.getParamNameValuePairs().containsValue("分类"));
            return 1L;
        });
        var error = assertThrows(GoodsCategoryException.class, () -> service.insertGoodsCategory(input));
        assertEquals(BaseCode.GOODS_CATEGORY_NAME_EXISTS, error.getBaseCode());
        verify(mapper, never()).insert(any(GoodsCategory.class));
    }

    @Test
    void updateRejectsDuplicateNameInTargetParent() {
        when(mapper.selectById(1L)).thenReturn(category(1, 0));
        when(mapper.selectById(2L)).thenReturn(category(2, 0));
        when(mapper.selectCount(any())).thenAnswer(call -> {
            LambdaQueryWrapper<GoodsCategory> query = call.getArgument(0);
            String sql = query.getSqlSegment();
            assertTrue(sql.contains("parent_id ="));
            assertTrue(sql.contains("category_name ="));
            assertTrue(sql.contains("category_id <>"));
            assertTrue(query.getParamNameValuePairs().containsValue(2L));
            assertTrue(query.getParamNameValuePairs().containsValue(1L));
            return 1L;
        });
        var error = assertThrows(GoodsCategoryException.class,
                () -> service.updateGoodsCategory(1L, category(1, 2)));
        assertEquals(BaseCode.GOODS_CATEGORY_NAME_EXISTS, error.getBaseCode());
        verify(mapper, never()).update(isNull(), any());
    }

    @Test
    void updateAllowsOwnNameAndDefaultsMissingParentToRoot() {
        var input = category(1, 0);
        input.setParentId(null);
        when(mapper.selectById(1L)).thenReturn(category(1, 0));
        when(mapper.selectCount(any())).thenReturn(0L);
        when(mapper.update(isNull(), any())).thenAnswer(call -> {
            LambdaUpdateWrapper<GoodsCategory> update = call.getArgument(1);
            assertTrue(update.getSqlSet().contains("parent_id="));
            assertTrue(update.getParamNameValuePairs().containsValue(0L));
            return 1;
        });
        assertNotNull(service.updateGoodsCategory(1L, input));
    }

    @Test
    void updateRejectsSelfAsParent() {
        when(mapper.selectById(1L)).thenReturn(category(1, 0));
        assertThrows(GoodsCategoryException.class,
                () -> service.updateGoodsCategory(1L, category(1, 1)));
        verify(mapper, never()).update(isNull(), any());
    }

    @Test
    void movingUnderDescendantIsRejected() {
        when(mapper.selectById(1L)).thenReturn(category(1, 0));
        when(mapper.selectById(2L)).thenReturn(category(2, 1));
        var error = assertThrows(GoodsCategoryException.class,
                () -> service.updateGoodsCategory(1L, category(1, 2)));
        assertEquals(BaseCode.INVALID_ARGUMENT, error.getBaseCode());
        verify(mapper, never()).update(isNull(), any());
    }

    @Test
    void childrenPreventBatchDeletion() {
        when(mapper.selectCount(any())).thenReturn(2L, 1L);
        var error = assertThrows(GoodsCategoryException.class,
                () -> service.deleteGoodsCategory(new Long[]{1L, 2L}));
        assertEquals(BaseCode.GOODS_CATEGORY_HAS_CHILDREN, error.getBaseCode());
        verify(mapper, never()).delete(any());
    }

    @Test
    void missingMemberPreventsEntireBatchDeletion() {
        when(mapper.selectCount(any())).thenReturn(1L);
        assertThrows(GoodsCategoryException.class, () -> service.deleteGoodsCategory(new Long[]{1L, 2L}));
        verify(mapper, never()).delete(any());
    }

    @Test
    void leafDeletionDeduplicatesIds() {
        when(mapper.selectCount(any())).thenReturn(1L, 0L);
        when(mapper.delete(any())).thenReturn(1);
        assertDoesNotThrow(() -> service.deleteGoodsCategory(new Long[]{1L, 1L}));
        verify(mapper).delete(any());
    }

    @Test
    void invalidInputsAreRejectedBeforeDatabaseAccess() {
        assertThrows(GoodsCategoryException.class, () -> service.deleteGoodsCategory(new Long[]{null}));
        assertThrows(GoodsCategoryException.class, () -> service.deleteGoodsCategory(new Long[]{}));
        assertThrows(GoodsCategoryException.class, () -> service.insertGoodsCategory(null));
        var input = category(1, 0);
        input.setCategoryName(" ");
        assertThrows(GoodsCategoryException.class, () -> service.insertGoodsCategory(input));
        verifyNoInteractions(mapper);
    }
}
