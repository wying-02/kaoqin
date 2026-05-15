<template>
  <div class="report-manage">
    <el-card>
      <template #header>
        <span>考勤报表导出</span>
      </template>

      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="课程">
          <el-select v-model="queryForm.courseId" placeholder="请选择课程" clearable>
            <el-option v-for="course in courseList" :key="course.id" :label="course.courseName" :value="course.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="起始周">
          <el-input-number v-model="queryForm.startWeek" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="结束周">
          <el-input-number v-model="queryForm.endWeek" :min="1" :max="20" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleExport">导出Excel</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { exportAttendanceReport } from '@/api/report'
import { getCoursesByTeacher } from '@/api/course'

const userInfo = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : {}
})

const queryForm = reactive({
  courseId: null,
  startWeek: 1,
  endWeek: 16
})

const courseList = ref([])

const fetchCourses = async () => {
  try {
    let res
    if (userInfo.value.role === 'teacher') {
      res = await getCoursesByTeacher(userInfo.value.id)
    } else {
      res = await getCoursesByTeacher(0)
    }
    courseList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleExport = async () => {
  if (!queryForm.courseId) {
    ElMessage.warning('请选择课程')
    return
  }

  try {
    const res = await exportAttendanceReport(queryForm)
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `考勤报表_${queryForm.startWeek}_${queryForm.endWeek}周.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchCourses()
})
</script>

<style scoped>
.query-form {
  margin-bottom: 20px;
}
</style>
