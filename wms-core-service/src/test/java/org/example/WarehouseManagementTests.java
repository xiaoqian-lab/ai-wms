package org.example;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.example.controller.*;
import org.example.entity.*;
import org.example.exception.GlobalExceptionHandler;
import org.example.mapper.*;
import org.example.service.impl.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class WarehouseManagementTests {
    WarehouseMapper warehouses;
    AreaMapper areas;
    LocationMapper locations;
    MockMvc mvc;
    @BeforeEach void setup() {
        for (var type : List.of(Warehouse.class, Area.class, Location.class))
            TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""), type);
        warehouses = mock(WarehouseMapper.class); areas = mock(AreaMapper.class); locations = mock(LocationMapper.class);
        mvc = MockMvcBuilders.standaloneSetup(
            new WarehouseController(new WarehouseServiceImpl(warehouses, areas, locations)),
            new AreaController(new AreaServiceImpl(areas, warehouses, locations)),
            new LocationController(new LocationServiceImpl(locations, areas)))
            .setControllerAdvice(new GlobalExceptionHandler()).build();
    }
    @Test void missingDetailAndEmptyPages() throws Exception {
        mvc.perform(get("/wms/warehouse/9")).andExpect(status().isNotFound());
        mvc.perform(get("/wms/area/9")).andExpect(status().isNotFound());
        mvc.perform(get("/wms/location/9")).andExpect(status().isNotFound());
        when(warehouses.selectPage(any(Page.class), any())).thenAnswer(c -> c.getArgument(0));
        when(areas.selectPage(any(Page.class), any())).thenAnswer(c -> c.getArgument(0));
        when(locations.selectPage(any(Page.class), any())).thenAnswer(c -> c.getArgument(0));
        for (String path : List.of("warehouse", "area", "location"))
            mvc.perform(get("/wms/" + path)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.records").isEmpty()).andExpect(jsonPath("$.data.total").value(0));
    }
    @Test void treeHasWarehouseAreaLocationAndSharedDates() throws Exception {
        var w = new Warehouse(); w.setWarehouseId(1L); w.setWarehouseName("中央仓");
        var a = new Area(); a.setAreaId(2L); a.setWarehouseId(1L); a.setAreaName("存储区");
        var l = new Location(); l.setLocationId(3L); l.setAreaId(2L); l.setLocationCode("A-01-01");
        when(warehouses.selectList(any())).thenReturn(List.of(w)); when(areas.selectList(any())).thenReturn(List.of(a));
        when(locations.selectList(any())).thenReturn(List.of(l));
        mvc.perform(get("/wms/warehouse/tree")).andExpect(status().isOk())
            .andExpect(jsonPath("$.data[0].children[0].children[0].locationCode").value("A-01-01"))
            .andExpect(jsonPath("$.data[0].status").doesNotExist());
    }
    @Test void invalidParentsCodesAndTypesAreRejected() throws Exception {
        mvc.perform(post("/wms/area").contentType("application/json").content("{\"warehouseId\":99,\"areaCode\":\"A\",\"areaName\":\"一区\",\"areaType\":1}"))
            .andExpect(status().isBadRequest());
        mvc.perform(post("/wms/location").contentType("application/json").content("{\"areaId\":99,\"locationCode\":\"A-1\",\"locationType\":1}"))
            .andExpect(status().isBadRequest());
        var w = new Warehouse(); w.setWarehouseId(1L); when(warehouses.selectById(1L)).thenReturn(w);
        mvc.perform(post("/wms/area").contentType("application/json").content("{\"warehouseId\":1,\"areaCode\":\"A\",\"areaName\":\"一区\",\"areaType\":8}"))
            .andExpect(status().isBadRequest());
        verify(areas, never()).insert(any(Area.class)); verify(locations, never()).insert(any(Location.class));
    }
    @Test void deleteRejectsChildrenBeforeMutationAndAcceptsArrayIds() throws Exception {
        when(warehouses.selectCount(any())).thenReturn(2L); when(areas.selectCount(any())).thenReturn(1L);
        mvc.perform(delete("/wms/warehouse/1,2")).andExpect(status().isBadRequest());
        verify(warehouses, never()).delete(any());
        when(areas.selectCount(any())).thenReturn(2L); when(locations.selectCount(any())).thenReturn(1L);
        mvc.perform(delete("/wms/area/1,2")).andExpect(status().isBadRequest());
        verify(areas, never()).delete(any());
        when(locations.selectCount(any())).thenReturn(1L); when(locations.delete(any())).thenReturn(1);
        mvc.perform(delete("/wms/location/3")).andExpect(status().isOk());
    }
}

