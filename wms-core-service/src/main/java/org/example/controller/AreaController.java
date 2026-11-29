package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.common.ApiResponse;
import org.example.entity.Area;
import org.example.enums.BaseCode;
import org.example.service.AreaService;
import org.example.vo.PageVo;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "库区管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("/wms/area")
public class AreaController {
    private final AreaService areaService;
    @Operation(summary = "查询列表")
    @GetMapping
    public ApiResponse<PageVo<Area>> page(Area filter, @RequestParam(defaultValue="1") int pageNum, @RequestParam(defaultValue="10") int pageSize) {
        return ApiResponse.ok(BaseCode.SUCCESS, areaService.pageAreas(filter, pageNum, pageSize));
    }
    @GetMapping("/list")
    public ApiResponse<List<Area>> list(Area filter) { return ApiResponse.ok(BaseCode.SUCCESS, areaService.listAreas(filter)); }
    @GetMapping("/{areaId}")
    public ApiResponse<Area> detail(@PathVariable Long areaId) { return ApiResponse.ok(BaseCode.SUCCESS, areaService.selectAreaById(areaId)); }
    @PostMapping
    public ApiResponse<Area> create(@RequestBody Area input) { return ApiResponse.ok(BaseCode.SUCCESS, areaService.insertArea(input)); }
    @PutMapping("/{areaId}")
    public ApiResponse<Area> update(@PathVariable Long areaId, @RequestBody Area input) { return ApiResponse.ok(BaseCode.SUCCESS, areaService.updateArea(areaId, input)); }
    @DeleteMapping("/{areaId}")
    public ApiResponse<Void> delete(@PathVariable Long[] areaId) { areaService.deleteArea(areaId); return ApiResponse.ok(BaseCode.SUCCESS, null); }
}
