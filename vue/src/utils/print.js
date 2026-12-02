// 单据金额以分计算，避免直接累计浮点数造成尾数误差。
function buildStockPrintModel(stock) {
  const items = (stock?.items || []).map((item, index) => {
    const qty = Number(item.qty) || 0
    const price = item.price == null ? null : Number(item.price)
    const priceCents = price == null || !Number.isFinite(price) ? null : Math.round(price * 100)
    return {
      ...item,
      sequence: index + 1,
      priceText: priceCents == null ? '—' : (priceCents / 100).toFixed(2),
      amountCents: priceCents == null ? null : priceCents * qty,
      amountText: priceCents == null ? '—' : (priceCents * qty / 100).toFixed(2),
    }
  })
  const amountCents = items.reduce((total, item) => total + (item.amountCents || 0), 0)
  return {
    ...stock,
    items,
    totalQty: items.reduce((total, item) => total + (Number(item.qty) || 0), 0),
    totalAmountText: items.some(item => item.amountCents != null) ? (amountCents / 100).toFixed(2) : '—',
  }
}

export function buildStockInPrintModel(stockIn) {
  return buildStockPrintModel(stockIn)
}

export function buildStockOutPrintModel(stockOut) {
  return buildStockPrintModel(stockOut)
}

// 把预览中的单据内容复制到独立打印文档，避免打印后台列表和弹窗遮罩。
export function printDocument(element, title = '打印单据') {
  if (!element) throw new Error('打印内容尚未加载')
  const frame = document.createElement('iframe')
  frame.setAttribute('aria-hidden', 'true')
  frame.style.cssText = 'position:fixed;width:0;height:0;border:0;opacity:0;pointer-events:none'
  document.body.appendChild(frame)
  const printDoc = frame.contentDocument
  printDoc.open()
  printDoc.write('<!doctype html><html lang="zh-CN"><head><meta charset="utf-8"><title></title></head><body></body></html>')
  printDoc.close()
  printDoc.title = title
  const style = printDoc.createElement('style')
  style.textContent = `
    @page { size: A4 landscape; margin: 12mm; }
    * { box-sizing: border-box; }
    body { margin: 0; color: #111; font: 11pt/1.45 "Microsoft YaHei", "SimSun", sans-serif; }
    .print-sheet { width: 100%; }
    .print-sheet h2 { text-align: center; font-size: 20pt; letter-spacing: .55em; margin: 4mm 0 5mm; }
    .print-meta { display: flex; justify-content: space-between; margin-bottom: 3mm; }
    .print-summary { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 2mm 4mm; border: 1px solid #444; padding: 3mm; margin-bottom: 4mm; }
    .print-summary span { overflow-wrap: anywhere; }
    .print-table { width: 100%; border-collapse: collapse; table-layout: fixed; font-size: 9pt; }
    .print-table th, .print-table td { border: 1px solid #444; padding: 2mm 1mm; text-align: center; overflow-wrap: anywhere; vertical-align: middle; }
    .print-table th { background: #eee; }
    .print-table tbody tr { break-inside: avoid; }
    .print-signatures { display: flex; justify-content: space-between; gap: 5mm; margin-top: 12mm; }
    .print-signatures span { white-space: nowrap; }
    .print-signatures i { display: inline-block; width: 22mm; border-bottom: 1px solid #444; }
    .print-table col.col-sequence { width: 4%; }
    .print-table col.col-code { width: 10%; }
    .print-table col.col-name { width: 13%; }
    .print-table col.col-spec { width: 11%; }
    .print-table col.col-unit { width: 5%; }
    .print-table col.col-qty { width: 6%; }
    .print-table col.col-price, .print-table col.col-amount { width: 8%; }
    .print-table col.col-batch { width: 11%; }
    .print-table col.col-date { width: 8%; }
    .print-table col.col-location { width: 8%; }
  `
  printDoc.head.appendChild(style)
  printDoc.body.appendChild(element.cloneNode(true))
  const cleanup = () => { frame.remove() }
  frame.contentWindow.addEventListener('afterprint', cleanup, { once: true })
  return new Promise((resolve, reject) => {
    setTimeout(() => {
      try { frame.contentWindow.focus(); frame.contentWindow.print(); resolve() }
      catch (error) { cleanup(); reject(error) }
    }, 100)
  })
}
