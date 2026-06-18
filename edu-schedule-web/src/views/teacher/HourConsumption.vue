<template>
  <div>
    <div class="page-header">
      <el-button type="primary" @click="handleAdd">录入课时消耗</el-button>
    </div>
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="studentName" label="学员" width="120" />
      <el-table-column prop="consumedHours" label="消耗课时" width="100" />
      <el-table-column prop="date" label="消耗日期" width="120" />
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课时消耗' : '录入课时消耗'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程排课" prop="scheduleId">
          <el-select v-model="form.scheduleId" placeholder="请选择排课">
            <el-option v-for="s in scheduleOptions" :key="s.id" :label="`${s.courseName} - ${s.className}`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学员" prop="studentId">
          <el-select v-model="form.studentId" placeholder="请选择学员">
            <el-option v-for="st in studentOptions" :key="st.id" :label="st.name" :value="st.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="消耗课时" prop="consumedHours">
          <el-input-number v-model="form.consumedHours" :min="0.5" :step="0.5" :precision="1" />
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getHourConsumptionList, addHourConsumption, updateHourConsumption } from '../../api/hourConsumption'
import { getMySchedule } from '../../api/schedule'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const scheduleOptions = ref([])
const studentOptions = ref([])

const form = reactive({ id: null, scheduleId: null, studentId: null, consumedHours: 1, date: '', remark: '' })

const rules = {
  scheduleId: [{ required: true, message: '请选择课程排课', trigger: 'change' }],
  studentId: [{ required: true, message: '请选择学员', trigger: 'change' }],
  consumedHours: [{ required: true, message: '请输入消耗课时', trigger: 'blur' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }]
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getHourConsumptionList({ page: page.value, pageSize: pageSize.value })
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, { id: null, scheduleId: null, studentId: null, consumedHours: 1, date: '', remark: '' })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (isEdit.value) {
    await updateHourConsumption(form.id, form)
  } else {
    await addHourConsumption(form)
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
