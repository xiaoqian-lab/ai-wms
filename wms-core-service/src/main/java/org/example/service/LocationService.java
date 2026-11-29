package org.example.service;
import org.example.entity.Location;
import org.example.vo.PageVo;
import java.util.List;
public interface LocationService {
    List<Location> listLocations(Location filter);
    PageVo<Location> pageLocations(Location filter, int pageNum, int pageSize);
    Location selectLocationById(Long id);
    Location insertLocation(Location input);
    Location updateLocation(Long id, Location input);
    void deleteLocation(Long[] ids);
}
