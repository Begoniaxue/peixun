<template>
  <div>
    <div class="page-header" style="margin-bottom: 16px; display: flex; gap: 12px; align-items: center;">
      <el-input v-model="searchName" placeholder="搜索课程名称" clearable style="width: 240px" @clear="fetchList" @keyup.enter="fetchList" />
      <el-select v-model="searchStatus" placeholder="课程状态" clearable style="width: 140px" @change="fetchList">
        <el-option label="上架" :value="1" />
        <el-option label="下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="fetchList">查询</el-button>
      <el-button type="success" @click="handleAdd">新增课程</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="课程名称" />
      <el-table-column prop="totalHours" label="总课时" width="100" />
      <el-table-column prop="durationMin" label="单次时长(分钟)" width="130" />
      <el-table-column prop="ageRange" label="适用年龄段" width="120" />
      <el-table-column prop="description" label="描述" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleToggleStatus(row)">
            {{ row.status === 1 ? '下架' : '上架' }}
          </el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      class="pagination"
      style="margin-top: 16px; justify-content: flex-end; display: flex;"
      v-model:current-page="page"
      v-model:page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课程' : '新增课程'" width="540px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="课程名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入课程名称" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="总课时(节)" prop="totalHours">
          <el-input-number v-model="form.totalHours" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="单次时长(分钟)" prop="durationMin">
          <el-select v-model="form.durationMin" placeholder="请选择单次课时长" style="width: 100%">
            <el-option label="30 分钟" :value="30" />
            <el-option label="45 分钟" :value="45" />
            <el-option label="60 分钟" :value="60" />
            <el-option label="90 分钟" :value="90" />
            <el-option label="120 分钟" :value="120" />
          </el-select>
        </el-form-item>
        <el-form-item label="适用年龄段" prop="ageRange">
          <el-input v-model="form.ageRange" placeholder="例：4-6岁" />
        </el-form-item>
        <el-form-item label="课程描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="课程描述(可选)" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getCourseList, addCourse, updateCourse, deleteCourse, updateCourseStatus } from '../../api/course'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const searchName = ref('')
const searchStatus = ref(null)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  totalHours: 1,
  durationMin: 60,
  ageRange: '',
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  totalHours: [{ required: true, message: '请输入总课时', trigger: 'blur' }],
  durationMin: [{ required: true, message: '请选择单次课时长', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getCourseList({
      name: searchName.value,
      status: searchStatus.value,
      page: page.value,
      pageSize: pageSize.value
    })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', totalHours: 1, durationMin: 60, ageRange: '', description: '' })
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    totalHours: row.totalHours,
    durationMin: row.durationMin,
    ageRange: row.ageRange || '',
    description: row.description || ''
  })
  dialogVisible.value = true
}

async function handleToggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  const action = target === 0 ? '下架' : '上架'
  await ElMessageBox.confirm(`确定${action}该课程？`, '提示', { type: 'warning' })
  await updateCourseStatus(row.id, target)
  ElMessage.success(`${action}成功`)
  fetchList()
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该课程？删除后无法恢复。', '提示', { type: 'warning' })
  await deleteCourse(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateCourse(form.id, form)
    } else {
      await addCourse(form)
    }
    ElMessage.success('操作成功')
    nextTick(() => {
      dialogVisible.value = false
      fetchList()
    })
  } finally {
    submitting.value = false
  }
}

onMounted(() => fetchList())
</script>
