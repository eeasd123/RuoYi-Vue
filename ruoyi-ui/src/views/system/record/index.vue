<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
      <el-form-item label="测验标题" prop="quizTitle"><el-input v-model="queryParams.quizTitle" placeholder="请输入测验标题" clearable style="width: 200px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item label="学生姓名" prop="userName"><el-input v-model="queryParams.userName" placeholder="请输入学生姓名" clearable style="width: 170px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item label="状态" prop="status"><el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px"><el-option v-for="dict in quiz_record_status" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button><el-button icon="Refresh" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['system:record:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:record:export']">导出</el-button></el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="recordList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="记录ID" align="center" prop="recordId" width="90" />
      <el-table-column label="测验标题" prop="quizTitle" show-overflow-tooltip />
      <el-table-column label="课程" align="center" prop="courseName" width="150" />
      <el-table-column label="学生" align="center" prop="userName" width="120" />
      <el-table-column label="得分" align="center" prop="score" width="90" />
      <el-table-column label="提交时间" align="center" prop="submitTime" width="170" />
      <el-table-column label="状态" align="center" prop="status" width="100"><template #default="scope"><dict-tag :options="quiz_record_status" :value="scope.row.status" /></template></el-table-column>
      <el-table-column label="操作" align="center" width="120"><template #default="scope"><el-button link type="primary" icon="View" @click="handleDetail(scope.row)">答卷详情</el-button></template></el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog title="答卷详情" v-model="detailOpen" width="900px" append-to-body>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="测验">{{ detail.record && detail.record.quizTitle }}</el-descriptions-item>
        <el-descriptions-item label="学生">{{ detail.record && detail.record.userName }}</el-descriptions-item>
        <el-descriptions-item label="得分">{{ detail.record && detail.record.score }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.questions || []" border style="margin-top: 15px">
        <el-table-column label="题目" prop="questionContent" show-overflow-tooltip />
        <el-table-column label="题型" prop="questionType" width="100"><template #default="scope"><dict-tag :options="quiz_question_type" :value="scope.row.questionType" /></template></el-table-column>
        <el-table-column label="正确答案" width="110" align="center"><template #default="scope">{{ correctLabels(scope.row) }}</template></el-table-column>
        <el-table-column label="分值" prop="score" width="80" align="center" />
        <el-table-column label="选项" show-overflow-tooltip><template #default="scope">{{ optionText(scope.row) }}</template></el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup name="RyQuizRecord">
import { listRecord, getRecordDetail, delRecord } from "@/api/system/record"
const { proxy } = getCurrentInstance()
const { quiz_record_status, quiz_question_type } = useDict("quiz_record_status", "quiz_question_type")
const recordList = ref([]), detail = ref({}), detailOpen = ref(false), loading = ref(true), showSearch = ref(true)
const ids = ref([]), multiple = ref(true), total = ref(0)
const data = reactive({ queryParams: { pageNum: 1, pageSize: 10, quizTitle: null, userName: null, status: null } })
const { queryParams } = toRefs(data)
function getList() { loading.value = true; listRecord(queryParams.value).then(res => { recordList.value = res.rows; total.value = res.total; loading.value = false }) }
function handleQuery() { queryParams.value.pageNum = 1; getList() }
function resetQuery() { proxy.resetForm("queryRef"); handleQuery() }
function handleSelectionChange(s) { ids.value = s.map(i => i.recordId); multiple.value = !s.length }
function handleDetail(row) { getRecordDetail(row.recordId).then(res => { detail.value = res.data; detailOpen.value = true }) }
function correctLabels(row) { return (row.options || []).filter(o => o.isAnswer === '1').map(o => o.optionLabel).sort().join('') }
function optionText(row) { return (row.options || []).map(o => o.optionLabel + '.' + o.optionContent + (o.isAnswer === '1' ? '(答案)' : '')).join('  ') }
function handleDelete(row) { const recordIds = row.recordId || ids.value; proxy.$modal.confirm('是否确认删除记录ID为"' + recordIds + '"的数据项？').then(() => delRecord(recordIds)).then(() => { getList(); proxy.$modal.msgSuccess("删除成功") }).catch(() => {}) }
function handleExport() { proxy.download("system/record/export", { ...queryParams.value }, `record_${new Date().getTime()}.xlsx`) }
getList()
</script>
