<template>
  <div class="app-container">
    <!-- 搜索区域 -->
    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="患者姓名" prop="patientName">
        <el-input v-model="queryParams.patientName" placeholder="请输入患者姓名" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="就诊医院" prop="hospital">
        <el-input v-model="queryParams.hospital" placeholder="请输入就诊医院" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="性别" prop="gender">
        <el-select v-model="queryParams.gender" placeholder="请选择性别" clearable>
          <el-option label="男" value="0" />
          <el-option label="女" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 操作按钮 -->
    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['auditory:patient:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['auditory:patient:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['auditory:patient:export']">导出</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <!-- 数据表格 -->
    <el-table v-loading="loading" :data="patientList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="患者ID" prop="patientId" width="80" align="center" />
      <el-table-column label="就诊医院" prop="hospital" :show-overflow-tooltip="true" />
      <el-table-column label="就诊ID" prop="patientNo" width="120" />
      <el-table-column label="姓名" prop="patientName" width="100" />
      <el-table-column label="性别" prop="gender" width="70" align="center">
        <template slot-scope="scope">
          <span>{{ scope.row.gender === '0' ? '男' : '女' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="年龄" prop="age" width="70" align="center">
        <template slot-scope="scope"><span>{{ scope.row.age }}岁</span></template>
      </el-table-column>
      <el-table-column label="民族" prop="ethnicity" width="80" />
      <el-table-column label="职业" prop="occupation" :show-overflow-tooltip="true" />
      <el-table-column label="兵种" prop="militaryBranch" width="100" />
      <el-table-column label="教育程度" prop="educationLevel" width="100">
        <template slot-scope="scope">
          <dict-tag :options="educationOptions" :value="scope.row.educationLevel" />
        </template>
      </el-table-column>
      <el-table-column label="联系电话" prop="phone" width="130" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width" width="220">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['auditory:patient:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-tickets" @click="handleQuestionnaire(scope.row)">问卷</el-button>
          <el-button size="mini" type="text" icon="el-icon-data-analysis" @click="handleHearingTest(scope.row)">听力</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:red" @click="handleDelete(scope.row)" v-hasPermi="['auditory:patient:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="700px" append-to-body>
      <el-form ref="patientForm" :model="form" :rules="rules" label-width="110px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="就诊医院" prop="hospital">
              <el-input v-model="form.hospital" placeholder="请输入就诊医院" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="就诊ID" prop="patientNo">
              <el-input v-model="form.patientNo" placeholder="请输入就诊ID" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="patientName">
              <el-input v-model="form.patientName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio label="0">男</el-radio>
                <el-radio label="1">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出生年月" prop="birthDate">
              <el-date-picker v-model="form.birthDate" type="date" value-format="yyyy-MM-dd" placeholder="选择出生年月" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="民族" prop="ethnicity">
              <el-input v-model="form.ethnicity" placeholder="请输入民族" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身高(cm)" prop="height">
              <el-input-number v-model="form.height" :precision="1" :min="50" :max="250" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="体重(kg)" prop="weight">
              <el-input-number v-model="form.weight" :precision="1" :min="10" :max="300" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="职业" prop="occupation">
              <el-input v-model="form.occupation" placeholder="请输入职业" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="兵种" prop="militaryBranch">
              <el-select v-model="form.militaryBranch" placeholder="请选择兵种" clearable style="width:100%">
                <el-option v-for="item in militaryBranchOptions" :key="item.dictValue" :label="item.dictLabel" :value="item.dictValue" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工作年限" prop="workYears">
              <el-input-number v-model="form.workYears" :min="0" :max="60" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教育程度" prop="educationLevel">
              <el-select v-model="form.educationLevel" placeholder="请选择" style="width:100%">
                <el-option v-for="item in educationOptions" :key="item.dictValue" :label="item.dictLabel" :value="item.dictValue" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="备注" prop="remark">
              <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="cancel">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listPatient, getPatient, addPatient, updatePatient, delPatient } from '@/api/auditory/patient'
import { getDicts } from '@/api/system/dict/data'

export default {
  name: 'AuditoryPatient',
  data() {
    return {
      loading: false,
      showSearch: true,
      total: 0,
      patientList: [],
      open: false,
      title: '',
      multiple: true,
      ids: [],
      militaryBranchOptions: [],
      educationOptions: [],
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        patientName: '',
        hospital: '',
        gender: ''
      },
      form: {},
      rules: {
        patientName: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
        gender: [{ required: true, message: '性别不能为空', trigger: 'change' }]
      }
    }
  },
  created() {
    this.getList()
    getDicts('ahm_military_branch').then(r => { this.militaryBranchOptions = r.data })
    getDicts('ahm_education').then(r => { this.educationOptions = r.data })
  },
  methods: {
    getList() {
      this.loading = true
      listPatient(this.queryParams).then(r => {
        this.patientList = r.rows
        this.total = r.total
        this.loading = false
      })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.$refs.queryForm.resetFields(); this.handleQuery() },
    handleSelectionChange(selection) {
      this.ids = selection.map(s => s.patientId)
      this.multiple = !selection.length
    },
    reset() {
      this.form = { gender: '0' }
      this.$nextTick(() => { if (this.$refs.patientForm) this.$refs.patientForm.clearValidate() })
    },
    cancel() { this.open = false; this.reset() },
    handleAdd() { this.reset(); this.title = '新增患者'; this.open = true },
    handleUpdate(row) {
      getPatient(row.patientId).then(r => { this.form = r.data; this.title = '修改患者信息'; this.open = true })
    },
    handleDelete(row) {
      const patientIds = row.patientId || this.ids
      this.$confirm('确认删除患者ID为"' + patientIds + '"的数据项？', '警告', { type: 'warning' }).then(() => {
        delPatient(patientIds).then(() => { this.getList(); this.$message.success('删除成功') })
      })
    },
    handleExport() {
      this.$download.excel('/auditory/patient/export', this.queryParams)
    },
    handleQuestionnaire(row) {
      this.$router.push({ path: '/auditory/questionnaire', query: { patientId: row.patientId, patientName: row.patientName } })
    },
    handleHearingTest(row) {
      this.$router.push({ path: '/auditory/hearingtest', query: { patientId: row.patientId, patientName: row.patientName } })
    },
    submitForm() {
      this.$refs.patientForm.validate(valid => {
        if (!valid) return
        if (this.form.patientId) {
          updatePatient(this.form).then(() => { this.$message.success('修改成功'); this.open = false; this.getList() })
        } else {
          addPatient(this.form).then(() => { this.$message.success('新增成功'); this.open = false; this.getList() })
        }
      })
    }
  }
}
</script>

