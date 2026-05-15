<template>
  <div class="leave-manage">
    <el-card>
      <template #header>
        <span>请假审批</span>
      </template>

      <el-form :inline="true" :model="queryForm" class="query-form">
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="请选择" clearable>
            <el-option label="待审批" value="pending" />
            <el-option label="已批准" value="approved" />
            <el-option label="已拒绝" value="rejected" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="tableData" border stripe>
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column prop="studentNo" label="学号" />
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
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button type="success" size="small" @click="handleApprove(row)">批准</el-button>
              <el-button type="danger" size="small" @click="handleReject(row)">拒绝</el-button>
            </template>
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

    <el-dialog v-model="dialogVisible" title="审批意见" width="400px">
      <el-form :model="approveForm" label-width="100px">
        <el-form-item label="审批意见">
          <el-input v-model="approveForm.comment" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApproval">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getLeavePage, approveLeave, rejectLeave } from '@/api/leave'

const userInfo = computed(() => {
  const user = localStorage.getItem('user')
  return user ? JSON.parse(user) : {}
})

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  status: '',
  teacherId: null
})

const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const approveForm = reactive({ id: null, comment: '', action: '' })

const fetchData = async () => {
  try {
    const params = { ...queryForm }
    if (userInfo.value.role === 'teacher') {
      params.teacherId = userInfo.value.id
    }
    const res = await getLeavePage(params)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error(error)
  }
}

const handleQuery = () => {
  queryForm.pageNum = 1
  fetchData()
}

const handleApprove = (row) => {
  approveForm.id = row.id
  approveForm.action = 'approve'
  approveForm.comment = ''
  dialogVisible.value = true
}

const handleReject = (row) => {
  approveForm.id = row.id
  approveForm.action = 'reject'
  approveForm.comment = ''
  dialogVisible.value = true
}

const submitApproval = async () => {
  try {
    if (approveForm.action === 'approve') {
      await approveLeave(approveForm.id, userInfo.value.id, approveForm.comment)
      ElMessage.success('已批准')
    } else {
      await rejectLeave(approveForm.id, userInfo.value.id, approveForm.comment)
      ElMessage.success('已拒绝')
    }
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  fetchData()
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
