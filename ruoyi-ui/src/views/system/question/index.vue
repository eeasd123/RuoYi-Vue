<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
      <el-form-item label="测验" prop="quizId"><el-select v-model="queryParams.quizId" placeholder="请选择测验" clearable filterable style="width: 220px"><el-option v-for="item in quizOptions" :key="item.quizId" :label="item.quizTitle" :value="item.quizId" /></el-select></el-form-item>
      <el-form-item label="题型" prop="questionType"><el-select v-model="queryParams.questionType" placeholder="题型" clearable style="width: 140px"><el-option v-for="dict in quiz_question_type" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item>
      <el-form-item label="题干" prop="questionContent"><el-input v-model="queryParams.questionContent" placeholder="请输入题干关键字" clearable style="width: 220px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button><el-button icon="Refresh" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:question:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['system:question:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['system:question:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:question:export']">导出</el-button></el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="questionList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="题目ID" align="center" prop="questionId" width="90" />
      <el-table-column label="测验" align="center" prop="quizTitle" width="190" show-overflow-tooltip />
      <el-table-column label="题型" align="center" prop="questionType" width="100"><template #default="scope"><dict-tag :options="quiz_question_type" :value="scope.row.questionType" /></template></el-table-column>
      <el-table-column label="题干" prop="questionContent" show-overflow-tooltip />
      <el-table-column label="正确答案" align="center" width="100"><template #default="scope">{{ correctLabels(scope.row) }}</template></el-table-column>
      <el-table-column label="分值" align="center" prop="score" width="70" />
      <el-table-column label="排序" align="center" prop="sort" width="70" />
      <el-table-column label="操作" align="center" width="150">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:question:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:question:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="820px" append-to-body>
      <el-form ref="questionRef" :model="form" :rules="rules" label-width="90px">
        <el-row>
          <el-col :span="14"><el-form-item label="所属测验" prop="quizId"><el-select v-model="form.quizId" filterable placeholder="请选择测验" style="width: 100%"><el-option v-for="item in quizOptions" :key="item.quizId" :label="item.quizTitle" :value="item.quizId" /></el-select></el-form-item></el-col>
          <el-col :span="10"><el-form-item label="题型" prop="questionType"><el-select v-model="form.questionType" style="width: 100%"><el-option v-for="dict in quiz_question_type" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="题干" prop="questionContent"><el-input v-model="form.questionContent" type="textarea" :rows="2" placeholder="请输入题干" /></el-form-item>
        <el-row>
          <el-col :span="8"><el-form-item label="分值" prop="score"><el-input-number v-model="form.score" :min="1" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" style="width: 100%" /></el-form-item></el-col>
          <el-col :span="8"><el-form-item label="状态"><el-select v-model="form.status" style="width: 100%"><el-option v-for="dict in sys_normal_disable" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item></el-col>
        </el-row>
        <el-form-item label="选项与答案">
          <div style="width: 100%">
            <div v-for="(opt, index) in form.options" :key="index" class="option-row">
              <el-input v-model="opt.optionLabel" placeholder="标识" style="width: 80px" />
              <el-input v-model="opt.optionContent" placeholder="选项内容" style="flex: 1; margin: 0 8px" />
              <el-checkbox v-model="opt.isAnswer" true-label="1" false-label="0">正确答案</el-checkbox>
              <el-button link type="danger" icon="Delete" @click="form.options.splice(index, 1)" />
            </div>
            <el-button type="primary" plain icon="Plus" @click="addOption">新增选项</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer><div class="dialog-footer"><el-button type="primary" @click="submitForm">确 定</el-button><el-button @click="cancel">取 消</el-button></div></template>
    </el-dialog>
  </div>
</template>

<script setup name="RyQuestion">
import { listQuestion, getQuestion, addQuestion, updateQuestion, delQuestion } from "@/api/system/question"
import { listQuiz } from "@/api/system/quiz"
const { proxy } = getCurrentInstance()
const { quiz_question_type, sys_normal_disable } = useDict("quiz_question_type", "sys_normal_disable")
const questionList = ref([]), quizOptions = ref([]), open = ref(false), loading = ref(true), showSearch = ref(true)
const ids = ref([]), single = ref(true), multiple = ref(true), total = ref(0), title = ref("")
const data = reactive({ form: { options: [] }, queryParams: { pageNum: 1, pageSize: 10, quizId: null, questionType: null, questionContent: null }, rules: { quizId: [{ required: true, message: "所属测验不能为空", trigger: "change" }], questionType: [{ required: true, message: "题型不能为空", trigger: "change" }], questionContent: [{ required: true, message: "题干不能为空", trigger: "blur" }] } })
const { queryParams, form, rules } = toRefs(data)
function loadQuizzes() { listQuiz({ pageNum: 1, pageSize: 1000 }).then(res => { quizOptions.value = res.rows }) }
function getList() { loading.value = true; listQuestion(queryParams.value).then(res => { questionList.value = res.rows; total.value = res.total; loading.value = false }) }
function correctLabels(row) { return (row.options || []).filter(o => o.isAnswer === '1').map(o => o.optionLabel).sort().join('') }
function addOption() { const used = (form.value.options || []).map(o => o.optionLabel); const label = ['A','B','C','D','E','F'].find(l => !used.includes(l)); if (!label) return; form.value.options.push({ optionLabel: label, optionContent: '', isAnswer: '0', sort: form.value.options.length + 1 }) }
function cancel() { open.value = false; reset() }
function reset() { form.value = { questionId: undefined, quizId: queryParams.value.quizId || (quizOptions.value[0] && quizOptions.value[0].quizId), questionContent: undefined, questionType: '1', score: 5, sort: 0, status: '0', options: [{ optionLabel: 'A', optionContent: '', isAnswer: '0', sort: 1 }, { optionLabel: 'B', optionContent: '', isAnswer: '0', sort: 2 }] }; proxy.resetForm("questionRef") }
function handleQuery() { queryParams.value.pageNum = 1; getList() }
function resetQuery() { proxy.resetForm("queryRef"); handleQuery() }
function handleSelectionChange(s) { ids.value = s.map(i => i.questionId); single.value = s.length != 1; multiple.value = !s.length }
function handleAdd() { reset(); open.value = true; title.value = "新增题目" }
function handleUpdate(row) { reset(); getQuestion(row.questionId || ids.value[0]).then(res => { form.value = res.data; if (!form.value.options) form.value.options = []; open.value = true; title.value = "修改题目" }) }
function submitForm() { proxy.$refs["questionRef"].validate(valid => { if (!valid) return; if (form.value.questionId) { updateQuestion(form.value).then(() => { proxy.$modal.msgSuccess("修改成功"); open.value = false; getList() }) } else { addQuestion(form.value).then(() => { proxy.$modal.msgSuccess("新增成功"); open.value = false; getList() }) } }) }
function handleDelete(row) { const questionIds = row.questionId || ids.value; proxy.$modal.confirm('是否确认删除题目ID为"' + questionIds + '"的数据项？').then(() => delQuestion(questionIds)).then(() => { getList(); proxy.$modal.msgSuccess("删除成功") }).catch(() => {}) }
function handleExport() { proxy.download("system/question/export", { ...queryParams.value }, `question_${new Date().getTime()}.xlsx`) }
loadQuizzes()
getList()
</script>

<style scoped>
.option-row { display: flex; align-items: center; margin-bottom: 8px; }
</style>
