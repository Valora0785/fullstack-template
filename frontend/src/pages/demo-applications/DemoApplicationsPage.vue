<script setup>
import ApplicationStatusBadge from '../../components/applications/ApplicationStatusBadge.vue'
import TableRegion from '../../components/shared/TableRegion.vue'
import { useFundingWorkspace } from '../../workspace/fundingWorkspace.js'

const {
  showApplicationForm,
  addDemoApplication,
  applicationMessage,
  statusFilter,
  visibleApplications,
  statusLabels,
} = useFundingWorkspace()
</script>

<template>
  <section id="applications" class="applications">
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
                class="action-form"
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

            <div class="filter-bar">
              <label>
                审批状态
                <select v-model="statusFilter">
                  <option value="all">全部</option>
                  <option value="pending">待审批</option>
                  <option value="approved">已通过</option>
                  <option value="rejected">已驳回</option>
                </select>
              </label>
            </div>
            <TableRegion label="经费申请表格">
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
  <ApplicationStatusBadge :tone="`${application.status}`">
    {{ statusLabels[application.status] }}
  </ApplicationStatusBadge>
                  </td>
                  <td>{{ application.date }}</td>
                </tr>
                <tr v-if="visibleApplications.length === 0">
                  <td colspan="5">暂无符合条件的申请</td>
                </tr>
                </tbody>
              </table>
            </TableRegion>
          </section>
</template>
