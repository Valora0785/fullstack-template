<script setup>
import { computed, onMounted, ref } from 'vue'

const loginMessage = ref('')
const isLoggedIn = ref(false)
const currentUserId = ref(null)
const isLoggingIn = ref(false)
const isCheckingSession = ref(true)
const statusFilter = ref('all')
const activePage = ref('dashboard')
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

const projects = ref(null)
const projectsMessage = ref('')

const ownApplications = ref([])
const ownApplicationsMessage = ref('')
const ownApplicationsProjectId = ref(null)
const isSubmittingDraft = ref(false)

async function loadOwnApplications(projectId) {
  ownApplicationsProjectId.value = projectId
  ownApplications.value = []
  ownApplicationsMessage.value = '正在加载申请…'

  try {
    const response = await fetch(`/api/projects/${projectId}/applications/me`)

    if (!response.ok) {
      ownApplicationsMessage.value = `申请加载失败（HTTP ${response.status}）`
      return
    }

    const applications = await response.json()
    ownApplications.value = applications
    ownApplicationsMessage.value = applications.length ? '' : '这个项目暂无我的申请。'
  } catch {
    ownApplicationsMessage.value = '无法连接申请服务，请重试。'
  }
}

async function submitOwnDraft(applicationId) {
  const projectId = ownApplicationsProjectId.value
  if (projectId === null || isSubmittingDraft.value) return

  isSubmittingDraft.value = true
  ownApplicationsMessage.value = ''

  try {
    const response = await fetch(
        `/api/projects/${projectId}/drafts/${applicationId}/submit`,
        { method: 'POST' },
    )

    if (response.status !== 204) {
      ownApplicationsMessage.value = `提交失败（HTTP ${response.status}）`
      return
    }

    await loadOwnApplications(projectId)
  } catch {
    ownApplicationsMessage.value = '无法连接申请服务，请重试。'
  } finally {
    isSubmittingDraft.value = false
  }
}

const pendingApplications = ref([])
const pendingApplicationsMessage = ref('')
const pendingProjectId = ref(null)
const isApproving = ref(false)

async function loadPendingApplications(projectId) {
  pendingProjectId.value = projectId
  pendingApplications.value = []
  pendingApplicationsMessage.value = '正在加载待审批申请…'

  try {
    const response = await fetch(`/api/projects/${projectId}/applications/pending`)

    if (!response.ok) {
      pendingApplicationsMessage.value = response.status === 403
          ? '当前账号没有此项目的教师审批权限。'
          : `待审批列表加载失败（HTTP ${response.status}）`
      return
    }

    pendingApplications.value = await response.json()
    pendingApplicationsMessage.value = pendingApplications.value.length
        ? ''
        : '这个项目暂无分配给你的待审批申请。'
  } catch {
    pendingApplicationsMessage.value = '无法加载待审批列表，请重试。'
  }
}

async function approveApplication(event, applicationId) {
  const projectId = pendingProjectId.value
  if (projectId === null || isApproving.value) return

  const fields = new FormData(event.currentTarget)
  const approvedFen = Math.round(Number(fields.get('approvedAmount')) * 100)
  isApproving.value = true
  pendingApplicationsMessage.value = ''

  try {
    const response = await fetch(
        `/api/projects/${projectId}/applications/${applicationId}/approve`,
        {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ approvedFen }),
        },
    )

    if (response.status !== 204) {
      pendingApplicationsMessage.value = `批准失败（HTTP ${response.status}）`
      return
    }

    await loadPendingApplications(projectId)
  } catch {
    pendingApplicationsMessage.value = '无法连接审批服务，请重试。'
  } finally {
    isApproving.value = false
  }
}

const pendingSettlements = ref([])
const pendingSettlementsMessage = ref('')

async function loadPendingSettlements(projectId) {
  pendingSettlements.value = []
  pendingSettlementsMessage.value = '正在加载待结算申请…'

  try {
    const response = await fetch(`/api/projects/${projectId}/applications/pending-settlement`)

    if (!response.ok) {
      pendingSettlementsMessage.value = response.status === 403
          ? '当前账号没有此项目的财务结算权限。'
          : `待结算列表加载失败（HTTP ${response.status}）`
      return
    }

    pendingSettlements.value = await response.json()
    pendingSettlementsMessage.value = pendingSettlements.value.length
        ? ''
        : '这个项目暂无待结算申请。'
  } catch {
    pendingSettlementsMessage.value = '无法加载待结算列表，请重试。'
  }
}

