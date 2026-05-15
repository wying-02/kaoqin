<template>
  <div class="course-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课程管理</span>
          <el-button type="primary" @click="handleAdd">新增课程</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="学期">
          <el-input v-model="queryForm.semester" placeholder="如: 2024-1" clearable />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="课程代码/名称" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
          <el-button @click="handleClear">清空</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="courseCode" label="课程代码" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="teacherName" label="授课教师" />
        <el-table-column prop="classroom" label="教室" />
        <el-table-column prop="weekDay" label="星期">
          <template #default="{ row }">
            {{ ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][row.weekDay] }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="时间">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="semester" label="学期" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="课程代码" prop="courseCode">
          <el-input v-model="form.courseCode" />
        </el-form-item>
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" />
        </el-form-item>
        <el-form-item label="授课教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="请选择教师">
            <el-option v-for="teacher in teacherList" :key="teacher.id" :label="teacher.realName" :value="teacher.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="教室" prop="classroom">
          <el-input v-model="form.classroom" />
        </el-form-item>
        <el-form-item label="星期" prop="weekDay">
          <el-select v-model="form.weekDay" placeholder="请选择">
            <el-option v-for="(day, index) in ['周日', '周一', '周二', '周三', '周四', '周五', '周六']" :key="index" :label="day" :value="index" />
          </el-select>
        </el-form-item>
        <el-form-item label="上课时间" prop="startTime">
          <el-time-picker v-model="form.startTime" format="HH:mm" value-format="HH:mm" placeholder="开始时间" style="margin-right: 10px" />
          <el-time-picker v-model="form.endTime" format="HH:mm" value-format="HH:mm" placeholder="结束时间" />
        </el-form-item>
        <el-form-item label="学期" prop="semester">
          <el-input v-model="form.semester" placeholder="如: 2024-1" />
        </el-form-item>
        <el-form-item label="上课周次" prop="weeks">
          <el-input v-model="form.weeks" placeholder="如: 1-16" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCoursePage, saveCourse, deleteCourse } from '@/api/course'
import { getUsersByRole } from '@/api/user'

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  semester: '',
  keyword: ''
})

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const teacherList = ref([])

const form = reactive({
  id: null,
  courseCode: '',
  courseName: '',
  teacherId: null,
  classroom: '',
  weekDay: null,
  startTime: '',
  endTime: '',
  semester: '',
  weeks: '1-16'
})

const rules = {
  courseCode: [{ required: true, message: '请输入课程代码', trigger: 'blur' }],
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  teacherId: [{ required: true, message: '请选择授课教师', trigger: 'change' }],
  semester: [{ required: true, message: '请输入学期', trigger: 'blur' }]
}

const fetchData = async () => {
  try {
    const res = await getCoursePage(queryForm)
    console.log('Course API response:', res)
    if (res && res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('Course fetch error:', error)
    tableData.value = []
    total.value = 0
  }
}

const fetchTeachers = async () => {
  try {
    const res = await getUsersByRole('teacher')
    teacherList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  fetchData()
}

const handleClear = () => {
  queryForm.semester = ''
  queryForm.keyword = ''
  queryForm.pageNum = 1
  fetchData()
}

const handleAdd = () => {
  Object.keys(form).forEach(key => {
    if (key === 'weeks') form[key] = '1-16'
    else if (key !== 'teacherId') form[key] = ''
  })
  form.id = null
  form.weekDay = null
  dialogTitle.value = '新增课程'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogTitle.value = '编辑课程'
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        console.log('Saving course:', form)
        const res = await saveCourse(form)
        console.log('Save response:', res)
        if (res && res.code === 200) {
          ElMessage.success('保存成功')
          dialogVisible.value = false
          fetchData()
        } else {
          ElMessage.error(res?.message || '保存失败')
        }
      } catch (error) {
        console.error('Save error:', error)
        ElMessage.error('保存失败: ' + (error.message || '网络错误'))
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessage.confirm('确定要删除该课程吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteCourse(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  })
}

onMounted(() => {
  fetchData()
  fetchTeachers()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.query-form {
  margin-bottom: 20px;
}

.mt-20 {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
