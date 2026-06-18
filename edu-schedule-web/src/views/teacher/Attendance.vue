<template>
  <div>
    <div class="page-header">
      <el-date-picker v-model="selectedDate" type="date" placeholder="选择日期" @change="fetchList" />
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="startTime" label="开始时间" width="100" />
      <el-table-column prop="endTime" label="结束时间" width="100" />
      <el-table-column prop="studentName" label="学员" width="120" />
      <el-table-column prop="attendanceStatus" label="签到状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.attendanceStatus === '已到' ? 'success' : row.attendanceStatus === '迟到' ? 'warning' : 'danger'">{{ row.attendanceStatus || '未签到' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="success" size="small" @click="handleAttendance(row, '已到')">已到</el-button>
          <el-button type="warning" size="small" @click="handleAttendance(row, '迟到')">迟到</el-button>
          <el-button type="danger" size="small" @click="handleAttendance(row, '缺席')">缺席</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="batchVisible" title="批量签到" width="500px">
      <el-table :data="batchList" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="studentName" label="学员" />
      </el-table>
      <div style="margin-top: 12px">
        <el-button type="success" @click="batchSubmit('已到')">全部已到</el-button>
        <el-button type="danger" @click="batchSubmit('缺席')">全部缺席</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAttendanceList, submitAttendance } from '../../api/attendance'
import { ElMessage } from 'element-plus'
import { formatDay } from '../../utils'

const loading = ref(false)
const tableData = ref([])
const selectedDate = ref(new Date())
const batchVisible = ref(false)
const batchList = ref([])
const selectedStudents = ref([])

async function fetchList() {
  loading.value = true
  try {
    const res = await getAttendanceList({ date: formatDay(selectedDate.value) })
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleAttendance(row, status) {
  await submitAttendance({ scheduleId: row.scheduleId, studentId: row.studentId, status })
  ElMessage.success('签到成功')
  fetchList()
}

function handleSelectionChange(val) {
  selectedStudents.value = val
}

async function batchSubmit(status) {
  const data = selectedStudents.value.map(s => ({
    scheduleId: s.scheduleId,
    studentId: s.studentId,
    status
  }))
  await submitAttendance(data)
  ElMessage.success('批量签到成功')
  batchVisible.value = false
  fetchList()
}

onMounted(() => fetchList())
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
</style>
