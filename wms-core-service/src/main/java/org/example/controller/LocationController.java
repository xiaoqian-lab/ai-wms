package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.Location;
import org.example.enums.BaseCode;
import org.example.service.LocationService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "库位管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/location")
public class LocationController {
    private final LocationService locationService;
    @Operation(summary = "查询列表")
    @GetMapping
    public ApiResponse<PageVo<Location>> page(Location filter, @RequestParam(defaultValue="1") int pageNum, @RequestParam(defaultValue="10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS, locationService.pageLocations(filter, pageNum, pageSize));
    }
    @GetMapping("/list")
    public ApiResponse<List<Location>> list(Location filter) { return ApiResponse.ok(BaseCode.SUCCESS, locationService.listLocations(filter)); }
    @GetMapping("/{locationId}")
    public ApiResponse<Location> detail(@PathVariable Long locationId) { return ApiResponse.ok(BaseCode.SUCCESS, locationService.selectLocationById(locationId)); }
    @PostMapping
    public ApiResponse<Location> create(@RequestBody Location input) { return ApiResponse.ok(BaseCode.SUCCESS, locationService.insertLocation(input)); }
    @PutMapping("/{locationId}")
    public ApiResponse<Location> update(@PathVariable Long locationId, @RequestBody Location input) { return ApiResponse.ok(BaseCode.SUCCESS, locationService.updateLocation(locationId, input)); }
    @DeleteMapping("/{locationId}")
    public ApiResponse<Void> delete(@PathVariable Long[] locationId) { locationService.deleteLocation(locationId); return ApiResponse.ok(BaseCode.SUCCESS, null); }
}
