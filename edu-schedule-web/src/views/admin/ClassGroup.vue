<template>
  <div>
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">新增班级</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="班级名称" />
      <el-table-column prop="courseName" label="关联课程" />
      <el-table-column prop="teacherName" label="授课教师" />
      <el-table-column prop="studentCount" label="学员数" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '在读' ? 'success' : 'info'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="handleAssign(row)">分班</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑班级' : '新增班级'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="班级名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="关联课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师">
            <el-option v-for="t in teacherOptions" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option label="在读" value="在读" />
            <el-option label="结课" value="结课" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="assignVisible" title="分班操作" width="500px">
      <el-transfer v-model="assignedStudents" :data="allStudents" :titles="['未分配', '已分配']" />
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAssignSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getClassGroupList, addClassGroup, updateClassGroup, deleteClassGroup, assignStudents } from '../../api/classGroup'
import { getCourseList } from '../../api/course'
import { getTeacherList } from '../../api/teacher'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const courseOptions = ref([])
const teacherOptions = ref([])
const assignVisible = ref(false)
const assignedStudents = ref([])
const allStudents = ref([])
const currentClassGroupId = ref(null)

const form = reactive({ id: null, name: '', courseId: null, teacherId: null, status: '在读' })

const rules = {
  name: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  courseId: [{ required: true, message: '请选择关联课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择授课教师', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getClassGroupList({ page: page.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, name: '', courseId: null, teacherId: null, status: '在读' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该班级？', '提示', { type: 'warning' })
  await deleteClassGroup(row.id)
  ElMessage.success('删除成功')
  fetchList()
}

function handleAssign(row) {
  currentClassGroupId.value = row.id
  assignedStudents.value = []
  allStudents.value = []
  assignVisible.value = true
}

async function handleAssignSubmit() {
  await assignStudents(currentClassGroupId.value, { studentIds: assignedStudents.value })
  ElMessage.success('分班成功')
  assignVisible.value = false
  fetchList()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateClassGroup(form.id, form)
  } else {
    await addClassGroup(form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchList()
}

onMounted(async () => {
  fetchList()
  const [courseRes, teacherRes] = await Promise.all([getCourseList({ pageSize: 999 }), getTeacherList({ pageSize: 999 })])
  courseOptions.value = courseRes.data.list || []
  teacherOptions.value = teacherRes.data.list || []
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
