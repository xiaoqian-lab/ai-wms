package org.example.service;
import org.example.entity.Area;
import org.example.vo.PageVo;
import java.util.List;
public interface AreaService {
    List<Area> listAreas(Area filter);
    PageVo<Area> pageAreas(Area filter, int pageNum, int pageSize);
    Area selectAreaById(Long id);
    Area insertArea(Area input);
    Area updateArea(Long id, Area input);
    void deleteArea(Long[] ids);
}
