export const menuIcons = [{"name": "HomeFilled", "label": "首页"}, {"name": "Collection", "label": "基础数据"}, {"name": "Setting", "label": "系统管理"}, {"name": "OfficeBuilding", "label": "供应商"}, {"name": "User", "label": "用户"}, {"name": "UserFilled", "label": "角色"}, {"name": "Grid", "label": "菜单管理"}, {"name": "Menu", "label": "菜单"}, {"name": "Folder", "label": "目录"}, {"name": "Document", "label": "文档"}, {"name": "Box", "label": "库存"}, {"name": "List", "label": "列表"}]

export function menuIconUrl(name) {
    return menuIcons.some(icon => icon.name === name) ? `/icons/menu/${name}.svg` : ''
}
