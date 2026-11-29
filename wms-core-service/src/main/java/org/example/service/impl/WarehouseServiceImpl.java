package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.Area;
import org.example.entity.Location;
import org.example.entity.Warehouse;
import org.example.enums.BaseCode;
import org.example.exception.WarehouseException;
import org.example.mapper.AreaMapper;
import org.example.mapper.LocationMapper;
import org.example.mapper.WarehouseMapper;
import org.example.service.WarehouseService;
import org.example.vo.PageVo;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {
    private final WarehouseMapper warehouseMapper;
    private final AreaMapper areaMapper;
    private final LocationMapper locationMapper;

    @Override
    public List<Warehouse> listWarehouses(Warehouse filter) {
        return warehouseMapper.selectList(warehouseQuery(filter));
    }

    @Override
    public PageVo<Warehouse> pageWarehouses(Warehouse filter, int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) throw invalid("分页参数无效，pageSize必须为1到100");
        Page<Warehouse> page = warehouseMapper.selectPage(new Page<>(pageNum, pageSize), warehouseQuery(filter));
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
    }

    @Override
    public List<Warehouse> listAllWarehouses() {
        return warehouseMapper.selectList(Wrappers.lambdaQuery(Warehouse.class).orderByAsc(Warehouse::getWarehouseId));
    }

    @Override
    public List<Warehouse> warehouseTree() {
        var warehouses = warehouseMapper.selectList(Wrappers.lambdaQuery(Warehouse.class).orderByAsc(Warehouse::getWarehouseId));
        var areas = areaMapper.selectList(Wrappers.lambdaQuery(Area.class).orderByAsc(Area::getAreaId));
        var locations = locationMapper.selectList(Wrappers.lambdaQuery(Location.class).orderByAsc(Location::getLocationId));
        // 三级结构：仓库 -> 库区 -> 库位，一次查询三表全量后内存组装。
        var locationsByArea = locations.stream().collect(Collectors.groupingBy(Location::getAreaId));
        areas.forEach(area -> area.setChildren(locationsByArea.getOrDefault(area.getAreaId(), new ArrayList<>())));
        var areasByWarehouse = areas.stream().collect(Collectors.groupingBy(Area::getWarehouseId));
        warehouses.forEach(warehouse -> warehouse.setChildren(areasByWarehouse.getOrDefault(warehouse.getWarehouseId(), new ArrayList<>())));
        return warehouses;
    }

    @Override
    public Warehouse selectWarehouseById(Long id) {
        validateId(id);
        var warehouse = warehouseMapper.selectById(id);
        if (warehouse == null) throw new WarehouseException(BaseCode.WAREHOUSE_NOT_FOUND);
        return warehouse;
    }

    @Override
    @Transactional
    public Warehouse insertWarehouse(Warehouse input) {
        Warehouse record = editableFields(input);
        checkUnique(record.getWarehouseCode(), null);
        try {
            warehouseMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw new WarehouseException(BaseCode.WAREHOUSE_CODE_EXISTS);
        }
        return selectWarehouseById(record.getWarehouseId());
    }

    @Override
    @Transactional
    public Warehouse updateWarehouse(Long id, Warehouse input) {
        selectWarehouseById(id);
        Warehouse record = editableFields(input);
        checkUnique(record.getWarehouseCode(), id);
        var update = Wrappers.lambdaUpdate(Warehouse.class).eq(Warehouse::getWarehouseId, id)
                .set(Warehouse::getWarehouseCode, record.getWarehouseCode())
                .set(Warehouse::getWarehouseName, record.getWarehouseName())
                .set(Warehouse::getAddress, record.getAddress())
                .set(Warehouse::getRemark, record.getRemark());
        try {
            if (warehouseMapper.update(null, update) == 0) throw new WarehouseException(BaseCode.WAREHOUSE_NOT_FOUND);
        } catch (DuplicateKeyException e) {
            throw new WarehouseException(BaseCode.WAREHOUSE_CODE_EXISTS);
        }
        return selectWarehouseById(id);
    }

    @Override
    @Transactional
    public void deleteWarehouse(Long[] ids) {
        if (ids == null || ids.length == 0 || ids.length > 1000) throw invalid("请选择1到1000个仓库ID");
        java.util.Arrays.stream(ids).forEach(this::validateId);
        var unique = new java.util.LinkedHashSet<>(java.util.Arrays.asList(ids));
        if (warehouseMapper.selectCount(Wrappers.lambdaQuery(Warehouse.class).in(Warehouse::getWarehouseId, unique)) != unique.size())
            throw new WarehouseException(BaseCode.WAREHOUSE_NOT_FOUND);
        if (areaMapper.selectCount(Wrappers.lambdaQuery(Area.class).in(Area::getWarehouseId, unique)) > 0)
            throw new WarehouseException(BaseCode.WAREHOUSE_HAS_AREAS);
        try {
            if (warehouseMapper.delete(Wrappers.lambdaQuery(Warehouse.class).in(Warehouse::getWarehouseId, unique)) != unique.size())
                throw new WarehouseException(BaseCode.WAREHOUSE_NOT_FOUND);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            throw new WarehouseException(BaseCode.WAREHOUSE_HAS_AREAS);
        }
    }

    private LambdaQueryWrapper<Warehouse> warehouseQuery(Warehouse filter) {
        if (filter == null) filter = new Warehouse();
        return Wrappers.lambdaQuery(Warehouse.class)
                .eq(filter.getWarehouseId() != null, Warehouse::getWarehouseId, filter.getWarehouseId())
                .like(StrUtil.isNotBlank(filter.getWarehouseCode()), Warehouse::getWarehouseCode, StrUtil.trim(filter.getWarehouseCode()))
                .like(StrUtil.isNotBlank(filter.getWarehouseName()), Warehouse::getWarehouseName, StrUtil.trim(filter.getWarehouseName()))
                .like(StrUtil.isNotBlank(filter.getAddress()), Warehouse::getAddress, StrUtil.trim(filter.getAddress()))
                .like(StrUtil.isNotBlank(filter.getRemark()), Warehouse::getRemark, StrUtil.trim(filter.getRemark()))
                .orderByAsc(Warehouse::getWarehouseId);
    }

    private Warehouse editableFields(Warehouse input) {
        if (input == null || StrUtil.isBlank(input.getWarehouseCode()) || StrUtil.isBlank(input.getWarehouseName())) {
            throw invalid("仓库编码和名称不能为空");
        }
        var record = new Warehouse();
        record.setWarehouseCode(text(input.getWarehouseCode(), 50, "仓库编码"));
        record.setWarehouseName(text(input.getWarehouseName(), 100, "仓库名称"));
        record.setAddress(text(input.getAddress(), 255, "仓库地址"));
        record.setRemark(text(input.getRemark(), 500, "备注"));
        return record;
    }

    private void checkUnique(String code, Long id) {
        if (warehouseMapper.selectCount(Wrappers.lambdaQuery(Warehouse.class).eq(Warehouse::getWarehouseCode, code)
                .ne(id != null, Warehouse::getWarehouseId, id)) > 0) {
            throw new WarehouseException(BaseCode.WAREHOUSE_CODE_EXISTS);
        }
    }

    private String text(String value, int max, String label) {
        String result = StrUtil.trim(value);
        if (result != null && result.length() > max) throw invalid(label + "不能超过" + max + "个字符");
        return result;
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) throw invalid("仓库ID必须为正整数");
    }

    private WarehouseException invalid(String message) { return new WarehouseException(BaseCode.INVALID_ARGUMENT, message); }
}
