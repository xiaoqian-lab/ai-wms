const detail = { key: 'detail', label: '明细', type: 'primary' }
const print = { key: 'print', label: '打印', type: 'info' }
const byStatus = {
    0: [detail, { key: 'edit', label: '修改', type: 'primary' },
        { key: 'submit', label: '提交', type: 'primary' },
        { key: 'cancel', label: '取消', type: 'warning' },
        { key: 'delete', label: '删除', type: 'danger' }],
    1: [detail, { key: 'approve', label: '审核', type: 'success' },
        { key: 'reject', label: '驳回', type: 'warning' },
        { key: 'cancel', label: '取消', type: 'warning' }],
    2: [detail, { key: 'execute', label: '执行入库', type: 'success' }],
    3: [detail],
    4: [detail],
}

export function stockInRowActions(status) {
    const actions = byStatus[status] || [detail]
    return [actions[0], print, ...actions.slice(1)]
}
