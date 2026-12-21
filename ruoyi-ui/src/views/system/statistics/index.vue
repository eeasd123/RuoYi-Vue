<template>
  <div class="app-container">
    <el-form :inline="true">
      <el-form-item label="选择测验"><el-select v-model="quizId" filterable placeholder="请选择测验" clearable style="width: 300px" @change="loadStats"><el-option v-for="item in quizList" :key="item.quizId" :label="item.quizTitle" :value="item.quizId" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="loadStats">查询统计</el-button></el-form-item>
    </el-form>

    <el-row :gutter="15" v-if="stats.quizTitle">
      <el-col :span="6"><el-card shadow="never"><div class="stat-label">参与人数</div><div class="stat-value">{{ stats.attendCount }}</div></el-card></el-col>
      <el-col :span="6"><el-card shadow="never"><div class="stat-label">平均分</div><div class="stat-value">{{ stats.avgScore }}</div></el-card></el-col>
      <el-col :span="6"><el-card shadow="never"><div class="stat-label">最高分 / 最低分</div><div class="stat-value">{{ stats.maxScore }} / {{ stats.minScore }}</div></el-card></el-col>
      <el-col :span="6"><el-card shadow="never"><div class="stat-label">及格率（60%满分）</div><div class="stat-value">{{ stats.passRate }}%</div></el-card></el-col>
    </el-row>

    <el-card shadow="never" style="margin-top: 15px"><template #header><span>我的历史成绩</span></template>
      <el-table v-loading="recordLoading" :data="myRecords">
        <el-table-column label="测验标题" prop="quizTitle" show-overflow-tooltip />
        <el-table-column label="课程" prop="courseName" width="150" />
        <el-table-column label="得分" prop="score" width="90" align="center" />
        <el-table-column label="提交时间" prop="submitTime" width="170" align="center" />
        <el-table-column label="状态" prop="status" width="110" align="center"><template #default="scope"><dict-tag :options="quiz_record_status" :value="scope.row.status" /></template></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup name="QuizStatistics">
import { listQuiz } from "@/api/system/quiz"
import { quizStatistics } from "@/api/system/statistics"
import { listMyRecord } from "@/api/system/record"
const { quiz_record_status } = useDict("quiz_record_status")
const quizList = ref([]), quizId = ref(null), stats = ref({}), myRecords = ref([]), recordLoading = ref(true)
function loadQuizzes() { listQuiz({ pageNum: 1, pageSize: 1000 }).then(res => { quizList.value = res.rows; if (res.rows.length) { quizId.value = res.rows[0].quizId; loadStats() } }) }
function loadStats() { if (!quizId.value) return; quizStatistics(quizId.value).then(res => { stats.value = res.data }) }
function loadMyRecords() { listMyRecord().then(res => { myRecords.value = res.data; recordLoading.value = false }) }
loadQuizzes()
loadMyRecords()
</script>

<style scoped>
.stat-label { color: #909399; font-size: 13px; }
.stat-value { margin-top: 8px; font-size: 24px; font-weight: 600; }
</style>
