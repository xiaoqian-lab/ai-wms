package org.example.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.example.entity.Location;
import org.example.entity.Area;
import org.example.enums.BaseCode;
import org.example.exception.WarehouseException;
import org.example.mapper.LocationMapper;
import org.example.mapper.AreaMapper;
import org.example.service.LocationService;
import org.example.vo.PageVo;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    private final LocationMapper locationMapper;
    private final AreaMapper areaMapper;
    

    public List<Location> listLocations(Location filter) { return locationMapper.selectList(query(filter)); }
    public PageVo<Location> pageLocations(Location filter, int pageNum, int pageSize) {
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) throw invalid("分页参数无效");
        Page<Location> page = locationMapper.selectPage(new Page<>(pageNum, pageSize), query(filter));
        return new PageVo<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getPages(), page.getRecords());
    }
    public Location selectLocationById(Long id) {
        validId(id);
        Location found = locationMapper.selectById(id);
        if (found == null) throw new WarehouseException(BaseCode.LOCATION_NOT_FOUND);
        return found;
    }
    @Transactional
    public Location insertLocation(Location input) {
        Location record = editable(input); unique(record, null);
        try { locationMapper.insert(record); }
        catch (DuplicateKeyException e) { throw new WarehouseException(BaseCode.LOCATION_CODE_EXISTS); }
        catch (DataIntegrityViolationException e) { throw invalid("上级数据已发生变化，请刷新后重试"); }
        return selectLocationById(record.getLocationId());
    }
    @Transactional
    public Location updateLocation(Long id, Location input) {
        selectLocationById(id);
        Location record = editable(input); unique(record, id);
        var update = Wrappers.lambdaUpdate(Location.class).eq(Location::getLocationId, id)
                .set(Location::getAreaId, record.getAreaId())
                .set(Location::getLocationCode, record.getLocationCode())
                .set(Location::getLocationType, record.getLocationType())
                .set(Location::getRemark, record.getRemark());
        try { if (locationMapper.update(null, update) == 0) throw new WarehouseException(BaseCode.LOCATION_NOT_FOUND); }
        catch (DuplicateKeyException e) { throw new WarehouseException(BaseCode.LOCATION_CODE_EXISTS); }
        catch (DataIntegrityViolationException e) { throw invalid("上级数据已发生变化，请刷新后重试"); }
        return selectLocationById(id);
    }
    @Transactional
    public void deleteLocation(Long[] ids) {
        if (ids == null || ids.length == 0 || ids.length > 1000) throw invalid("请选择1到1000条记录");
        Arrays.stream(ids).forEach(this::validId);
        var unique = new LinkedHashSet<>(Arrays.asList(ids));
        if (locationMapper.selectCount(Wrappers.lambdaQuery(Location.class).in(Location::getLocationId, unique)) != unique.size())
            throw new WarehouseException(BaseCode.LOCATION_NOT_FOUND);
        
        try {
            if (locationMapper.delete(Wrappers.lambdaQuery(Location.class).in(Location::getLocationId, unique)) != unique.size())
                throw new WarehouseException(BaseCode.LOCATION_NOT_FOUND);
        } catch (DataIntegrityViolationException e) { throw invalid("记录正在被引用，不能删除"); }
    }
    private com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Location> query(Location filter) {
        var q = Wrappers.lambdaQuery(Location.class);
        if (filter != null) q.eq(filter.getAreaId() != null, Location::getAreaId, filter.getAreaId())
            .eq(filter.getLocationType() != null, Location::getLocationType, filter.getLocationType())
            .like(StrUtil.isNotBlank(filter.getLocationCode()), Location::getLocationCode, StrUtil.trim(filter.getLocationCode()))
            ;
        return q.orderByAsc(Location::getLocationId);
    }
    private Location editable(Location input) {
        if (input == null || StrUtil.isBlank(input.getLocationCode()) ) throw invalid("编码不能为空");
        if (input.getAreaId() == null || input.getAreaId() <= 0 || areaMapper.selectById(input.getAreaId()) == null) throw invalid("所属库区不存在");
        if (input.getLocationType() == null || input.getLocationType() < 1 || input.getLocationType() > 4) throw invalid("类型无效");
        Location record = new Location();
        record.setLocationCode(text(input.getLocationCode(), 50, "库位编码"));
        record.setAreaId(input.getAreaId());
        record.setLocationType(input.getLocationType());
        record.setRemark(text(input.getRemark(), 500, "备注"));
        return record;
    }
    private void unique(Location record, Long id) {
        if (locationMapper.selectCount(Wrappers.lambdaQuery(Location.class)
            .eq(Location::getAreaId, record.getAreaId())
            .eq(Location::getLocationCode, record.getLocationCode())
            .ne(id != null, Location::getLocationId, id)) > 0) throw new WarehouseException(BaseCode.LOCATION_CODE_EXISTS);
    }
    private String text(String value, int limit, String label) {
        String text = StrUtil.trim(value);
        if (text != null && text.length() > limit) throw invalid(label + "不能超过" + limit + "字");
        return text;
    }
    private void validId(Long id) { if (id == null || id <= 0) throw invalid("ID必须为正整数"); }
    private WarehouseException invalid(String message) { return new WarehouseException(BaseCode.INVALID_ARGUMENT, message); }
}
