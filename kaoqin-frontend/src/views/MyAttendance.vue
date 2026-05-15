<template>
  <div class="my-attendance">
    <el-card>
      <template #header>
        <span>我的考勤</span>
      </template>

      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="课程">
          <el-select v-model="queryForm.courseId" placeholder="请选择课程" clearable>
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getAttendancePage } from '@/api/attendance'
import { getCoursesByTeacher } from '@/api/course'

const userInfo = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : {}
})

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  courseId: null,
  studentId: null
})

const tableData = ref([])
const total = ref(0)
const courseList = ref([])

const fetchData = async () => {
  try {
    const params = { ...queryForm }
    params.studentId = userInfo.value.id
    const res = await getAttendancePage(params)
    tableData.value = res.data.records
    total.value = res.data.total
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

const handleQuery = () => {
  queryForm.pageNum = 1
  fetchData()
}

onMounted(() => {
  queryForm.studentId = userInfo.value.id
  fetchData()
  fetchCourses()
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
