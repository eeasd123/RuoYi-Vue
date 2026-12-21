<template>
  <div class="app-container">
    <el-card shadow="never"><template #header><span>可参加的随堂测验</span></template>
      <el-table v-loading="paperLoading" :data="quizList">
        <el-table-column label="测验标题" prop="quizTitle" show-overflow-tooltip />
        <el-table-column label="课程" prop="courseName" width="150" />
        <el-table-column label="限时(分钟)" prop="quizTime" width="110" align="center" />
        <el-table-column label="题数" prop="questionCount" width="80" align="center" />
        <el-table-column label="总分" prop="totalScore" width="80" align="center" />
        <el-table-column label="截止时间" prop="endTime" width="170" align="center" />
        <el-table-column label="操作" width="140" align="center"><template #default="scope"><el-button link type="primary" @click="handleStart(scope.row)" v-hasPermi="['system:record:answer']">开始答题</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <el-card shadow="never" style="margin-top: 15px"><template #header><span>我的答题记录</span></template>
      <el-table v-loading="recordLoading" :data="myRecords">
        <el-table-column label="测验标题" prop="quizTitle" show-overflow-tooltip />
        <el-table-column label="提交时间" prop="submitTime" width="170" align="center" />
        <el-table-column label="得分" prop="score" width="90" align="center" />
        <el-table-column label="状态" prop="status" width="110" align="center"><template #default="scope"><dict-tag :options="quiz_record_status" :value="scope.row.status" /></template></el-table-column>
        <el-table-column label="操作" width="140" align="center"><template #default="scope"><el-button v-if="scope.row.status === '0'" link type="primary" @click="resumeExam(scope.row)">继续答题</el-button><el-button v-else link type="primary" @click="handleDetail(scope.row)">查看答案</el-button></template></el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="在线答题" v-model="examOpen" width="900px" append-to-body :close-on-click-modal="false">
      <div v-if="questions.length" style="max-height: 60vh; overflow-y: auto; padding-right: 8px">
        <div v-for="(q, index) in questions" :key="q.questionId" class="question-item">
          <div class="question-title"><span>{{ index + 1 }}. [{{ typeLabel(q.questionType) }}] {{ q.questionContent }}</span><span class="question-score">（{{ q.score }}分）</span></div>
          <el-radio-group v-if="q.questionType !== '2'" v-model="answerMap[q.questionId]">
            <el-radio v-for="opt in q.options" :key="opt.optionLabel" :label="opt.optionLabel">{{ opt.optionLabel }}. {{ opt.optionContent }}</el-radio>
          </el-radio-group>
          <el-checkbox-group v-else v-model="answerMap[q.questionId]">
            <el-checkbox v-for="opt in q.options" :key="opt.optionLabel" :label="opt.optionLabel">{{ opt.optionLabel }}. {{ opt.optionContent }}</el-checkbox>
          </el-checkbox-group>
        </div>
      </div>
      <div v-else class="el-empty__description">暂无题目</div>
      <template #footer><div class="dialog-footer"><el-button @click="examOpen = false">暂不提交</el-button><el-button type="primary" :loading="submitting" @click="submitExam">交卷并查看成绩</el-button></div></template>
    </el-dialog>

    <el-dialog title="答卷详情" v-model="detailOpen" width="900px" append-to-body>
      <el-alert v-if="result" :title="'本次得分：' + result.score + ' / ' + result.fullScore" type="success" :closable="false" show-icon />
      <el-descriptions :column="3" border style="margin-top: 10px">
        <el-descriptions-item label="测验">{{ detail.record && detail.record.quizTitle }}</el-descriptions-item>
        <el-descriptions-item label="学生">{{ detail.record && detail.record.userName }}</el-descriptions-item>
        <el-descriptions-item label="得分">{{ detail.record && detail.record.score }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="detail.questions || []" border style="margin-top: 15px">
        <el-table-column label="题目" prop="questionContent" show-overflow-tooltip />
        <el-table-column label="正确答案" width="110" align="center"><template #default="scope">{{ correctLabels(scope.row) }}</template></el-table-column>
        <el-table-column label="分值" prop="score" width="80" align="center" />
        <el-table-column label="选项" show-overflow-tooltip><template #default="scope">{{ optionText(scope.row) }}</template></el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup name="QuizExam">
import { listQuiz } from "@/api/system/quiz"
import { listMyRecord, startAnswer, getQuizQuestions, submitAnswer, getRecordDetail } from "@/api/system/record"
const { proxy } = getCurrentInstance()
const { quiz_question_type, quiz_record_status } = useDict("quiz_question_type", "quiz_record_status")
const quizList = ref([]), myRecords = ref([]), questions = ref([])
const answerMap = reactive({}), currentRecord = ref(null), detail = ref({}), result = ref(null)
const paperLoading = ref(true), recordLoading = ref(true), submitting = ref(false)
const examOpen = ref(false), detailOpen = ref(false)
function typeLabel(v) { const d = quiz_question_type.value.find(i => i.value === v); return d ? d.label : v }
function correctLabels(row) { return (row.options || []).filter(o => o.isAnswer === '1').map(o => o.optionLabel).sort().join('') }
function optionText(row) { return (row.options || []).map(o => o.optionLabel + '.' + o.optionContent + (o.isAnswer === '1' ? '(答案)' : '')).join('  ') }
function loadQuizzes() { paperLoading.value = true; listQuiz({ pageNum: 1, pageSize: 1000, status: '1' }).then(res => { quizList.value = res.rows; paperLoading.value = false }) }
function loadMyRecords() { recordLoading.value = true; listMyRecord().then(res => { myRecords.value = res.data; recordLoading.value = false }) }
function openExam(record) { currentRecord.value = record; Object.keys(answerMap).forEach(k => delete answerMap[k]); getQuizQuestions(record.quizId).then(res => { questions.value = res.data; examOpen.value = true }) }
function handleStart(row) { startAnswer(row.quizId).then(res => { openExam(res.data); loadMyRecords() }) }
function resumeExam(row) { openExam(row) }
function submitExam() { if (!currentRecord.value) return; const answers = questions.value.map(q => { const v = answerMap[q.questionId]; return { questionId: q.questionId, optionLabels: Array.isArray(v) ? v : (v ? [v] : []) } }); submitting.value = true; submitAnswer({ recordId: currentRecord.value.recordId, answers }).then(res => { result.value = res.data; submitting.value = false; examOpen.value = false; getRecordDetail(currentRecord.value.recordId).then(d => { detail.value = d.data; detailOpen.value = true }); loadMyRecords() }).catch(() => { submitting.value = false }) }
function handleDetail(row) { result.value = null; getRecordDetail(row.recordId).then(res => { detail.value = res.data; detailOpen.value = true }) }
loadQuizzes()
loadMyRecords()
</script>

<style scoped>
.question-item { margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px dashed #e4e7ed; }
.question-title { margin-bottom: 8px; font-weight: 500; }
.question-score { color: #909399; font-weight: normal; }
</style>
