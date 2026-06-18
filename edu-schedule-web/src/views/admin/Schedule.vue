<template>
  <div>
    <div class="page-header">
      <el-date-picker v-model="currentDate" type="date" placeholder="选择日期" @change="fetchCalendar" />
      <el-button type="primary" style="margin-left: 12px" @click="handleAdd">新增排课</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="teacherName" label="教师" />
      <el-table-column prop="classroomName" label="教室" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="startTime" label="开始时间" width="160" />
      <el-table-column prop="endTime" label="结束时间" width="160" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === '正常' ? 'success' : row.status === '已调课' ? 'warning' : 'danger'">{{ row.status }}</el-tag>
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
      @current-change="fetchCalendar"
    />

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑排课' : '新增排课'" width="550px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程">
            <el-option v-for="c in courseOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师">
            <el-option v-for="t in teacherOptions" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教室" prop="classroomId">
          <el-select v-model="form.classroomId" placeholder="请选择教室">
            <el-option v-for="r in classroomOptions" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" prop="classGroupId">
          <el-select v-model="form.classGroupId" placeholder="请选择班级">
            <el-option v-for="g in classGroupOptions" :key="g.id" :label="g.name" :value="g.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间" />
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
import { getScheduleCalendar, addSchedule, updateSchedule, deleteSchedule } from '../../api/schedule'
import { getCourseList } from '../../api/course'
import { getTeacherList } from '../../api/teacher'
import { getClassroomList } from '../../api/classroom'
import { getClassGroupList } from '../../api/classGroup'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDay } from '../../utils'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const currentDate = ref(new Date())
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const courseOptions = ref([])
const teacherOptions = ref([])
const classroomOptions = ref([])
const classGroupOptions = ref([])

const form = reactive({
  id: null, courseId: null, teacherId: null, classroomId: null,
  classGroupId: null, startTime: '', endTime: ''
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  classroomId: [{ required: true, message: '请选择教室', trigger: 'change' }],
  classGroupId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

async function fetchCalendar() {
  loading.value = true
  try {
    const res = await getScheduleCalendar({ page: page.value, pageSize: pageSize.value, date: formatDay(currentDate.value) })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, courseId: null, teacherId: null, classroomId: null, classGroupId: null, startTime: '', endTime: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleDelete(row) {
  await ElMessageBox.confirm('确定删除该排课？', '提示', { type: 'warning' })
  await deleteSchedule(row.id)
  ElMessage.success('删除成功')
  fetchCalendar()
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateSchedule(form.id, form)
  } else {
    await addSchedule(form)
  }
  ElMessage.success('操作成功')
  dialogVisible.value = false
  fetchCalendar()
}

onMounted(async () => {
  fetchCalendar()
  const [courseRes, teacherRes, classroomRes, classGroupRes] = await Promise.all([
    getCourseList({ pageSize: 999 }), getTeacherList({ pageSize: 999 }),
    getClassroomList({ pageSize: 999 }), getClassGroupList({ pageSize: 999 })
  ])
  courseOptions.value = courseRes.data.list || []
  teacherOptions.value = teacherRes.data.list || []
  classroomOptions.value = classroomRes.data.list || []
  classGroupOptions.value = classGroupRes.data.list || []
})
</script>

<style scoped>
.page-header { margin-bottom: 16px; display: flex; align-items: center; }
.pagination { margin-top: 16px; justify-content: flex-end; }
</style>
