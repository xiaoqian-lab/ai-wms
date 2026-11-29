// 将平铺菜单转换为稳定排序的树；搜索命中子节点时保留祖先。
export function menuTree(list, search = '') {
    const keyword = search.trim().toLowerCase()
    const nodes = new Map(list.map(item => [item.menuId, {...item, children: []}]))
    const keep = new Set()
    for (const item of list) {
        if (!keyword || item.menuName.toLowerCase().includes(keyword)) {
            let current = item
            const seen = new Set()
            while (current && !seen.has(current.menuId)) {
                seen.add(current.menuId); keep.add(current.menuId)
                current = nodes.get(current.parentId)
            }
        }
    }
    const roots = []
    for (const node of nodes.values()) {
        if (!keep.has(node.menuId)) continue
        const parent = nodes.get(node.parentId)
        if (parent && parent !== node) parent.children.push(node)
        else roots.push(node)
    }
    function sort(items) {items.sort((a,b)=>(a.sortOrder ?? 0)-(b.sortOrder ?? 0)||a.menuId-b.menuId);items.forEach(item=>sort(item.children))}
    sort(roots)
    return roots
}

export function excludedParentIds(list, id) {
    const excluded = new Set(id ? [id] : [])
    let changed = true
    while (changed) {
        changed = false
        for (const item of list) if (excluded.has(item.parentId) && !excluded.has(item.menuId)) {
            excluded.add(item.menuId);changed=true
        }
    }
    return excluded
}
