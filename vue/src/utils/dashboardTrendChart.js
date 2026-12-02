const width = 960
const height = 320
const left = 68
const right = 24
const top = 18
const bottom = 54

function axisStep(maximum) {
  if (maximum <= 0) return 1
  const rough = maximum / 4
  const magnitude = 10 ** Math.floor(Math.log10(rough))
  const ratio = rough / magnitude
  return Math.max(1, (ratio <= 1 ? 1 : ratio <= 2 ? 2 : ratio <= 5 ? 5 : 10) * magnitude)
}

// 生成固定视图坐标与整数量级刻度，空日期由后端补零。
export function dashboardTrendChart(rows = [], metric = 'qty') {
  const inKey = metric === 'count' ? 'inCount' : 'inQty'
  const outKey = metric === 'count' ? 'outCount' : 'outQty'
  const values = rows.flatMap(row => [Number(row[inKey]) || 0, Number(row[outKey]) || 0])
  const maximum = Math.max(0, ...values)
  const step = axisStep(maximum)
  const axisMax = Math.max(step, Math.ceil(maximum / step) * step)
  const plotWidth = width - left - right
  const plotHeight = height - top - bottom
  const position = (row, index, key) => ({
    date: row.date,
    value: Number(row[key]) || 0,
    x: left + (rows.length === 1 ? plotWidth / 2 : index * plotWidth / Math.max(1, rows.length - 1)),
    y: top + plotHeight * (1 - (Number(row[key]) || 0) / axisMax),
  })
  const inbound = rows.map((row, index) => position(row, index, inKey))
  const outbound = rows.map((row, index) => position(row, index, outKey))
  const path = points => points.map((point, index) => `${index ? 'L' : 'M'} ${point.x} ${point.y}`).join(' ')
  const labelStep = Math.max(1, Math.ceil((rows.length - 1) / 6))
  const labels = inbound.filter((_, index) => index % labelStep === 0 || index === rows.length - 1)
  const ticks = Array.from({ length: Math.round(axisMax / step) + 1 }, (_, index) => ({
    value: index * step,
    y: top + plotHeight * (1 - index * step / axisMax),
  }))
  return { width, height, left, right, top, bottom, ticks, labels, inbound, outbound,
    inPath: path(inbound), outPath: path(outbound), hasActivity: maximum > 0 }
}
