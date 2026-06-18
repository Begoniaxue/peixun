<template>
  <div>
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">新增教室</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="教室名称" />
      <el-table-column prop="capacity" label="容纳人数" width="100" />
      <el-table-column prop="equipment" label="设备" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '可用' ? 'success' : 'danger'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleOccupancy(row)">占用查询</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑教室' : '新增教室'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="教室名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="设备">
          <el-input v-model="form.equipment" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="可用" value="可用" />
            <el-option label="停用" value="停用" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="occupancyVisible" title="教室占用查询" width="600px">
      <el-date-picker v-model="occupancyDate" type="date" placeholder="选择日期" @change="fetchOccupancy" />
      <el-table :data="occupancyData" border style="margin-top: 12px">
        <el-table-column prop="startTime" label="开始时间" />
        <el-table-column prop="endTime" label="结束时间" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="teacherName" label="教师" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getClassroomList, addClassroom, updateClassroom, deleteClassroom, getClassroomOccupancy } from '../../api/classroom'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDay } from '../../utils'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const occupancyVisible = ref(false)
const occupancyDate = ref('')
const occupancyData = ref([])
const currentClassroomId = ref(null)

const form = reactive({ id: null, name: '', capacity: 1, equipment: '', status: '可用' })

const rules = {
  name: [{ required: true, message: '请输入教室名称', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getClassroomList({ page: page.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', capacity: 1, equipment: '', status: '可用' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该教室？', '提示', { type: 'warning' })
  await deleteClassroom(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

function handleOccupancy(row) {
  currentClassroomId.value = row.id
  occupancyDate.value = ''
  occupancyData.value = []
  occupancyVisible.value = true
}

async function fetchOccupancy() {
  if (!occupancyDate.value) return
  const res = await getClassroomOccupancy(currentClassroomId.value, { date: formatDay(occupancyDate.value) })
  occupancyData.value = res.data || []
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateClassroom(form.id, form)
  } else {
    await addClassroom(form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchList()
}

onMounted(() => fetchList())
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
