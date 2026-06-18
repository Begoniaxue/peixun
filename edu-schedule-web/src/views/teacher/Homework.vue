<template>
  <div>
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">布置作业</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="作业标题" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="deadline" label="截止时间" width="160" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '进行中' ? 'success' : 'info'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑作业' : '布置作业'" width="550px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="作业标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="课程" prop="scheduleId">
          <el-select v-model="form.scheduleId" placeholder="请选择课程排课">
            <el-option v-for="s in scheduleOptions" :key="s.id" :label="`${s.courseName} - ${s.className}`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止时间" prop="deadline">
          <el-date-picker v-model="form.deadline" type="datetime" placeholder="选择截止时间" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getHomeworkList, addHomework, updateHomework, deleteHomework } from '../../api/homework'
import { getMySchedule } from '../../api/schedule'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const scheduleOptions = ref([])

const form = reactive({ id: null, title: '', scheduleId: null, deadline: '', content: '' })

const rules = {
  title: [{ required: true, message: '请输入作业标题', trigger: 'blur' }],
  scheduleId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  content: [{ required: true, message: '请输入作业内容', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getHomeworkList({ page: page.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, title: '', scheduleId: null, deadline: '', content: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该作业？', '提示', { type: 'warning' })
  await deleteHomework(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateHomework(form.id, form)
  } else {
    await addHomework(form)
  }
  ElMessage.success('操作成功')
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
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
