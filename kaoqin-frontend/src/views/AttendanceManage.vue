<template>
  <div class="attendance-manage">
    <el-card>
      <template #header>
        <span>考勤管理</span>
      </template>

      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="课程">
          <el-select v-model="queryForm.courseId" placeholder="请选择课程" clearable>
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="queryForm.date" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button type="success" @click="handleRfidAttendance">RFID考勤</el-button>
          <el-button type="warning" @click="handleStudentNoAttendance">学号考勤</el-button>
          <el-button type="info" @click="handleManualAttendance">手动录入</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column prop="className" label="班级" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="attendanceDate" label="考勤日期" />
        <el-table-column prop="attendanceTime" label="考勤时间" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'normal'" type="success">正常</el-tag>
            <el-tag v-else-if="row.status === 'late'" type="warning">迟到</el-tag>
            <el-tag v-else-if="row.status === 'leave'" type="info">请假</el-tag>
            <el-tag v-else type="danger">缺勤</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleUpdateStatus(row)">修改状态</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="rfidDialogVisible" title="RFID考勤" width="400px">
      <el-form :model="rfidForm" label-width="100px">
        <el-form-item label="课程">
          <el-select v-model="rfidForm.courseId" placeholder="请选择课程">
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="RFID卡号">
          <el-input v-model="rfidForm.rfidCard" placeholder="请输入RFID卡号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rfidDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRfidAttendance">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="studentNoDialogVisible" title="学号考勤" width="400px">
      <el-form :model="studentNoForm" label-width="100px">
        <el-form-item label="课程">
          <el-select v-model="studentNoForm.courseId" placeholder="请选择课程">
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="studentNoForm.studentNo" placeholder="请输入学号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="studentNoDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStudentNoAttendance">提交</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="manualDialogVisible" title="手动录入" width="500px">
      <el-form :model="manualForm" label-width="100px">
        <el-form-item label="课程">
          <el-select v-model="manualForm.courseId" placeholder="请选择课程">
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生">
          <el-select v-model="manualForm.studentId" placeholder="请选择学生">
            <el-option v-for="student in studentList" :key="student.id" :label="student.realName + ' - ' + student.studentNo" :value="student.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期">
          <el-date-picker v-model="manualForm.date" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="考勤状态">
          <el-select v-model="manualForm.status" placeholder="请选择">
            <el-option label="正常" value="normal" />
            <el-option label="迟到" value="late" />
            <el-option label="请假" value="leave" />
            <el-option label="缺勤" value="absent" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="manualDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitManualAttendance">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getAttendancePage, recordAttendanceByRfid, recordAttendanceByStudentNo, manualAttendance, updateAttendanceStatus, getAttendancesByCourseAndDate } from '@/api/attendance'
import { getCoursesByTeacher } from '@/api/course'
import { getUsersByRole } from '@/api/user'

const userInfo = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : {}
})

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  courseId: null,
  date: ''
})

const tableData = ref([])
const total = ref(0)
const courseList = ref([])
const studentList = ref([])

const rfidDialogVisible = ref(false)
const studentNoDialogVisible = ref(false)
const manualDialogVisible = ref(false)

const rfidForm = reactive({ courseId: null, rfidCard: '' })
const studentNoForm = reactive({ courseId: null, studentNo: '' })
const manualForm = reactive({ courseId: null, studentId: null, date: '', status: 'normal' })

const fetchData = async () => {
  try {
    const params = { ...queryForm }
    if (queryForm.date) {
      params.startDate = queryForm.date
      params.endDate = queryForm.date
    }
    const res = await getAttendancePage(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const fetchCourses = async () => {
  try {
    if (userInfo.value.role === 'teacher') {
      const res = await getCoursesByTeacher(userInfo.value.id)
      courseList.value = res.data || []
    } else {
      const res = await getCoursesByTeacher(0)
      courseList.value = res.data || []
    }
  } catch (error) {
    console.error(error)
  }
}

const fetchStudents = async () => {
  try {
    const res = await getUsersByRole('student')
    studentList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  fetchData()
}

const handleRfidAttendance = () => {
  rfidForm.courseId = queryForm.courseId
  rfidDialogVisible.value = true
}

const handleStudentNoAttendance = () => {
  studentNoForm.courseId = queryForm.courseId
  studentNoDialogVisible.value = true
}

const handleManualAttendance = () => {
  manualForm.courseId = queryForm.courseId
  manualDialogVisible.value = true
}

const submitRfidAttendance = async () => {
  try {
    await recordAttendanceByRfid(rfidForm)
    ElMessage.success('考勤成功')
    rfidDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const submitStudentNoAttendance = async () => {
  try {
    await recordAttendanceByStudentNo(studentNoForm)
    ElMessage.success('考勤成功')
    studentNoDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const submitManualAttendance = async () => {
  try {
    await manualAttendance(manualForm)
    ElMessage.success('考勤录入成功')
    manualDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const handleUpdateStatus = async (row) => {
  try {
    await updateAttendanceStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchData()
  fetchCourses()
  fetchStudents()
})
</script>

<style scoped>
.query-form {
  margin-bottom: 20px;
}

.mt-20 {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
