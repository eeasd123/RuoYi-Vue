<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
      <el-form-item label="测验标题" prop="quizTitle"><el-input v-model="queryParams.quizTitle" placeholder="请输入测验标题" clearable style="width: 220px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item label="课程" prop="courseId"><el-select v-model="queryParams.courseId" placeholder="请选择课程" clearable filterable style="width: 200px"><el-option v-for="item in courseOptions" :key="item.courseId" :label="item.courseName" :value="item.courseId" /></el-select></el-form-item>
      <el-form-item label="状态" prop="status"><el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 140px"><el-option v-for="dict in quiz_status" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button><el-button icon="Refresh" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:quiz:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['system:quiz:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['system:quiz:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="MagicStick" @click="handleGenerate" v-hasPermi="['system:quiz:generate']">随机抽题组卷</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:quiz:export']">导出</el-button></el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="quizList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="测验ID" align="center" prop="quizId" width="90" />
      <el-table-column label="测验标题" prop="quizTitle" show-overflow-tooltip />
      <el-table-column label="课程" align="center" prop="courseName" width="150" />
      <el-table-column label="限时(分钟)" align="center" prop="quizTime" width="110" />
      <el-table-column label="题数" align="center" prop="questionCount" width="80" />
      <el-table-column label="总分" align="center" prop="totalScore" width="80" />
      <el-table-column label="开放时间" align="center" prop="startTime" width="160" />
      <el-table-column label="截止时间" align="center" prop="endTime" width="160" />
      <el-table-column label="状态" align="center" prop="status" width="100"><template #default="scope"><dict-tag :options="quiz_status" :value="scope.row.status" /></template></el-table-column>
      <el-table-column label="操作" align="center" width="180">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:quiz:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:quiz:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="650px" append-to-body>
      <el-form ref="quizRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="测验标题" prop="quizTitle"><el-input v-model="form.quizTitle" placeholder="请输入测验标题" /></el-form-item>
        <el-form-item label="课程" prop="courseId"><el-select v-model="form.courseId" filterable placeholder="请选择课程" style="width: 100%"><el-option v-for="item in courseOptions" :key="item.courseId" :label="item.courseName" :value="item.courseId" /></el-select></el-form-item>
        <el-form-item label="限时(分钟)" prop="quizTime"><el-input-number v-model="form.quizTime" :min="1" style="width: 100%" /></el-form-item>
        <el-row>
          <el-col :span="12"><el-form-item label="开放时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="截止时间"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="状态"><el-select v-model="form.status" style="width: 100%"><el-option v-for="dict in quiz_status" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><div class="dialog-footer"><el-button type="primary" @click="submitForm">确 定</el-button><el-button @click="cancel">取 消</el-button></div></template>
    </el-dialog>

    <el-dialog title="随机抽题组卷" v-model="generateOpen" width="720px" append-to-body>
      <el-form ref="generateRef" :model="generateForm" :rules="generateRules" label-width="110px">
        <el-form-item label="来源测验" prop="sourceQuizId"><el-select v-model="generateForm.sourceQuizId" filterable placeholder="从哪个测验抽题" style="width: 100%"><el-option v-for="item in quizOptions" :key="item.quizId" :label="item.quizTitle" :value="item.quizId" /></el-select></el-form-item>
        <el-form-item label="新测验课程" prop="courseId"><el-select v-model="generateForm.courseId" filterable placeholder="请选择课程" style="width: 100%"><el-option v-for="item in courseOptions" :key="item.courseId" :label="item.courseName" :value="item.courseId" /></el-select></el-form-item>
        <el-form-item label="新测验标题" prop="quizTitle"><el-input v-model="generateForm.quizTitle" placeholder="请输入测验标题" /></el-form-item>
        <el-divider content-position="left">抽题数量（按题型）</el-divider>
        <el-row>
          <el-col :span="8"><el-form-item label="单选题"><el-input-number v-model="generateForm.singleCount" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="多选题"><el-input-number v-model="generateForm.multipleCount" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="判断题"><el-input-number v-model="generateForm.judgeCount" :min="0" style="width: 100%" /></el-form-item></el-col>
        </el-row>
        <el-form-item label="限时(分钟)"><el-input-number v-model="generateForm.quizTime" :min="1" /></el-form-item>
        <el-row>
          <el-col :span="12"><el-form-item label="开放时间"><el-date-picker v-model="generateForm.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="截止时间"><el-date-picker v-model="generateForm.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><div class="dialog-footer"><el-button type="primary" @click="submitGenerate">生成测验</el-button><el-button @click="generateOpen = false">取 消</el-button></div></template>
    </el-dialog>
  </div>
