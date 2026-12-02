// 仓库树各层级对应实时库存列表的查询范围。
export function warehouseInventoryScope(kind, record) {
  if (kind === 'warehouse') return { warehouseId: record.warehouseId }
  if (kind === 'area') return { areaId: record.areaId }
  if (kind === 'location') return { locationId: record.locationId }
  throw new Error('未知仓库节点类型')
}
