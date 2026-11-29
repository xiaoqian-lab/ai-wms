package org.example.service;

import org.example.entity.Warehouse;
import org.example.vo.PageVo;

import java.util.List;

public interface WarehouseService {
    /**
     * 查询仓库列表（不分页，树形组装/下拉全量时用）
     */
    List<Warehouse> listWarehouses(Warehouse filter);

    /**
     * 分页查询仓库列表
     */
    PageVo<Warehouse> pageWarehouses(Warehouse filter, int pageNum, int pageSize);

    /**
     * 查询全部仓库（下拉选择框数据源，部分也不带条件）
     */
    List<Warehouse> listAllWarehouses();

    /**
     * 查询仓库结构树（仓库-->库区-->库位三级，一次查询三表全量后内存组装）
     */
    List<Warehouse> warehouseTree();

    /**
     * 根据Id查询仓库信息
     */
    Warehouse selectWarehouseById(Long id);

    /**
     * 新增仓库
     */
    Warehouse insertWarehouse(Warehouse warehouse);

    /**
     * 修改仓库
     */
    Warehouse updateWarehouse(Long id, Warehouse warehouse);


    /**
     * 删除仓库（删除前校验仓库下无库区）
     */
    void deleteWarehouse(Long[] ids);

}
