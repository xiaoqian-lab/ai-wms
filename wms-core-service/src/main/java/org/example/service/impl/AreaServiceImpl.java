package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.Area;
import org.example.entity.Warehouse;
import org.example.enums.BaseCode;
import org.example.exception.WarehouseException;
import org.example.mapper.AreaMapper;
import org.example.mapper.WarehouseMapper;
import org.example.service.AreaService;
import org.example.vo.PageVo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AreaServiceImpl implements AreaService {
    private final AreaMapper areaMapper;
    private final WarehouseMapper warehouseMapper;
    private final org.example.mapper.LocationMapper locationMapper;

    public List<Area> listAreas(Area filter) { return areaMapper.selectList(query(filter)); }
    public PageVo<Area> pageAreas(Area filter, int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) throw invalid("分页参数无效");
        Page<Area> page = areaMapper.selectPage(new Page<>(pageNum, pageSize), query(filter));
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
    }
    public Area selectAreaById(Long id) {
        validId(id);
        Area found = areaMapper.selectById(id);
        if (found == null) throw new WarehouseException(BaseCode.AREA_NOT_FOUND);
        return found;
    }
    @Transactional
    public Area insertArea(Area input) {
        Area record = editable(input); unique(record, null);
        try { areaMapper.insert(record); }
        catch (DuplicateKeyException e) { throw new WarehouseException(BaseCode.AREA_CODE_EXISTS); }
        catch (DataIntegrityViolationException e) { throw invalid("上级数据已发生变化，请刷新后重试"); }
        return selectAreaById(record.getAreaId());
    }
    @Transactional
    public Area updateArea(Long id, Area input) {
        selectAreaById(id);
        Area record = editable(input); unique(record, id);
        var update = Wrappers.lambdaUpdate(Area.class).eq(Area::getAreaId, id)
                .set(Area::getWarehouseId, record.getWarehouseId())
                .set(Area::getAreaCode, record.getAreaCode())
                .set(Area::getAreaName, record.getAreaName())
                .set(Area::getAreaType, record.getAreaType())
                .set(Area::getRemark, record.getRemark());
        try { if (areaMapper.update(null, update) == 0) throw new WarehouseException(BaseCode.AREA_NOT_FOUND); }
        catch (DuplicateKeyException e) { throw new WarehouseException(BaseCode.AREA_CODE_EXISTS); }
        catch (DataIntegrityViolationException e) { throw invalid("上级数据已发生变化，请刷新后重试"); }
        return selectAreaById(id);
    }
    @Transactional
    public void deleteArea(Long[] ids) {
        if (ids == null || ids.length == 0 || ids.length > 1000) throw invalid("请选择1到1000条记录");
        Arrays.stream(ids).forEach(this::validId);
        var unique = new LinkedHashSet<>(Arrays.asList(ids));
        if (areaMapper.selectCount(Wrappers.lambdaQuery(Area.class).in(Area::getAreaId, unique)) != unique.size())
            throw new WarehouseException(BaseCode.AREA_NOT_FOUND);
        if (locationMapper.selectCount(Wrappers.lambdaQuery(org.example.entity.Location.class).in(org.example.entity.Location::getAreaId, unique)) > 0) throw new WarehouseException(BaseCode.AREA_HAS_LOCATIONS);
        try {
            if (areaMapper.delete(Wrappers.lambdaQuery(Area.class).in(Area::getAreaId, unique)) != unique.size())
                throw new WarehouseException(BaseCode.AREA_NOT_FOUND);
        } catch (DataIntegrityViolationException e) { throw invalid("记录正在被引用，不能删除"); }
    }
    private com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Area> query(Area filter) {
        var q = Wrappers.lambdaQuery(Area.class);
        if (filter != null) q.eq(filter.getWarehouseId() != null, Area::getWarehouseId, filter.getWarehouseId())
            .eq(filter.getAreaType() != null, Area::getAreaType, filter.getAreaType())
            .like(StrUtil.isNotBlank(filter.getAreaCode()), Area::getAreaCode, StrUtil.trim(filter.getAreaCode()))
            .like(StrUtil.isNotBlank(filter.getAreaName()), Area::getAreaName, StrUtil.trim(filter.getAreaName()));
        return q.orderByAsc(Area::getAreaId);
    }
    private Area editable(Area input) {
        if (input == null || StrUtil.isBlank(input.getAreaCode()) || StrUtil.isBlank(input.getAreaName())) throw invalid("编码和名称不能为空");
        if (input.getWarehouseId() == null || input.getWarehouseId() <= 0 || warehouseMapper.selectById(input.getWarehouseId()) == null) throw invalid("所属仓库不存在");
        if (input.getAreaType() == null || input.getAreaType() < 1 || input.getAreaType() > 5) throw invalid("类型无效");
        Area record = new Area();
        record.setAreaCode(text(input.getAreaCode(), 50, "库区编码"));
        record.setAreaName(text(input.getAreaName(), 100, "库区名称"));
        record.setWarehouseId(input.getWarehouseId());
        record.setAreaType(input.getAreaType());
        record.setRemark(text(input.getRemark(), 500, "备注"));
        return record;
    }
    private void unique(Area record, Long id) {
        if (areaMapper.selectCount(Wrappers.lambdaQuery(Area.class)
            .eq(Area::getWarehouseId, record.getWarehouseId())
            .eq(Area::getAreaCode, record.getAreaCode())
            .ne(id != null, Area::getAreaId, id)) > 0) throw new WarehouseException(BaseCode.AREA_CODE_EXISTS);
    }
    private String text(String value, int limit, String label) {
        String text = StrUtil.trim(value);
        if (text != null && text.length() > limit) throw invalid(label + "不能超过" + limit + "字");
        return text;
    }
    private void validId(Long id) { if (id == null || id <= 0) throw invalid("ID必须为正整数"); }
    private WarehouseException invalid(String message) { return new WarehouseException(BaseCode.INVALID_ARGUMENT, message); }
}
