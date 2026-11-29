// 从完整列表构建树，搜索时保留命中项的祖先，避免子分类被显示为顶级分类。
export function goodsCategoryTree(list, search = '') {
    const nodes = new Map(list.map(item => [String(item.categoryId), { ...item, children: [] }]))
    const keep = new Set()
    const keyword = search.trim().toLowerCase()
    for (const item of nodes.values()) {
        if (keyword && !item.categoryName.toLowerCase().includes(keyword)) continue
        let current = item
        const seen = new Set()
        while (current && !seen.has(String(current.categoryId))) {
            const key = String(current.categoryId)
            seen.add(key)
            keep.add(key)
            current = nodes.get(String(current.parentId))
        }
    }
    const roots = []
    for (const [key, item] of nodes) {
        if (!keep.has(key)) continue
        const parent = nodes.get(String(item.parentId))
        if (parent && parent !== item) parent.children.push(item)
        else roots.push(item)
    }
    function sort(items) {
        items.sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.categoryId - b.categoryId)
        items.forEach(item => sort(item.children))
    }
    sort(roots)
    return roots
}

export function categoryParentOptions(list, editingId) {
    const excluded = new Set(editingId == null ? [] : [String(editingId)])
    let changed = true
    while (changed) {
        changed = false
        for (const item of list) {
            const key = String(item.categoryId)
            if (excluded.has(String(item.parentId)) && !excluded.has(key)) {
                excluded.add(key)
                changed = true
            }
        }
    }
    return [{ categoryId: 0, categoryName: '顶级分类', children:
        goodsCategoryTree(list.filter(item => !excluded.has(String(item.categoryId)))) }]
}
