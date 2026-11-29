package org.example.service.impl;

import org.example.entity.GoodsCategory;
import org.example.service.GoodsCategoryService;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.example.enums.BaseCode;
import org.example.exception.GoodsCategoryException;
import org.example.mapper.GoodsCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;


@Service
@RequiredArgsConstructor
public class GoodsCategoryServiceImpl implements GoodsCategoryService {
    private final GoodsCategoryMapper goodsCategoryMapper;

    @Override
    public List<GoodsCategory> listGoodsCategories(GoodsCategory category) {
        var query = Wrappers.lambdaQuery(GoodsCategory.class);
        if (category != null) {
            query.eq(category.getCategoryId() != null, GoodsCategory::getCategoryId, category.getCategoryId())
                    .eq(category.getParentId() != null, GoodsCategory::getParentId, category.getParentId());
            if (StrUtil.isNotBlank(category.getCategoryName())) {
                query.like(GoodsCategory::getCategoryName, StrUtil.trim(category.getCategoryName()));
            }
        }
        return goodsCategoryMapper.selectList(query.orderByAsc(GoodsCategory::getSort)
                .orderByAsc(GoodsCategory::getCategoryId));
    }

    @Override
    public GoodsCategory selectGoodsCategoryById(Long id) {
        validateId(id);
        GoodsCategory category = goodsCategoryMapper.selectById(id);
        if (category == null) {
            throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NOT_FOUND);
        }
        return category;
    }

    @Override
    @Transactional
    public GoodsCategory insertGoodsCategory(GoodsCategory category) {
        GoodsCategory record = editableFields(category);
        validateParent(null, record.getParentId());
        validateNameUnique(null, record);
        goodsCategoryMapper.insert(record);
        return selectGoodsCategoryById(record.getCategoryId());
    }

    @Override
    @Transactional
    public GoodsCategory updateGoodsCategory(Long id, GoodsCategory category) {
        selectGoodsCategoryById(id);
        GoodsCategory record = editableFields(category);
        validateParent(id, record.getParentId());
        validateNameUnique(id, record);
        var update = Wrappers.lambdaUpdate(GoodsCategory.class)
                .eq(GoodsCategory::getCategoryId, id)
                .set(GoodsCategory::getParentId, record.getParentId())
                .set(GoodsCategory::getCategoryName, record.getCategoryName())
                .set(GoodsCategory::getSort, record.getSort())
                .set(GoodsCategory::getRemark, record.getRemark());
        if (goodsCategoryMapper.update(null, update) == 0) {
            throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NOT_FOUND);
        }
        return selectGoodsCategoryById(id);
    }

    @Override
    @Transactional
    public void deleteGoodsCategory(Long[] ids) {
        if (ids == null || ids.length == 0) {
            throw invalid("请选择需要删除的分类");
        }
        Arrays.stream(ids).forEach(this::validateId);
        var uniqueIds = new LinkedHashSet<>(Arrays.asList(ids));
        long found = goodsCategoryMapper.selectCount(Wrappers.lambdaQuery(GoodsCategory.class)
                .in(GoodsCategory::getCategoryId, uniqueIds));
        if (found != uniqueIds.size()) {
            throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NOT_FOUND);
        }
        if (goodsCategoryMapper.selectCount(Wrappers.lambdaQuery(GoodsCategory.class)
                .in(GoodsCategory::getParentId, uniqueIds)) > 0) {
            throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_HAS_CHILDREN);
        }
        try {
            if (goodsCategoryMapper.delete(Wrappers.lambdaQuery(GoodsCategory.class)
                    .in(GoodsCategory::getCategoryId, uniqueIds)) != uniqueIds.size()) {
                throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NOT_FOUND, "分类数据已发生变化，请刷新后重试");
            }
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            // 商品表通过外键引用分类，数据库同时防止并发新增商品时误删分类。
            throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_HAS_GOODS);
        }
    }

    private GoodsCategory editableFields(GoodsCategory input) {
        if (input == null || StrUtil.isBlank(input.getCategoryName())) {
            throw invalid("分类名称不能为空");
        }
        String name = StrUtil.trim(input.getCategoryName());
        String remark = StrUtil.trim(input.getRemark());
        if (name.length() > 100 || (remark != null && remark.length() > 500)) {
            throw invalid("分类名称不能超过100个字符，备注不能超过500个字符");
        }
        if (input.getSort() != null && input.getSort() < 0) {
            throw invalid("显示排序不能为负数");
        }
        // 仅复制可编辑字段，忽略客户端传入的主键、创建时间及子分类列表。
        GoodsCategory record = new GoodsCategory();
        record.setParentId(input.getParentId() == null ? 0L : input.getParentId());
        record.setCategoryName(name);
        record.setSort(input.getSort() == null ? 0 : input.getSort());
        record.setRemark(remark);
        return record;
    }

    private void validateNameUnique(Long id, GoodsCategory category) {
        var query = Wrappers.lambdaQuery(GoodsCategory.class)
                .eq(GoodsCategory::getParentId, category.getParentId())
                .eq(GoodsCategory::getCategoryName, category.getCategoryName())
                .ne(id != null, GoodsCategory::getCategoryId, id);
        if (goodsCategoryMapper.selectCount(query) > 0) {
            throw new GoodsCategoryException(BaseCode.GOODS_CATEGORY_NAME_EXISTS,
                    "同一父级下分类名称“" + category.getCategoryName() + "”已存在");
        }
    }

    private void validateParent(Long id, Long parentId) {
        if (parentId < 0) {
            throw invalid("父分类ID必须为0或正整数");
        }
        var visited = new HashSet<Long>();
        Long current = parentId;
        while (current != 0) {
            if (current.equals(id) || !visited.add(current)) {
                throw invalid("父分类不能是自身或子分类，分类层级不能循环引用");
            }
            GoodsCategory parent = goodsCategoryMapper.selectById(current);
            if (parent == null) {
                throw invalid("父分类不存在");
            }
            current = parent.getParentId();
            if (current == null || current < 0) {
                throw invalid("父分类层级数据无效");
            }
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            throw invalid("分类ID必须为正整数");
        }
    }

    private GoodsCategoryException invalid(String message) {
        return new GoodsCategoryException(BaseCode.INVALID_ARGUMENT, message);
    }
}
