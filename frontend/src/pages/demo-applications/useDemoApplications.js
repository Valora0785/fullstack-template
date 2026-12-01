export function useDemoApplications(state) {
  const {
    applicationMessage,
    demoApplications,
    showApplicationForm,
    statusFilter,
  } = state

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

  return {
    addDemoApplication,
  }
}
