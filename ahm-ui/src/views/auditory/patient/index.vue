<template>
  <div class="ahm-page">

    <!-- ===== 顶部统计看板 ===== -->
    <div class="stat-dashboard">
      <div class="stat-item total">
        <div class="stat-icon-wrap"><i class="el-icon-user"></i></div>
        <div class="stat-content">
          <div class="stat-num">{{ total }}</div>
          <div class="stat-label">患者总数</div>
        </div>
        <div class="stat-bg-icon"><i class="el-icon-user"></i></div>
      </div>
      <div class="stat-item male">
        <div class="stat-icon-wrap"><i class="el-icon-male"></i></div>
        <div class="stat-content">
          <div class="stat-num">{{ maleCount }}</div>
          <div class="stat-label">男性患者</div>
        </div>
        <div class="stat-bg-icon"><i class="el-icon-male"></i></div>
      </div>
      <div class="stat-item female">
        <div class="stat-icon-wrap"><i class="el-icon-female"></i></div>
        <div class="stat-content">
          <div class="stat-num">{{ femaleCount }}</div>
          <div class="stat-label">女性患者</div>
        </div>
        <div class="stat-bg-icon"><i class="el-icon-female"></i></div>
      </div>
      <div class="stat-item avg-age">
        <div class="stat-icon-wrap"><i class="el-icon-odometer"></i></div>
        <div class="stat-content">
          <div class="stat-num">{{ avgAge }}</div>
          <div class="stat-label">平均年龄</div>
        </div>
        <div class="stat-bg-icon"><i class="el-icon-odometer"></i></div>
      </div>
    </div>

    <!-- ===== 工具栏 ===== -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" icon="el-icon-plus" size="small" @click="handleAdd" v-hasPermi="['auditory:patient:add']">新增患者</el-button>
        <el-button type="danger" plain icon="el-icon-delete" size="small" :disabled="multiple" @click="handleDelete" v-hasPermi="['auditory:patient:remove']">删除</el-button>
        <el-button type="warning" plain icon="el-icon-download" size="small" @click="handleExport" v-hasPermi="['auditory:patient:export']">导出</el-button>
      </div>
      <div class="toolbar-center">
        <el-input v-model="queryParams.patientName" placeholder="搜索患者姓名" prefix-icon="el-icon-search" size="small" clearable style="width:150px;margin-right:8px" @keyup.enter.native="handleQuery" />
        <el-input v-model="queryParams.hospital" placeholder="就诊医院" prefix-icon="el-icon-office-building" size="small" clearable style="width:140px;margin-right:8px" @keyup.enter.native="handleQuery" />
        <el-select v-model="queryParams.gender" placeholder="性别" clearable size="small" style="width:80px;margin-right:8px">
          <el-option label="男" value="0" /><el-option label="女" value="1" />
        </el-select>
        <el-button type="primary" size="small" @click="handleQuery">搜索</el-button>
        <el-button size="small" @click="resetQuery">重置</el-button>
      </div>
      <div class="toolbar-right">
        <el-tooltip content="卡片视图" placement="top">
          <el-button :type="viewMode==='card'?'primary':''" icon="el-icon-menu" size="small" circle @click="viewMode='card'"></el-button>
        </el-tooltip>
        <el-tooltip content="列表视图" placement="top">
          <el-button :type="viewMode==='table'?'primary':''" icon="el-icon-s-grid" size="small" circle @click="viewMode='table'"></el-button>
        </el-tooltip>
      </div>
    </div>

    <!-- ===== 卡片视图 ===== -->
    <div v-if="viewMode==='card'" v-loading="loading" class="card-grid">
      <div v-for="row in patientList" :key="row.patientId" class="patient-card">
        <div class="card-main" @click="handleUpdate(row)">
          <div class="card-avatar" :class="row.gender==='0'?'male':'female'">
            <i :class="row.gender==='0'?'el-icon-male':'el-icon-female'"></i>
          </div>
          <div class="card-body">
            <div class="card-name">{{ row.patientName }}
              <span class="card-age">{{ row.age }}岁</span>
            </div>
            <div class="card-sub">
              <span class="card-no"><i class="el-icon-s-order"></i> {{ row.patientNo || '—' }}</span>
            </div>
            <div class="card-tags">
              <el-tag size="mini" :type="row.gender==='0'?'primary':'danger'" effect="plain">{{ row.gender==='0'?'男':'女' }}</el-tag>
              <el-tag v-if="row.occupation" size="mini" type="info" effect="plain">{{ row.occupation }}</el-tag>
              <el-tag v-if="row.militaryBranch" size="mini" type="warning" effect="plain">{{ row.militaryBranch }}</el-tag>
            </div>
            <div class="card-hospital"><i class="el-icon-office-building"></i> {{ row.hospital || '—' }}</div>
          </div>
        </div>
        <!-- 底部操作栏：hover时滑入 -->
        <div class="card-actions" @click.stop>
          <el-tooltip content="问卷调查" placement="top">
            <div class="card-action-btn" @click="handleQuestionnaire(row)">
              <i class="el-icon-tickets"></i><span>问卷</span>
            </div>
          </el-tooltip>
          <el-tooltip content="听力测试" placement="top">
            <div class="card-action-btn" @click="handleHearingTest(row)">
              <i class="el-icon-data-analysis"></i><span>听力</span>
            </div>
          </el-tooltip>
          <el-tooltip content="编辑" placement="top">
            <div class="card-action-btn" @click="handleUpdate(row)" v-hasPermi="['auditory:patient:edit']">
              <i class="el-icon-edit"></i><span>编辑</span>
            </div>
          </el-tooltip>
          <el-tooltip content="删除" placement="top">
            <div class="card-action-btn danger" @click="handleDelete(row)" v-hasPermi="['auditory:patient:remove']">
              <i class="el-icon-delete"></i><span>删除</span>
            </div>
          </el-tooltip>
        </div>
      </div>
      <div v-if="!loading && !patientList.length" class="card-empty">
        <i class="el-icon-user" style="font-size:48px;color:#d9e0eb;margin-bottom:10px"></i>
        <div style="color:#adb5c4">暂无患者数据</div>
      </div>
    </div>

    <!-- ===== 列表视图 ===== -->
    <div v-if="viewMode==='table'" class="table-wrap">
      <el-table v-loading="loading" :data="patientList" @selection-change="handleSelectionChange" class="ahm-table" stripe highlight-current-row>
        <el-table-column type="selection" width="42" align="center" />
        <el-table-column label="ID" prop="patientId" width="60" align="center">
          <template slot-scope="s"><span class="id-badge">#{{ s.row.patientId }}</span></template>
        </el-table-column>
        <el-table-column label="姓名" width="90">
          <template slot-scope="s">
            <div style="display:flex;align-items:center;gap:6px">
              <span class="avatar-mini" :class="s.row.gender==='0'?'male':'female'">
                <i :class="s.row.gender==='0'?'el-icon-male':'el-icon-female'"></i>
              </span>
              {{ s.row.patientName }}
            </div>
          </template>
        </el-table-column>
        <el-table-column label="年龄" prop="age" width="65" align="center">
          <template slot-scope="s"><span class="age-chip">{{ s.row.age }}岁</span></template>
        </el-table-column>
        <el-table-column label="就诊医院" prop="hospital" :show-overflow-tooltip="true" />
        <el-table-column label="就诊ID" prop="patientNo" width="120" />
        <el-table-column label="民族" prop="ethnicity" width="75" align="center" />
        <el-table-column label="职业" prop="occupation" :show-overflow-tooltip="true" width="100" />
        <el-table-column label="兵种" prop="militaryBranch" width="100" />
        <el-table-column label="教育程度" width="90" align="center">
          <template slot-scope="s"><dict-tag :options="educationOptions" :value="s.row.educationLevel" /></template>
        </el-table-column>
        <el-table-column label="联系电话" prop="phone" width="125" />
        <el-table-column label="操作" align="center" width="200" fixed="right">
          <template slot-scope="scope">
            <div style="white-space:nowrap">
              <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['auditory:patient:edit']">编辑</el-button>
              <el-button size="mini" type="text" icon="el-icon-tickets" @click="handleQuestionnaire(scope.row)">问卷</el-button>
              <el-button size="mini" type="text" icon="el-icon-data-analysis" @click="handleHearingTest(scope.row)">听力</el-button>
              <el-button size="mini" type="text" icon="el-icon-delete" style="color:#f56c6c" @click="handleDelete(scope.row)" v-hasPermi="['auditory:patient:remove']">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- ===== 新增/编辑对话框 ===== -->
    <el-dialog :title="title" :visible.sync="open" width="720px" append-to-body custom-class="ahm-dialog">
      <el-form ref="patientForm" :model="form" :rules="rules" label-width="110px">
        <el-divider content-position="left"><b>基本信息</b></el-divider>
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
              <el-select v-model="form.ethnicity" placeholder="请选择民族" filterable allow-create style="width:100%">
                <el-option v-for="n in ethnicityOptions" :key="n.dictValue" :label="n.dictLabel" :value="n.dictValue" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-divider content-position="left"><b>详细信息</b></el-divider>
        <el-row>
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
              <el-select v-model="form.occupation" placeholder="请选择职业" filterable allow-create style="width:100%">
                <el-option v-for="o in occupationOptions" :key="o.dictValue" :label="o.dictLabel" :value="o.dictValue" />
              </el-select>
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
      total: 0,
      patientList: [],
      open: false,
      title: '',
      multiple: true,
      ids: [],
      viewMode: 'card', // 'card' | 'table'
      militaryBranchOptions: [],
      educationOptions: [],
      ethnicityOptions: [],
      occupationOptions: [],
      queryParams: { pageNum: 1, pageSize: 12, patientName: '', hospital: '', gender: '' },
      form: {},
      rules: {
        patientName: [{ required: true, message: '姓名不能为空', trigger: 'blur' }],
        gender: [{ required: true, message: '性别不能为空', trigger: 'change' }]
      }
    }
  },
  computed: {
    maleCount() { return this.patientList.filter(p => p.gender === '0').length },
    femaleCount() { return this.patientList.filter(p => p.gender === '1').length },
    avgAge() {
      const ages = this.patientList.filter(p => p.age).map(p => p.age)
      if (!ages.length) return '—'
      return Math.round(ages.reduce((a, b) => a + b, 0) / ages.length) + '岁'
    }
  },
  created() {
    this.getList()
    getDicts('ahm_military_branch').then(r => { this.militaryBranchOptions = r.data })
    getDicts('ahm_education').then(r => { this.educationOptions = r.data })
    getDicts('ahm_ethnicity').then(r => { this.ethnicityOptions = r.data })
    getDicts('ahm_occupation').then(r => { this.occupationOptions = r.data })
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
    resetQuery() {
      this.queryParams.patientName = ''
      this.queryParams.hospital = ''
      this.queryParams.gender = ''
      this.queryParams.pageNum = 1
      this.getList()
    },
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
      this.download('auditory/patient/export', { ...this.queryParams }, `patient_${new Date().getTime()}.xlsx`)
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

<style scoped>
.ahm-page { padding: 16px; background: #f0f2f7; min-height: 100%; }

/* ===== 统计看板 ===== */
.stat-dashboard {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 16px;
}
.stat-item {
  position: relative; overflow: hidden; border-radius: 12px; padding: 18px 20px;
  display: flex; align-items: center; gap: 16px;
  box-shadow: 0 4px 14px rgba(0,0,0,0.1); color: #fff;
}
.stat-item.total { background: linear-gradient(135deg, #1890ff, #096dd9); }
.stat-item.male  { background: linear-gradient(135deg, #36cfc9, #08979c); }
.stat-item.female{ background: linear-gradient(135deg, #ff85c2, #c41d7f); }
.stat-item.avg-age{ background: linear-gradient(135deg, #ffa940, #d46b08); }
.stat-icon-wrap { font-size: 32px; opacity: 0.95; }
.stat-content .stat-num { font-size: 28px; font-weight: 800; line-height: 1; }
.stat-content .stat-label { font-size: 12px; opacity: 0.85; margin-top: 4px; }
.stat-bg-icon { position: absolute; right: -10px; bottom: -10px; font-size: 80px; opacity: 0.08; }

/* ===== 工具栏 ===== */
.toolbar {
  display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px;
  background: #fff; padding: 12px 16px; border-radius: 10px;
  margin-bottom: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}
.toolbar-left { display: flex; gap: 8px; }
.toolbar-center { display: flex; align-items: center; flex-wrap: wrap; gap: 4px; }
.toolbar-right { display: flex; gap: 6px; }

/* ===== 卡片网格 ===== */
.card-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px; min-height: 120px;
}
.patient-card {
  background: #fff; border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.07);
  transition: all 0.25s; display: flex; flex-direction: column;
  border: 1.5px solid transparent; overflow: hidden;
}
.patient-card:hover { transform: translateY(-3px); box-shadow: 0 8px 24px rgba(24,144,255,0.15); border-color: #91caff; }
.card-main { display: flex; align-items: flex-start; gap: 12px; padding: 16px; cursor: pointer; flex: 1; }
.card-avatar {
  width: 48px; height: 48px; border-radius: 50%; display: flex; align-items: center; justify-content: center;
  font-size: 22px; flex-shrink: 0;
}
.card-avatar.male   { background: linear-gradient(135deg,#e6f4ff,#bae0ff); color: #1890ff; }
.card-avatar.female { background: linear-gradient(135deg,#fff0f6,#ffadd2); color: #c41d7f; }
.card-body { flex: 1; min-width: 0; }
.card-name { font-size: 15px; font-weight: 700; color: #1a1a2e; display: flex; align-items: baseline; gap: 6px; }
.card-age  { font-size: 12px; color: #8c9ab0; font-weight: 400; }
.card-sub  { margin: 3px 0; }
.card-no   { font-size: 11px; color: #adb5c4; }
.card-no i { margin-right: 2px; }
.card-tags { display: flex; flex-wrap: wrap; gap: 4px; margin: 6px 0; }
.card-hospital { font-size: 11px; color: #8c9ab0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.card-hospital i { margin-right: 3px; color: #1890ff; }
.card-actions {
  display: flex; align-items: center; justify-content: space-around;
  border-top: 1px solid #f0f2f7;
  max-height: 0; overflow: hidden; opacity: 0;
  transition: max-height 0.25s ease, opacity 0.2s ease, padding 0.25s ease;
  padding: 0 8px;
}
.patient-card:hover .card-actions { max-height: 48px; opacity: 1; padding: 7px 8px; }
.card-action-btn {
  display: flex; align-items: center; gap: 4px;
  padding: 5px 10px; border-radius: 6px;
  font-size: 13px; color: #555; background: transparent;
  cursor: pointer; transition: all 0.18s;
}
.card-action-btn i { font-size: 14px; }
.card-action-btn span { font-size: 12px; }
.card-action-btn:hover { background: #e6f4ff; color: #1890ff; }
.card-action-btn.danger:hover { background: #fff1f0; color: #ff4d4f; }
.card-empty { grid-column: 1 / -1; text-align: center; padding: 60px 0; display: flex; flex-direction: column; align-items: center; }

/* ===== 列表表格 ===== */
.table-wrap { background: #fff; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); overflow: hidden; }
.id-badge { font-size: 11px; background: #f0f2ff; color: #597ef7; padding: 1px 6px; border-radius: 10px; font-weight: 600; }
.avatar-mini { width: 22px; height: 22px; border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; font-size: 13px; flex-shrink: 0; }
.avatar-mini.male   { background: #e6f4ff; color: #1890ff; }
.avatar-mini.female { background: #fff0f6; color: #c41d7f; }
.age-chip { font-size: 12px; background: #f5f5f5; color: #555; padding: 1px 6px; border-radius: 8px; }
</style>
