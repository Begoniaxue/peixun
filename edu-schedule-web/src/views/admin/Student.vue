<template>
  <div>
    <div class="page-header">
      <el-input v-model="searchKey" placeholder="搜索学员姓名/手机号" style="width: 240px; margin-right: 12px" clearable @clear="fetchList" @keyup.enter="fetchList" />
      <el-button type="primary" @click="fetchList">搜索</el-button>
      <el-button type="success" @click="handleAdd">新增学员</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="className" label="所在班级" />
      <el-table-column prop="remainingHours" label="剩余课时" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '在读' ? 'success' : 'info'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleViewHours(row)">课时查询</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑学员' : '新增学员'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="在读" value="在读" />
            <el-option label="休学" value="休学" />
            <el-option label="毕业" value="毕业" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="hoursVisible" title="课时详情" width="500px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="总课时">{{ hoursData.totalHours }}</el-descriptions-item>
        <el-descriptions-item label="已消耗">{{ hoursData.consumedHours }}</el-descriptions-item>
        <el-descriptions-item label="剩余课时">{{ hoursData.remainingHours }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStudentList, addStudent, updateStudent, deleteStudent, getStudentHours } from '../../api/student'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKey = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const hoursVisible = ref(false)
const hoursData = ref({})

const form = reactive({ id: null, name: '', phone: '', status: '在读', remark: '' })

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getStudentList({ page: page.value, pageSize: pageSize.value, searchKey: searchKey.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', phone: '', status: '在读', remark: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该学员？', '提示', { type: 'warning' })
  await deleteStudent(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

async function handleViewHours(row) {
  const res = await getStudentHours(row.id)
  hoursData.value = res.data || {}
  hoursVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateStudent(form.id, form)
  } else {
    await addStudent(form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchList()
}

onMounted(() => fetchList())
</script>

<style scoped>
.page-header { margin-bottom: 16px; display: flex; align-items: center; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