async function loadProjects() {
  projectsMessage.value = '正在加载项目…'

  try {
    const response = await fetch('/api/projects/me')
    if (!response.ok) {
      projectsMessage.value = response.status === 401
          ? '请重新登录后查看项目。'
          : `项目加载失败（HTTP ${response.status}）`
      return
    }

    projects.value = await response.json()
    projectsMessage.value = ''
  } catch {
    projectsMessage.value = '无法读取项目列表，请稍后重试。'
  }
}

async function login(event) {
  if (isLoggingIn.value) return
  isLoggingIn.value = true
  const form = event.currentTarget
  const fields = new FormData(form)
  loginMessage.value = ''
  projects.value = null
  projectsMessage.value = ''

  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        username: fields.get('username'),
        password: fields.get('password'),
      }),
    })

    if (response.status === 204) {
      form.reset()
      loginMessage.value = '登录成功'
      activePage.value = 'dashboard'
      isLoggedIn.value = true
      await loadProjects()
      return
    }

    if (response.status === 401) {
      loginMessage.value = '用户名或密码不正确，请重试。'
    } else {
      loginMessage.value = `登录失败（HTTP ${response.status}），请稍后重试。`
    }
  } catch {
    loginMessage.value = '无法连接登录服务，请稍后重试。'
  } finally {
    isLoggingIn.value = false
  }
}

onMounted(async () => {
  try {
    const response = await fetch('/api/auth/me')

    if (response.ok) {
      const user = await response.json()
      currentUserId.value = user.userId
      isLoggedIn.value = true
      await loadProjects()
    } else if (response.status === 401) {
      window.history.replaceState(null, '', '/')
    } else {
      loginMessage.value = '暂时无法确认登录状态，请重试。'
    }
  } catch {
    loginMessage.value = '无法连接登录服务，请稍后重试。'
  } finally {
    isCheckingSession.value = false
  }
})

const logoutMessage = ref('')

async function logout() {
  logoutMessage.value = ''

  try {
    const response = await fetch('/api/auth/logout', { method: 'POST' })

    if (response.status === 204) {
      isLoggedIn.value = false
      projects.value = null
      projectsMessage.value = ''
      pendingApplications.value = []
      pendingApplicationsMessage.value = ''
      pendingSettlements.value = []
      pendingSettlementsMessage.value = ''
      loginMessage.value = ''
      window.history.replaceState(null, '', '/')
      return
    }

    logoutMessage.value = `退出失败（HTTP ${response.status}），请重试。`
  } catch {
    logoutMessage.value = '无法连接登录服务，请稍后重试。'
  }
}
</script>

