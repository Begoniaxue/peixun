<template>
  <div>
    <div class="page-header">
      <el-select v-model="statusFilter" placeholder="按状态筛选" clearable @change="fetchList" style="width: 160px; margin-right: 12px">
        <el-option label="待审批" value="待审批" />
        <el-option label="已通过" value="已通过" />
        <el-option label="已拒绝" value="已拒绝" />
      </el-select>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="teacherName" label="申请教师" width="120" />
      <el-table-column prop="type" label="申请类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.type === '调课' ? 'warning' : 'danger'">{{ row.type }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column prop="scheduleInfo" label="关联排课" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '已通过' ? 'success' : row.status === '已拒绝' ? 'danger' : 'warning'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="160" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === '待审批'">
            <el-button type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button type="danger" link @click="handleReject(row)">拒绝</el-button>
          </template>
          <span v-else style="color: #999">已处理</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      class="pagination"
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />

    <el-dialog v-model="rejectVisible" title="拒绝原因" width="400px">
      <el-input v-model="rejectReason" type="textarea" :rows="3" placeholder="请输入拒绝原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmReject">确定拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getLeaveRequestList, approveLeaveRequest, rejectLeaveRequest } from '../../api/leaveRequest'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref('')
const rejectVisible = ref(false)
const rejectReason = ref('')
const currentId = ref(null)

async function fetchList() {
  loading.value = true
  try {
    const res = await getLeaveRequestList({ page: page.value, pageSize: pageSize.value, status: statusFilter.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function handleApprove(row) {
  await ElMessageBox.confirm('确定通过该申请？', '提示', { type: 'info' })
  await approveLeaveRequest(row.id, {})
  ElMessage.success('已通过')
  fetchList()
}

function handleReject(row) {
  currentId.value = row.id
  rejectReason.value = ''
  rejectVisible.value = true
}

async function confirmReject() {
  if (!rejectReason.value) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  await rejectLeaveRequest(currentId.value, { reason: rejectReason.value })
  ElMessage.success('已拒绝')
  rejectVisible.value = false
  fetchList()
}

onMounted(() => fetchList())
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
