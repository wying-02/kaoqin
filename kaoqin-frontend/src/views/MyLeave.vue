<template>
  <div class="my-leave">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>我的请假</span>
          <el-button type="primary" @click="handleAdd">申请请假</el-button>
        </div>
      </template>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="leaveType" label="请假类型">
          <template #default="{ row }">
            {{ row.leaveType === 'sick' ? '病假' : '事假' }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" />
        <el-table-column prop="endDate" label="结束日期" />
        <el-table-column prop="reason" label="请假原因" show-overflow-tooltip />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'pending'" type="warning">待审批</el-tag>
            <el-tag v-else-if="row.status === 'approved'" type="success">已批准</el-tag>
            <el-tag v-else type="danger">已拒绝</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approveComment" label="审批意见" show-overflow-tooltip />
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchData"
        class="mt-20"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" title="申请请假" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="请选择课程">
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="form.leaveType" placeholder="请选择">
            <el-option label="病假" value="sick" />
            <el-option label="事假" value="personal" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请输入请假原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getLeavesByStudent, saveLeave } from '@/api/leave'
import { getCoursesByTeacher } from '@/api/course'

const userInfo = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : {}
})

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  studentId: null
})

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref(null)
const courseList = ref([])

const form = reactive({
  courseId: null,
  leaveType: 'sick',
  startDate: '',
  endDate: '',
  reason: ''
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const fetchData = async () => {
  try {
    const res = await getLeavesByStudent(userInfo.value.id)
    tableData.value = res.data || []
    total.value = res.data?.total || 0
  } catch (error) {
    console.error(error)
  }
}

const fetchCourses = async () => {
  try {
    const res = await getCoursesByTeacher(0)
    courseList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleAdd = () => {
  Object.keys(form).forEach(key => {
    if (key === 'leaveType') form[key] = 'sick'
    else form[key] = ''
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        form.studentId = userInfo.value.id
        await saveLeave(form)
        ElMessage.success('请假申请提交成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

onMounted(() => {
  queryForm.studentId = userInfo.value.id
  fetchData()
  fetchCourses()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mt-20 {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