<template>
  <main :class="{ 'login-page': !isCheckingSession && !isLoggedIn }">
    <p v-if="isCheckingSession" role="status">正在检查登录状态…</p>
    <form v-else-if="!isLoggedIn" @submit.prevent="login" class="login-card">
      <h1 class="login-title">科研经费管理系统</h1>
      <p role="status">{{ loginMessage }}</p>
      <label>
        用户名
        <input name="username" autocomplete="username" required />
      </label>

      <label>
        密码
        <input name="password" type="password" autocomplete="current-password" required />
      </label>

      <button type="submit" :disabled="isLoggingIn">
        {{ isLoggingIn ? '登录中…' : '登录' }}
      </button>
    </form>
    <template v-else>

    <nav class="main-nav" aria-label="主导航">
      <button
          type="button"
          :aria-current="activePage === 'dashboard' ? 'page' : null"
          @click="activePage = 'dashboard'"
      >
        经费工作台
      </button>
      <button
          type="button"
          :aria-current="activePage === 'applications' ? 'page' : null"
          @click="activePage = 'applications'"
      >
        经费申请
      </button>
    </nav>
      <p v-if="currentUserId !== null">当前用户编号：{{ currentUserId }}</p>
      <button type="button" @click="logout">退出登录</button>
      <p v-if="logoutMessage" role="status">{{ logoutMessage }}</p>

    <section v-show="activePage === 'dashboard'">

    <h2>经费工作台</h2>
    <div class="budget-grid">
      <div class="budget-card">
        <p>项目总预算（演示）</p>
        <strong class="budget-amount">¥10,000.00</strong>
      </div>

      <div class="budget-card budget-card--available">
        <p>可用预算（演示）</p>
        <strong class="budget-amount">¥7,000.00</strong>
      </div>

      <div class="budget-card">
        <p>冻结金额（演示）</p>
        <strong class="budget-amount">¥1,500.00</strong>
      </div>

      <div class="budget-card">
        <p>已使用金额（演示）</p>
        <strong class="budget-amount">¥1,500.00</strong>
      </div>
    </div>

    <section class="budget-breakdown">
      <h3>预算构成（演示）</h3>
      <div class="budget-bar" aria-hidden="true">
        <span></span>
        <span></span>
        <span></span>
      </div>
      <p class="budget-legend">可用 70% · 冻结 15% · 已使用 15%</p>
    </section>

    <section class="budget-breakdown">
      <h3>最近经费申请</h3>
      <ul>
        <li v-for="application in demoApplications.slice(0, 3)" :key="application.id">
          {{ application.purpose }} · {{ application.amount }} · {{ statusLabels[application.status] }}
        </li>
      </ul>
      <button type="button" @click="activePage = 'applications'">查看经费申请</button>
    </section>
    </section>

    <section id="applications" v-show="activePage === 'applications'" class="applications">
      <div class="applications-header">
        <h2>经费申请</h2>
        <button
            type="button"
            class="new-application-button"
            :aria-expanded="showApplicationForm"
            aria-controls="new-application-fields"
            @click="showApplicationForm = !showApplicationForm"
        >
          {{ showApplicationForm ? '收起表单' : '新建申请' }}
        </button>
      </div>

      <form
          v-show="showApplicationForm"
          id="new-application-fields"
          @submit.prevent="addDemoApplication"
      >
        <label>
          申请事项
          <input name="purpose" required />
        </label>
        <label>
          所属项目
          <select name="project">
            <option>传感器研究项目</option>
          </select>
        </label>
        <label>
          申请金额（元）
          <input name="amount" type="number" min="0.01" step="0.01" required />
        </label>
        <button type="submit">添加演示申请</button>
      </form>
      <p role="status">{{ applicationMessage }}</p>

      <label>
        审批状态
        <select v-model="statusFilter">
          <option value="all">全部</option>
          <option value="pending">待审批</option>
          <option value="approved">已通过</option>
          <option value="rejected">已驳回</option>
        </select>
      </label>
      <div class="application-table-wrap" tabindex="0" role="region" aria-label="经费申请表格">
        <table class="application-table">
          <caption>演示记录</caption>
          <thead>
          <tr>
            <th scope="col">申请事项</th>
            <th scope="col">所属项目</th>
            <th scope="col" class="amount-cell">申请金额</th>
            <th scope="col">审批状态</th>
            <th scope="col">提交时间</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="application in visibleApplications" :key="application.id" class="application-row">
            <td>{{ application.purpose }}</td>
            <td>{{ application.project }}</td>
            <td class="amount-cell">{{ application.amount }}</td>
            <td>
  <span class="status-badge" :class="`status-badge--${application.status}`">
    {{ statusLabels[application.status] }}
  </span>
            </td>
            <td>{{ application.date }}</td>
          </tr>
          <tr v-if="visibleApplications.length === 0">
            <td colspan="5">暂无符合条件的申请</td>
          </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-if="projects !== null || projectsMessage">
      <h2>我的项目</h2>
      <p v-if="projectsMessage" role="status">{{ projectsMessage }}</p>
      <p v-else-if="projects.length === 0">暂无所属项目</p>
      <ul v-else>
        <li v-for="project in projects" :key="project.projectId">
          {{ project.name }}（编号 {{ project.projectId }}）
          <button type="button"
                  :disabled="isSubmittingDraft"
                  @click="loadOwnApplications(project.projectId)">
            查看我的申请
          </button>
          <button type="button" @click="loadPendingApplications(project.projectId)" :disabled="isApproving">
            查看待审批
          </button>
          <button type="button" @click="loadPendingSettlements(project.projectId)">
            查看待结算
          </button>
        </li>
      </ul>
      <p v-if="ownApplicationsMessage" role="status">{{ ownApplicationsMessage }}</p>
      <h3 v-if="ownApplications.length">我的申请记录</h3>
      <ul v-if="ownApplications.length">
        <li v-for="application in ownApplications" :key="application.applicationId">
          {{ application.purpose }} · ¥{{ (application.requestedFen / 100).toFixed(2) }}
          · {{ application.status }}
          <button
              v-if="application.status === 'DRAFT'"
              type="button"
              :disabled="isSubmittingDraft"
              @click="submitOwnDraft(application.applicationId)"
          >
            提交申请
          </button>
        </li>
      </ul>
      <p v-if="pendingApplicationsMessage" role="status">
        {{ pendingApplicationsMessage }}
      </p>
      <h3 v-if="pendingApplications.length">待审批申请</h3>
      <ul v-if="pendingApplications.length">
        <li v-for="application in pendingApplications" :key="application.applicationId">
          {{ application.purpose }} · ¥{{ (application.requestedFen / 100).toFixed(2) }}
          <form @submit.prevent="approveApplication($event, application.applicationId)">
            <label>
              批准金额（元）
              <input
                  name="approvedAmount"
                  type="number"
                  min="0.01"
                  :max="application.requestedFen / 100"
                  step="0.01"
                  required
              />
            </label>
            <button type="submit" :disabled="isApproving">批准</button>
          </form>
        </li>
      </ul>
      <p v-if="pendingSettlementsMessage" role="status">
        {{ pendingSettlementsMessage }}
      </p>
      <h3 v-if="pendingSettlements.length">待结算申请</h3>
      <ul v-if="pendingSettlements.length">
        <li v-for="application in pendingSettlements" :key="application.applicationId">
          {{ application.purpose }}
          · 申请 ¥{{ (application.requestedFen / 100).toFixed(2) }}
          · 批准 ¥{{ (application.approvedFen / 100).toFixed(2) }}
        </li>
      </ul>
    </section>
    </template>
  </main>
