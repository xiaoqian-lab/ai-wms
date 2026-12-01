// 仓库树中的库位统一转换为筛选选项。
export function inventoryLocations(warehouses = [], warehouseId = null) {
  return warehouses
    .filter(warehouse => warehouseId == null || warehouse.warehouseId === warehouseId)
    .flatMap(warehouse => (warehouse.children || []).flatMap(area =>
      (area.children || []).map(location => ({
        locationId: location.locationId,
        locationCode: location.locationCode,
        warehouseId: warehouse.warehouseId,
        warehouseName: warehouse.warehouseName,
      }))))
}
