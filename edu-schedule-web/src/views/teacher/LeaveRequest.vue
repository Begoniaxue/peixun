<template>
  <div>
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">申请请假</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="type" label="类型" width="100">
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
    </el-table>

    <el-dialog v-model="dialogVisible" title="申请请假" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type">
            <el-option label="调课" value="调课" />
            <el-option label="停课" value="停课" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联排课" prop="scheduleId">
          <el-select v-model="form.scheduleId" placeholder="请选择排课">
            <el-option v-for="s in scheduleOptions" :key="s.id" :label="`${s.courseName} ${s.startTime}`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLeaveRequestList, addLeaveRequest } from '../../api/leaveRequest'
import { getMySchedule } from '../../api/schedule'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const formRef = ref(null)
const scheduleOptions = ref([])

const form = reactive({ type: '调课', scheduleId: null, reason: '' })

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  scheduleId: [{ required: true, message: '请选择关联排课', trigger: 'change' }],
  reason: [{ required: true, message: '请输入原因', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getLeaveRequestList({ pageSize: 999 })
    tableData.value = res.data.list || []
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  Object.assign(form, { type: '调课', scheduleId: null, reason: '' })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  await addLeaveRequest(form)
  ElMessage.success('提交成功')
  dialogVisible.value = false
  fetchList()
}

onMounted(async () => {
  fetchList()
  const res = await getMySchedule({})
  scheduleOptions.value = res.data || []
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
</style>
