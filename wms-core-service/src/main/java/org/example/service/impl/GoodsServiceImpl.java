package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.dto.GoodsImportDto;
import org.example.entity.Goods;
import org.example.entity.GoodsCategory;
import org.example.enums.BaseCode;
import org.example.exception.GoodsException;
import org.example.mapper.GoodsMapper;
import org.example.mapper.GoodsCategoryMapper;
import org.example.service.GoodsService;
import org.example.service.InventoryService;
import org.example.vo.GoodsExportVo;
import org.example.vo.GoodsImportResultVo;
import org.example.vo.PageVo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {
    private final GoodsMapper goodsMapper;
    private final GoodsCategoryMapper goodsCategoryMapper;
    private final InventoryService inventoryService;

    @Override
    public PageVo<Goods> listGoods(Goods filter, int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) throw invalid("分页参数无效，pageSize必须为1到100");
        Page<Goods> page = goodsMapper.selectPage(new Page<>(pageNum, pageSize), goodsQuery(filter));
        var records = page.getRecords();
        if (!records.isEmpty()) {
            var ids = records.stream().map(Goods::getGoodsId).toList();
            var sums = inventoryService.selectInventorySumByGoodsIds(ids).stream()
                    .collect(Collectors.toMap(sum -> sum.getGoodsId(), Function.identity()));
            records.forEach(goods -> {
                var sum = sums.get(goods.getGoodsId());
                goods.setTotalQty(sum == null ? 0 : Math.toIntExact(sum.getTotalQty()));
                goods.setAvailableQty(sum == null ? 0 : Math.toIntExact(sum.getAvailableQty()));
            });
        }
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
    }

    @Override
    public List<GoodsExportVo> exportGoods(Goods filter) {
        var records = goodsMapper.selectList(goodsQuery(filter));
        var categories = goodsCategoryMapper.selectList(Wrappers.lambdaQuery(GoodsCategory.class)).stream()
                .collect(Collectors.toMap(GoodsCategory::getCategoryId, Function.identity()));
        return records.stream().map(goods -> GoodsExportVo.fromGoods(goods,
                categories.containsKey(goods.getCategoryId()) ? categories.get(goods.getCategoryId()).getCategoryName() : ""))
                .toList();
    }

    private LambdaQueryWrapper<Goods> goodsQuery(Goods filter) {
        validateStatus(filter.getStatus());
        var query = Wrappers.lambdaQuery(Goods.class)
                .eq(filter.getGoodsId() != null, Goods::getGoodsId, filter.getGoodsId())
                .eq(filter.getStatus() != null, Goods::getStatus, filter.getStatus())
                .like(StrUtil.isNotBlank(filter.getGoodsCode()), Goods::getGoodsCode, StrUtil.trim(filter.getGoodsCode()))
                .like(StrUtil.isNotBlank(filter.getGoodsName()), Goods::getGoodsName, StrUtil.trim(filter.getGoodsName()))
                .like(StrUtil.isNotBlank(filter.getSpec()), Goods::getSpec, StrUtil.trim(filter.getSpec()))
                .like(StrUtil.isNotBlank(filter.getUnit()), Goods::getUnit, StrUtil.trim(filter.getUnit()))
                .orderByAsc(Goods::getGoodsId);
        if (filter.getCategoryId() != null) {
            requireCategory(filter.getCategoryId());
            var categories = goodsCategoryMapper.selectList(Wrappers.lambdaQuery(GoodsCategory.class));
            var ids = new LinkedHashSet<Long>();
            ids.add(filter.getCategoryId());
            boolean changed;
            do {
                changed = false;
                for (var category : categories) {
                    if (ids.contains(category.getParentId())) changed |= ids.add(category.getCategoryId());
                }
            } while (changed);
            // 分类范围由服务端计算，忽略客户端提供的categoryIds。
            query.in(Goods::getCategoryId, ids);
        }
        return query;
    }

    @Override
    public Goods selectGoodsById(Long id) {
        validateId(id);
        var goods = goodsMapper.selectById(id);
        if (goods == null) throw new GoodsException(BaseCode.GOODS_NOT_FOUND);
        return goods;
    }

    @Override
    public Goods insertGoods(Goods input) {
        Goods record = editableFields(input);
        checkUnique(record.getGoodsCode(), null);
        try {
            goodsMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw new GoodsException(BaseCode.GOODS_CODE_EXISTS);
        } catch (DataIntegrityViolationException e) {
            throw invalid("分类或商品数据已发生变化，请刷新后重试");
        }
        return selectGoodsById(record.getGoodsId());
    }

    @Override
    @Transactional
    public Goods updateGoods(Long id, Goods input) {
        selectGoodsById(id);
        Goods record = editableFields(input);
        checkUnique(record.getGoodsCode(), id);
        var update = Wrappers.lambdaUpdate(Goods.class).eq(Goods::getGoodsId, id)
                .set(Goods::getGoodsCode, record.getGoodsCode()).set(Goods::getGoodsName, record.getGoodsName())
                .set(Goods::getCategoryId, record.getCategoryId()).set(Goods::getSpec, record.getSpec())
                .set(Goods::getUnit, record.getUnit()).set(Goods::getMinStock, record.getMinStock())
                .set(Goods::getMaxStock, record.getMaxStock()).set(Goods::getRemark, record.getRemark())
                .set(input.getStatus() != null, Goods::getStatus, record.getStatus());
        try {
            if (goodsMapper.update(null, update) == 0) throw new GoodsException(BaseCode.GOODS_NOT_FOUND);
        } catch (DuplicateKeyException e) {
            throw new GoodsException(BaseCode.GOODS_CODE_EXISTS);
        } catch (DataIntegrityViolationException e) {
            throw invalid("分类或商品数据已发生变化，请刷新后重试");
        }
        return selectGoodsById(id);
    }

    @Override
    @Transactional
    public void deleteGoods(Long[] id) {
        if (id == null || id.length == 0 || id.length > 1000) throw invalid("请选择1到1000个商品ID");
        Arrays.stream(id).forEach(this::validateId);
        var ids = new LinkedHashSet<>(Arrays.asList(id));
        if (goodsMapper.selectCount(Wrappers.lambdaQuery(Goods.class).in(Goods::getGoodsId, ids)) != ids.size()) {
            throw new GoodsException(BaseCode.GOODS_NOT_FOUND, "部分商品不存在，请刷新后重试");
        }
        if (goodsMapper.delete(Wrappers.lambdaQuery(Goods.class).in(Goods::getGoodsId, ids)) != ids.size()) {
            throw new GoodsException(BaseCode.GOODS_NOT_FOUND, "商品数据已发生变化，请刷新后重试");
        }
    }

    private Goods editableFields(Goods input) {
        if (input == null || StrUtil.isBlank(input.getGoodsCode()) || StrUtil.isBlank(input.getGoodsName())) {
            throw invalid("商品编码和名称不能为空");
        }
        validateStatus(input.getStatus());
        requireCategory(input.getCategoryId());
        var record = new Goods();
        record.setGoodsCode(text(input.getGoodsCode(), 50, "商品编码"));
        record.setGoodsName(text(input.getGoodsName(), 100, "商品名称"));
        record.setCategoryId(input.getCategoryId());
        record.setSpec(text(input.getSpec(), 100, "规格型号"));
        record.setUnit(text(input.getUnit(), 20, "基本单位"));
        record.setRemark(text(input.getRemark(), 500, "备注"));
        record.setMinStock(input.getMinStock() == null ? 0 : input.getMinStock());
        record.setMaxStock(input.getMaxStock());
        record.setStatus(input.getStatus() == null ? 1 : input.getStatus());
        if (record.getMinStock() < 0 || (record.getMaxStock() != null && record.getMaxStock() < record.getMinStock())) {
            throw invalid("库存下限不能为负数，库存上限不能小于下限");
        }
        return record;
    }

    private void requireCategory(Long categoryId) {
        if (categoryId == null || categoryId <= 0) throw invalid("请选择有效的商品分类");
        if (goodsCategoryMapper.selectById(categoryId) == null) throw invalid("商品分类不存在，请刷新后重试");
    }

    private void checkUnique(String code, Long id) {
        if (goodsMapper.selectCount(Wrappers.lambdaQuery(Goods.class).eq(Goods::getGoodsCode, code)
                .ne(id != null, Goods::getGoodsId, id)) > 0) throw new GoodsException(BaseCode.GOODS_CODE_EXISTS);
    }

    @Override
    public GoodsImportResultVo importGoods(List<GoodsImportDto> rows) {
        if (rows == null || rows.isEmpty()) throw invalid("导入失败，Excel中没有数据");
        if (rows.size() > 10000) throw invalid("单次最多导入10000条数据");
        var errors = new ArrayList<String>();
        var codes = new HashSet<String>();
        int success = 0;
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            int number = row.getRowNumber() == null ? i + 2 : row.getRowNumber();
            try {
                var goods = new Goods();
                String code = StrUtil.trim(row.getGoodsCode());
                if (StrUtil.isNotBlank(code) && !codes.add(code)) throw invalid("商品编码在文件中重复");
                goods.setGoodsCode(code);
                goods.setGoodsName(row.getGoodsName());
                goods.setCategoryId(categoryNumber(row.getCategoryId()));
                goods.setSpec(row.getSpec());
                goods.setUnit(row.getUnit());
                goods.setMinStock(stockNumber(row.getMinStock(), 0));
                goods.setMaxStock(stockNumber(row.getMaxStock(), null));
                goods.setRemark(row.getRemark());
                String status = StrUtil.trim(row.getStatus());
                if (StrUtil.isNotBlank(status) && !List.of("启用", "停用", "0", "1").contains(status)) {
                    throw invalid("状态只能填写启用、停用、0或1");
                }
                goods.setStatus("停用".equals(status) || "0".equals(status) ? 0 : 1);
                insertGoods(goods);
                success++;
            } catch (GoodsException e) {
                errors.add("第" + number + "行：" + e.getMessage());
            }
        }
        return new GoodsImportResultVo(success, errors.size(), List.copyOf(errors));
    }

    private Long categoryNumber(String value) {
        try {
            if (value == null || !value.trim().matches("[0-9]+")) throw new NumberFormatException();
            long id = Long.parseLong(value.trim());
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) { throw invalid("分类ID必须为正整数"); }
    }

    private Integer stockNumber(String value, Integer fallback) {
        if (StrUtil.isBlank(value)) return fallback;
        try {
            if (!value.trim().matches("[0-9]+")) throw new NumberFormatException();
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) { throw invalid("库存必须为0到2147483647之间的整数"); }
    }

    private String text(String value, int max, String label) {
        String result = StrUtil.trim(value);
        if (result != null && result.length() > max) throw invalid(label + "不能超过" + max + "个字符");
        return result;
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) throw invalid("商品ID必须为正整数");
    }

    private void validateStatus(Integer status) {
        if (status != null && status != 0 && status != 1) throw invalid("状态只能为0或1");
    }

    private GoodsException invalid(String message) { return new GoodsException(BaseCode.INVALID_ARGUMENT, message); }
}