</template>

<style scoped>
.budget-card {
  padding: 16px;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
  color: #30362f;
  font-size: 14px;
}

.budget-amount {
  display: block;
  margin-top: 4px;
  font-size: 26px;
}

.budget-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-top: 16px;
}

.budget-card--available .budget-amount {
  color: #286044;
}

@media (max-width: 900px) {
  .budget-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 480px) {
  .budget-grid {
    grid-template-columns: 1fr;
  }
}

.budget-breakdown {
  margin-top: 16px;
  padding: 16px;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
}

.budget-bar {
  display: grid;
  grid-template-columns: 70fr 15fr 15fr;
  height: 12px;
  margin: 12px 0 8px;
  overflow: hidden;
  border-radius: 999px;
}

.budget-bar span:nth-child(1) {
  background: #54836a;
}

.budget-bar span:nth-child(2) {
  background: #d2a364;
}

.budget-bar span:nth-child(3) {
  background: #84939f;
}

.budget-legend {
  font-size: 14px;
  color: #485248;
}

.applications {
  margin-top: 16px;
}

.application-table-wrap {
  overflow-x: auto;
  border: 1px solid #e4e7e1;
  border-radius: 12px;
  background: #fff;
  color: #30362f;
}

.application-table-wrap:focus-visible {
  outline: 2px solid #286044;
  outline-offset: 2px;
}

.application-table {
  width: 100%;
  min-width: 620px;
  border-collapse: collapse;
  font-size: 14px;
}

.application-table caption,
.application-table th,
.application-table td {
  padding: 12px;
  text-align: left;
}

.application-table th {
  border-bottom: 1px solid #e4e7e1;
}

.application-table .amount-cell {
  text-align: right;
  white-space: nowrap;
}

.status-badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 13px;
  white-space: nowrap;
}

.status-badge--pending {
  background: #fff0d8;
  color: #75450e;
}

.status-badge--approved {
  background: #e4f2e8;
  color: #286044;
}

.status-badge--rejected {
  background: #fbe7e7;
  color: #8c3030;
}

.application-row > td {
  transition: background-color 150ms ease;
}

.application-row:hover > td {
  background-color: #f4f5f3;
}

.applications-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px 16px;
  margin-bottom: 12px;
}

.new-application-button {
  padding: 8px 14px;
  border: 0;
  border-radius: 8px;
  background: #286044;
  color: #fff;
  font: inherit;
  cursor: pointer;
}

.new-application-button:focus-visible {
  outline: 2px solid #286044;
  outline-offset: 3px;
}

.main-nav button {
  padding: 8px 12px;
  border: 0;
  border-radius: 8px;
  background: transparent;
  color: #30362f;
  font: inherit;
  cursor: pointer;
}

.main-nav button[aria-current='page'] {
  background: #e4f2e8;
  color: #286044;
  font-weight: 600;
}

.main-nav button:focus-visible {
  outline: 2px solid #286044;
  outline-offset: 2px;
}

.login-card {
  box-sizing: border-box;
  width: 100%;
  max-width: 400px;
  margin: 24px auto 0;
  padding: 24px;
  display: grid;
  gap: 16px;
  background: #fff;
  border: 1px solid #e4e7e1;
  border-radius: 16px;
}

.login-card label {
  display: grid;
  gap: 6px;
}

.login-card input {
  box-sizing: border-box;
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #d7ded5;
  border-radius: 8px;
  font: inherit;
}

.login-card button {
  padding: 10px 12px;
  border: 0;
  border-radius: 8px;
  background: #426b55;
  color: #fff;
  font: inherit;
}

.login-card button:disabled {
  opacity: 0.6;
}

.login-title {
  text-align: center;
}

:global(body:has(.login-page)) {
  background-color: #f7f5ef;
}
</style>