</template>

<script setup name="RyQuiz">
import { listQuiz, getQuiz, addQuiz, updateQuiz, delQuiz, generateQuiz } from "@/api/system/quiz"
import { listCourse } from "@/api/system/course"
const { proxy } = getCurrentInstance()
const { quiz_status } = useDict("quiz_status")
const quizList = ref([]), quizOptions = ref([]), courseOptions = ref([])
const open = ref(false), generateOpen = ref(false), loading = ref(true), showSearch = ref(true)
const ids = ref([]), single = ref(true), multiple = ref(true), total = ref(0), title = ref("")
const data = reactive({ form: {}, generateForm: {}, queryParams: { pageNum: 1, pageSize: 10, quizTitle: null, courseId: null, status: null }, rules: { quizTitle: [{ required: true, message: "测验标题不能为空", trigger: "blur" }], courseId: [{ required: true, message: "课程不能为空", trigger: "change" }] }, generateRules: { sourceQuizId: [{ required: true, message: "来源测验不能为空", trigger: "change" }], courseId: [{ required: true, message: "课程不能为空", trigger: "change" }], quizTitle: [{ required: true, message: "测验标题不能为空", trigger: "blur" }] } })
const { queryParams, form, generateForm, rules, generateRules } = toRefs(data)
function loadCourses() { listCourse({ pageNum: 1, pageSize: 1000 }).then(res => { courseOptions.value = res.rows }) }
function loadQuizOptions() { listQuiz({ pageNum: 1, pageSize: 1000 }).then(res => { quizOptions.value = res.rows }) }
function getList() { loading.value = true; listQuiz(queryParams.value).then(res => { quizList.value = res.rows; total.value = res.total; loading.value = false }) }
function cancel() { open.value = false; reset() }
function reset() { form.value = { quizId: undefined, courseId: undefined, quizTitle: undefined, quizTime: 10, startTime: null, endTime: null, status: "0", remark: undefined }; proxy.resetForm("quizRef") }
function handleQuery() { queryParams.value.pageNum = 1; getList() }
function resetQuery() { proxy.resetForm("queryRef"); handleQuery() }
function handleSelectionChange(s) { ids.value = s.map(i => i.quizId); single.value = s.length != 1; multiple.value = !s.length }
function handleAdd() { reset(); open.value = true; title.value = "新增测验" }
function handleUpdate(row) { reset(); getQuiz(row.quizId || ids.value[0]).then(res => { form.value = res.data; open.value = true; title.value = "修改测验" }) }
function submitForm() { proxy.$refs["quizRef"].validate(valid => { if (!valid) return; if (form.value.quizId) { updateQuiz(form.value).then(() => { proxy.$modal.msgSuccess("修改成功"); open.value = false; getList() }) } else { addQuiz(form.value).then(() => { proxy.$modal.msgSuccess("新增成功"); open.value = false; getList() }) } }) }
function handleDelete(row) { const quizIds = row.quizId || ids.value; proxy.$modal.confirm('是否确认删除测验ID为"' + quizIds + '"的数据项？').then(() => delQuiz(quizIds)).then(() => { getList(); proxy.$modal.msgSuccess("删除成功") }).catch(() => {}) }
function handleExport() { proxy.download("system/quiz/export", { ...queryParams.value }, `quiz_${new Date().getTime()}.xlsx`) }
function handleGenerate() { generateForm.value = { sourceQuizId: quizOptions.value[0] && quizOptions.value[0].quizId, courseId: undefined, quizTitle: undefined, quizTime: 10, singleCount: 2, multipleCount: 1, judgeCount: 1, startTime: null, endTime: null }; generateOpen.value = true }
function submitGenerate() { proxy.$refs["generateRef"].validate(valid => { if (!valid) return; generateQuiz(generateForm.value).then(res => { proxy.$modal.msgSuccess("组卷成功，测验ID：" + res.data); generateOpen.value = false; getList(); loadQuizOptions() }) }) }
loadCourses()
loadQuizOptions()
getList()
</script>
