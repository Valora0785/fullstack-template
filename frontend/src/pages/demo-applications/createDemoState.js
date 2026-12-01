import { ref, computed } from 'vue'

export function createDemoState() {
  const statusFilter = ref('all')

  const showApplicationForm = ref(false)

  const demoApplications = ref([
    { id: 1, purpose: '购买传感器实验耗材', project: '传感器研究项目', amount: '¥600.00', status: 'pending', date: '2026-11-28' },
    { id: 2, purpose: '租用实验设备', project: '传感器研究项目', amount: '¥320.00', status: 'approved', date: '2026-11-27' },
    { id: 3, purpose: '购买数据采集配件', project: '传感器研究项目', amount: '¥180.00', status: 'rejected', date: '2026-11-26' },
  ])

  const statusLabels = {
    pending: '待审批',
    approved: '已通过',
    rejected: '已驳回',
  }

  const visibleApplications = computed(() => {
    if (statusFilter.value === 'all') {
      return demoApplications.value
    }

    const applicationMessage = ref('')

    function addDemoApplication(event) {
      const form = event.currentTarget
      const fields = new FormData(form)
      const purpose = fields.get('purpose').trim()

      if (!purpose) {
        applicationMessage.value = '请输入申请事项。'
        return
      }

      demoApplications.value.unshift({
        id: crypto.randomUUID(),
        purpose,
        project: fields.get('project'),
        amount: `¥${Number(fields.get('amount')).toFixed(2)}`,
        status: 'pending',
        date: new Date().toLocaleDateString('zh-CN'),
      })

      statusFilter.value = 'all'
      form.reset()
      showApplicationForm.value = false
      applicationMessage.value = '演示申请已添加。'
    }

    return demoApplications.value.filter(application => application.status === statusFilter.value)
  })

  const applicationMessage = ref('')

  return {
    statusFilter,
    showApplicationForm,
    demoApplications,
    statusLabels,
    visibleApplications,
    applicationMessage,
  }
}
