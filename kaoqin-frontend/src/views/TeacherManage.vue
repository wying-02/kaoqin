<template>
  <div class="teacher-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>教师管理</span>
          <el-button type="primary" @click="handleAdd">添加教师信息</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item>
          <el-input v-model="queryForm.keyword" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="teacherCode" label="教师编号" />
        <el-table-column prop="realName" label="姓名" />
        <el-table-column prop="gender" label="性别">
          <template #default="{ row }">
            {{ row.gender === 'male' ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="birthDate" label="出生年份" />
        <el-table-column prop="education" label="学历" />
        <el-table-column prop="title" label="职称" />
        <el-table-column prop="hireDate" label="入职年份" />
        <el-table-column prop="departmentName" label="学院" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">修改</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="queryForm.pageNum"
        v-model:page-size="queryForm.pageSize"
        :total="total"
        layout="prev, pager, next"
        @current-change="fetchData"
        class="mt-20"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="教师编号" prop="teacherCode">
          <el-input v-model="form.teacherCode" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender">
            <el-option label="男" value="male" />
            <el-option label="女" value="female" />
          </el-select>
        </el-form-item>
        <el-form-item label="出生年份" prop="birthDate">
          <el-input v-model="form.birthDate" placeholder="如: 1990-3-8" />
        </el-form-item>
        <el-form-item label="学历" prop="education">
          <el-select v-model="form.education">
            <el-option label="本科" value="本科" />
            <el-option label="硕士" value="硕士" />
            <el-option label="博士" value="博士" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-select v-model="form.title">
            <el-option label="助教" value="助教" />
            <el-option label="讲师" value="讲师" />
            <el-option label="副教授" value="副教授" />
            <el-option label="教授" value="教授" />
            <el-option label="普通教师" value="普通教师" />
          </el-select>
        </el-form-item>
        <el-form-item label="入职年份" prop="hireDate">
          <el-input v-model="form.hireDate" placeholder="如: 2015-9-2" />
        </el-form-item>
        <el-form-item label="学院" prop="departmentId">
          <el-select v-model="form.departmentId">
            <el-option v-for="dept in departmentList" :key="dept.id" :label="dept.deptName" :value="dept.id" />
          </el-select>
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
import { getUsersByRole, saveUser, deleteUser } from '@/api/user'

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const departmentList = ref([])

const form = reactive({
  id: null,
  teacherCode: '',
  realName: '',
  gender: 'male',
  birthDate: '',
  education: '本科',
  title: '讲师',
  hireDate: '',
  departmentId: null
})

const rules = {
  teacherCode: [{ required: true, message: '请输入教师编号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }]
}

const fetchData = async () => {
  try {
    const res = await getUsersByRole('teacher')
    let data = res.data || []
    if (queryForm.keyword) {
      data = data.filter(item => item.realName && item.realName.includes(queryForm.keyword))
    }
    tableData.value = data.slice((queryForm.pageNum - 1) * queryForm.pageSize, queryForm.pageNum * queryForm.pageSize)
    total.value = data.length
  } catch (error) {
    console.error(error)
  }
}

const fetchDepartments = async () => {
  try {
    const res = await fetch('/api/departments/list').then(r => r.json())
    departmentList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  fetchData()
}

const handleAdd = () => {
  Object.keys(form).forEach(key => form[key] = '')
  form.gender = 'male'
  form.education = '本科'
  form.title = '讲师'
  form.id = null
  dialogTitle.value = '添加教师'
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  dialogTitle.value = '修改教师'
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        form.role = 'teacher'
        form.username = form.teacherCode
        await saveUser(form)
        ElMessage.success('保存成功')
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error(error)
      }
    }
  })
}

const handleDelete = (row) => {
  ElMessage.confirm('确定要删除该教师吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      fetchData()
    } catch (error) {
      console.error(error)
    }
  })
}

onMounted(() => {
  fetchData()
  fetchDepartments()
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
  justify-content: center;
}
</style>