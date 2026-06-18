<template>
  <div>
    <div class="page-header">
      <el-date-picker v-model="weekStart" type="week" format="YYYY 第 ww 周" placeholder="选择周" @change="fetchSchedule" />
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="date" label="日期" width="120" />
      <el-table-column prop="startTime" label="开始时间" width="100" />
      <el-table-column prop="endTime" label="结束时间" width="100" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="classroomName" label="教室" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '正常' ? 'success' : row.status === '已调课' ? 'warning' : 'danger'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMySchedule } from '../../api/schedule'
import { formatDay } from '../../utils'

const loading = ref(false)
const tableData = ref([])
const weekStart = ref(new Date())

async function fetchSchedule() {
  loading.value = true
  try {
    const res = await getMySchedule({ weekStart: formatDay(weekStart.value) })
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(() => fetchSchedule())
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
</style>
