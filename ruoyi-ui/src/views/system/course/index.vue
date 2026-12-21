<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryRef" :inline="true" v-show="showSearch">
      <el-form-item label="课程名称" prop="courseName"><el-input v-model="queryParams.courseName" placeholder="请输入课程名称" clearable style="width: 200px" @keyup.enter="handleQuery" /></el-form-item>
      <el-form-item label="授课老师ID" prop="teacherId"><el-input-number v-model="queryParams.teacherId" :min="1" placeholder="用户ID" style="width: 160px" /></el-form-item>
      <el-form-item label="状态" prop="status"><el-select v-model="queryParams.status" placeholder="课程状态" clearable style="width: 150px"><el-option v-for="dict in sys_normal_disable" :key="dict.value" :label="dict.label" :value="dict.value" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button><el-button icon="Refresh" @click="resetQuery">重置</el-button></el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5"><el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['system:course:add']">新增</el-button></el-col>
      <el-col :span="1.5"><el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['system:course:edit']">修改</el-button></el-col>
      <el-col :span="1.5"><el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['system:course:remove']">删除</el-button></el-col>
      <el-col :span="1.5"><el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['system:course:export']">导出</el-button></el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="courseList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="课程ID" align="center" prop="courseId" width="90" />
      <el-table-column label="课程名称" align="center" prop="courseName" />
      <el-table-column label="授课老师" align="center" prop="teacherName" width="140" />
      <el-table-column label="课程简介" prop="courseDesc" show-overflow-tooltip />
      <el-table-column label="状态" align="center" prop="status" width="90"><template #default="scope"><dict-tag :options="sys_normal_disable" :value="scope.row.status" /></template></el-table-column>
      <el-table-column label="操作" align="center" width="180">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)" v-hasPermi="['system:course:edit']">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['system:course:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" v-model:page="queryParams.pageNum" v-model:limit="queryParams.pageSize" @pagination="getList" />

    <el-dialog :title="title" v-model="open" width="620px" append-to-body>
      <el-form ref="courseRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程名称" prop="courseName"><el-input v-model="form.courseName" placeholder="请输入课程名称" /></el-form-item>
        <el-form-item label="授课老师ID" prop="teacherId"><el-input-number v-model="form.teacherId" :min="1" placeholder="对应 sys_user.user_id" style="width: 100%" /></el-form-item>
        <el-form-item label="课程简介"><el-input v-model="form.courseDesc" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="状态"><el-radio-group v-model="form.status"><el-radio v-for="dict in sys_normal_disable" :key="dict.value" :label="dict.value">{{ dict.label }}</el-radio></el-radio-group></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer><div class="dialog-footer"><el-button type="primary" @click="submitForm">确 定</el-button><el-button @click="cancel">取 消</el-button></div></template>
    </el-dialog>
  </div>
</template>

<script setup name="RyCourse">
import { listCourse, getCourse, addCourse, updateCourse, delCourse } from "@/api/system/course"
const { proxy } = getCurrentInstance()
const { sys_normal_disable } = useDict("sys_normal_disable")
const courseList = ref([]), open = ref(false), loading = ref(true), showSearch = ref(true)
const ids = ref([]), single = ref(true), multiple = ref(true), total = ref(0), title = ref("")
const data = reactive({ form: {}, queryParams: { pageNum: 1, pageSize: 10, courseName: null, teacherId: null, status: null }, rules: { courseName: [{ required: true, message: "课程名称不能为空", trigger: "blur" }] } })
const { queryParams, form, rules } = toRefs(data)
function getList() { loading.value = true; listCourse(queryParams.value).then(res => { courseList.value = res.rows; total.value = res.total; loading.value = false }) }
function cancel() { open.value = false; reset() }
function reset() { form.value = { courseId: undefined, courseName: undefined, teacherId: null, courseDesc: undefined, status: "0", remark: undefined }; proxy.resetForm("courseRef") }
function handleQuery() { queryParams.value.pageNum = 1; getList() }
function resetQuery() { proxy.resetForm("queryRef"); handleQuery() }
function handleSelectionChange(s) { ids.value = s.map(i => i.courseId); single.value = s.length != 1; multiple.value = !s.length }
function handleAdd() { reset(); open.value = true; title.value = "新增课程" }
function handleUpdate(row) { reset(); getCourse(row.courseId || ids.value[0]).then(res => { form.value = res.data; open.value = true; title.value = "修改课程" }) }
function submitForm() { proxy.$refs["courseRef"].validate(valid => { if (!valid) return; if (form.value.courseId) { updateCourse(form.value).then(() => { proxy.$modal.msgSuccess("修改成功"); open.value = false; getList() }) } else { addCourse(form.value).then(() => { proxy.$modal.msgSuccess("新增成功"); open.value = false; getList() }) } }) }
function handleDelete(row) { const courseIds = row.courseId || ids.value; proxy.$modal.confirm('是否确认删除课程ID为"' + courseIds + '"的数据项？').then(() => delCourse(courseIds)).then(() => { getList(); proxy.$modal.msgSuccess("删除成功") }).catch(() => {}) }
function handleExport() { proxy.download("system/course/export", { ...queryParams.value }, `course_${new Date().getTime()}.xlsx`) }
getList()
</script>
