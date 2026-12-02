import { ref } from 'vue'

export function createDashboardTrendState(fetchTrend) {
  const rows = ref([])
  const days = ref(7)
  const renderedDays = ref(7)
  const loading = ref(false)
  const error = ref('')
  let requestVersion = 0

  async function load() {
    const version = ++requestVersion
    loading.value = true
    error.value = ''
    try {
      const result = await fetchTrend(days.value)
      if (version === requestVersion) {
        rows.value = Array.isArray(result) ? result : []
        renderedDays.value = days.value
      }
    } catch (e) {
      if (version === requestVersion) error.value = e.message || '请求失败'
    } finally {
      if (version === requestVersion) loading.value = false
    }
  }

  function changeDays(nextDays) {
    if (![7, 30].includes(nextDays) || nextDays === days.value) return
    days.value = nextDays
    load()
  }

  return { rows, days, renderedDays, loading, error, load, changeDays }
}
