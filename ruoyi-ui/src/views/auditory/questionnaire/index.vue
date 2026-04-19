<template>
  <div class="app-container">
    <el-alert v-if="filterPatientName" :title="'当前显示：' + filterPatientName + ' 的调查问卷'" type="info" show-icon :closable="false" class="mb8" />

    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="患者姓名" prop="patientName">
        <el-input v-model="queryParams.patientName" placeholder="请输入患者姓名" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['auditory:questionnaire:add']">新增问卷</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['auditory:questionnaire:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5" v-if="filterPatientId">
        <el-button size="mini" icon="el-icon-back" @click="$router.push('/auditory/patient')">返回患者列表</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="questionnaireList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="问卷ID" prop="qId" width="80" align="center" />
      <el-table-column label="患者姓名" prop="patientName" width="100" />
      <el-table-column label="调查日期" prop="surveyDate" width="120" align="center" />
      <el-table-column label="家族听力史" prop="familyHearingLoss" width="100" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.familyHearingLoss==='1'?'danger':'success'">{{ scope.row.familyHearingLoss==='1'?'有':'无' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="慢性病" prop="chronicDiseases" :show-overflow-tooltip="true" />
      <el-table-column label="耳部疾病史" prop="earHistory" width="100" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.earHistory==='1'?'warning':'success'">{{ scope.row.earHistory==='1'?'有':'无' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="吸烟" prop="smoking" width="80" align="center">
        <template slot-scope="scope"><span>{{ {0:'不吸',1:'每天',2:'偶尔',3:'曾经'}[scope.row.smoking] }}</span></template>
      </el-table-column>
      <el-table-column label="饮酒" prop="alcohol" width="70" align="center">
        <template slot-scope="scope">
          <el-tag :type="scope.row.alcohol==='1'?'warning':'success'">{{ scope.row.alcohol==='1'?'是':'否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createTime" width="160" align="center" />
      <el-table-column label="操作" align="center" width="180">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)">查看</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['auditory:questionnaire:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:red" @click="handleDelete(scope.row)" v-hasPermi="['auditory:questionnaire:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 问卷表单对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="900px" append-to-body :close-on-click-modal="false">
      <el-form ref="questionForm" :model="form" label-width="160px" :disabled="viewMode">

        <el-divider content-position="left"><b>基础信息</b></el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="患者" prop="patientId">
              <el-select v-model="form.patientId" placeholder="请选择患者" style="width:100%" filterable :disabled="!!filterPatientId">
                <el-option v-for="p in patientOptions" :key="p.patientId" :label="p.patientName" :value="p.patientId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="调查日期" prop="surveyDate">
              <el-date-picker v-model="form.surveyDate" type="date" value-format="yyyy-MM-dd" style="width:100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left"><b>（一）既往调研</b></el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="1. 家族噪声听力下降史">
              <el-radio-group v-model="form.familyHearingLoss">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="2. 慢性病（多选）">
              <el-checkbox-group v-model="chronicDiseasesArr">
                <el-checkbox v-for="d in chronicDiseaseList" :key="d" :label="d">{{ d }}</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="3. 头/耳外伤或振动史">
              <el-radio-group v-model="form.traumaHistory">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="4. 耳部症状或疾病史">
              <el-radio-group v-model="form.earHistory">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24" v-if="form.earHistory==='1'">
            <el-form-item label="   耳部疾病详情">
              <el-input v-model="form.earHistoryDetail" placeholder="请描述耳部疾病详情" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="5. 耳毒性药物史（多选）">
              <el-checkbox-group v-model="ototoxicDrugsArr">
                <el-checkbox v-for="d in ototoxicDrugList" :key="d" :label="d">{{ d }}</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="6. 化学物质接触史（多选）">
              <el-checkbox-group v-model="chemicalExposureArr">
                <el-checkbox v-for="d in chemicalList" :key="d" :label="d">{{ d }}</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="7. 长期用药史">
              <el-radio-group v-model="form.longTermMedication">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="24" v-if="form.longTermMedication==='1'">
            <el-form-item label="   用药详情（药名+疾病）">
              <el-input v-model="form.medicationDetail" type="textarea" :rows="2" placeholder="请填写药物名称和治疗疾病" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="8. 吸烟情况">
              <el-select v-model="form.smoking" placeholder="请选择" style="width:100%">
                <el-option label="不吸烟" value="0" />
                <el-option label="每天吸烟" value="1" />
                <el-option label="偶尔吸烟" value="2" />
                <el-option label="曾经吸烟（已戒烟2年以上）" value="3" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="form.smoking==='1'">
            <el-form-item label="   每天吸烟量（支）">
              <el-input-number v-model="form.smokingAmount" :min="1" :max="100" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="9. 是否每天饮酒">
              <el-radio-group v-model="form.alcohol">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left"><b>（二）噪声接触调研</b></el-divider>
        <el-row>
          <el-col :span="24" v-for="(q, idx) in noiseQuestionsSimple" :key="idx">
            <el-form-item :label="q.label">
              <el-radio-group v-model="form[q.field]">
                <el-radio v-for="opt in noiseFreqOptions" :key="opt.value" :label="opt.value">{{ opt.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left"><b>（三）详细噪声接触情况（近一年）</b></el-divider>
        <div v-for="block in noiseBlocks" :key="block.freqField">
          <el-row>
            <el-col :span="24">
              <el-form-item :label="block.label">
                <el-radio-group v-model="form[block.freqField]">
                  <el-radio v-for="opt in noiseFreqOptions" :key="opt.value" :label="opt.value">{{ opt.label }}</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
            <template v-if="form[block.freqField] && form[block.freqField] !== '0'">
              <el-col :span="12" v-if="block.durationField">
                <el-form-item label="  每次时长">
                  <el-select v-model="form[block.durationField]" placeholder="请选择时长" style="width:100%">
                    <el-option v-for="opt in noiseDurationOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12" v-if="block.protectionField">
                <el-form-item label="  防护频率">
                  <el-radio-group v-model="form[block.protectionField]">
                    <el-radio label="0">从不</el-radio><el-radio label="1">有时</el-radio><el-radio label="2">总是</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
              <template v-if="block.extraFields">
                <el-col :span="12" v-for="ef in block.extraFields" :key="ef.field">
                  <el-form-item :label="'  '+ef.label">
                    <el-input-number v-if="ef.type==='number'" v-model="form[ef.field]" :min="0" style="width:100%" />
                    <el-input v-else v-model="form[ef.field]" :placeholder="ef.placeholder" />
                  </el-form-item>
                </el-col>
              </template>
            </template>
          </el-row>
        </div>

        <el-divider content-position="left"><b>（四）高噪声工作史</b></el-divider>
        <el-row>
          <el-col :span="12">
            <el-form-item label="16. 夏天高噪声工作">
              <el-radio-group v-model="form.noiseQ16SummerNoise">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <template v-if="form.noiseQ16SummerNoise==='1'">
            <el-col :span="24">
              <el-form-item label="  工作描述">
                <el-input v-model="form.noiseQ16SummerDesc" placeholder="请描述工作内容" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="  每周工时（小时）">
                <el-input-number v-model="form.noiseQ16SummerHours" :min="0" :max="168" :precision="1" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="  防护频率">
                <el-radio-group v-model="form.noiseQ16SummerProtection">
                  <el-radio label="0">从不</el-radio><el-radio label="1">有时</el-radio><el-radio label="2">总是</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </template>
          <el-col :span="12">
            <el-form-item label="17. 近3年高噪声工作">
              <el-radio-group v-model="form.noiseQ17_3yrNoise">
                <el-radio label="1">是</el-radio><el-radio label="0">否</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <template v-if="form.noiseQ17_3yrNoise==='1'">
            <el-col :span="24">
              <el-form-item label="  工作描述">
                <el-input v-model="form.noiseQ17_3yrDesc" placeholder="请描述工作内容" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="  每周工时（小时）">
                <el-input-number v-model="form.noiseQ17_3yrHours" :min="0" :max="168" :precision="1" style="width:100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="  防护频率">
                <el-radio-group v-model="form.noiseQ17_3yrProtection">
                  <el-radio label="0">从不</el-radio><el-radio label="1">有时</el-radio><el-radio label="2">总是</el-radio>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </template>
        </el-row>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="open = false">{{ viewMode ? '关 闭' : '取 消' }}</el-button>
        <el-button v-if="!viewMode" type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listQuestionnaire, getQuestionnaire, addQuestionnaire, updateQuestionnaire, delQuestionnaire } from '@/api/auditory/questionnaire'
import { listPatient } from '@/api/auditory/patient'

export default {
  name: 'AuditoryQuestionnaire',
  data() {
    return {
      loading: false,
      showSearch: true,
      total: 0,
      questionnaireList: [],
      open: false,
      title: '',
      multiple: true,
      ids: [],
      viewMode: false,
      patientOptions: [],
      filterPatientId: null,
      filterPatientName: '',
      chronicDiseasesArr: [],
      ototoxicDrugsArr: [],
      chemicalExposureArr: [],
      chronicDiseaseList: ['高血压', '糖尿病', '高血脂', '心脏病'],
      ototoxicDrugList: ['链霉素', '卡那霉素', '庆大霉素', '妥布霉素', '阿米卡星', '依替米星', '核糖霉素', '奈替米星', '小诺米星', '顺铂'],
      chemicalList: ['铅', '砷', '汞', '石油', '苯乙烯', '甲苯', '二甲苯', '乙苯', '三氯乙烯', '正己烷', '喷气燃料'],
      noiseFreqOptions: [
        { label: '从不', value: '0' }, { label: '每隔2-3个月', value: '1' },
        { label: '每个月', value: '2' }, { label: '每周', value: '3' }, { label: '每天', value: '4' }
      ],
      noiseDurationOptions: [
        { label: '1小时以内', value: '1' }, { label: '1到4小时', value: '2' },
        { label: '4到8小时', value: '3' }, { label: '大于等于8小时', value: '4' }
      ],
      noiseQuestionsSimple: [
        { label: '1. 轻武器射击频率', field: 'noiseQ1Firearm' },
        { label: '2. 职业噪声频率', field: 'noiseQ2Occupational' },
        { label: '3. 日常生活噪声频率', field: 'noiseQ3Daily' },
        { label: '4. 引起耳鸣噪声频率', field: 'noiseQ4Tinnitus' },
        { label: '5. 引起听力下降噪声频率', field: 'noiseQ5HearingLoss' },
        { label: '6. 引起耳痛/耳闷噪声频率', field: 'noiseQ6EarPain' }
      ],
      noiseBlocks: [
        { label: '7. 强噪音机器（发动机、电锯等）', freqField: 'noiseQ7MachineFreq', durationField: 'noiseQ7MachineDuration', protectionField: 'noiseQ7MachineProtection' },
        { label: '8. 重型机械车辆（拖拉机、卡车等）', freqField: 'noiseQ8VehicleFreq', durationField: 'noiseQ8VehicleDuration', protectionField: 'noiseQ8VehicleProtection' },
        { label: '9. 音乐会/赛车/大功率音响活动', freqField: 'noiseQ9EventFreq', durationField: 'noiseQ9EventDuration', protectionField: 'noiseQ9EventProtection' },
        { label: '10. 摩托车/赛艇/雪上摩托等', freqField: 'noiseQ10MotoFreq', durationField: 'noiseQ10MotoDuration', protectionField: 'noiseQ10MotoProtection' },
        { label: '11. 小型私人飞机', freqField: 'noiseQ11PlaneFreq', durationField: 'noiseQ11PlaneDuration', protectionField: 'noiseQ11PlaneProtection' },
        { label: '12. 轻武器射击（近一年）', freqField: 'noiseQ12ShootFreq', durationField: null, protectionField: 'noiseQ12ShootProtection', extraFields: [{ field: 'noiseQ12RifleRounds', label: '步枪发数/次', type: 'number' }, { field: 'noiseQ12PistolRounds', label: '手枪发数/次', type: 'number' }] },
        { label: '13. 演奏乐器', freqField: 'noiseQ13InstrumentFreq', durationField: 'noiseQ13InstrumentDuration', protectionField: 'noiseQ13InstrumentProtection', extraFields: [{ field: 'noiseQ13InstrumentType', label: '乐器种类', placeholder: '请输入乐器种类' }] },
        { label: '14. 使用耳机听音乐/广播', freqField: 'noiseQ14MusicFreq', durationField: 'noiseQ14MusicDuration', protectionField: null },
        { label: '15. 在家/开车用公放扬声器', freqField: 'noiseQ15SpeakerFreq', durationField: 'noiseQ15SpeakerDuration', protectionField: null }
      ],
      queryParams: { pageNum: 1, pageSize: 10, patientName: '', patientId: null },
      form: {}
    }
  },
  watch: {
    chronicDiseasesArr(val) { this.$set(this.form, 'chronicDiseases', val.join(',')) },
    ototoxicDrugsArr(val) { this.$set(this.form, 'ototoxicDrugs', val.join(',')) },
    chemicalExposureArr(val) { this.$set(this.form, 'chemicalExposure', val.join(',')) }
  },
  created() {
    if (this.$route.query.patientId) {
      this.filterPatientId = Number(this.$route.query.patientId)
      this.filterPatientName = this.$route.query.patientName || ''
      this.queryParams.patientId = this.filterPatientId
    }
    this.getList()
    listPatient({ pageNum: 1, pageSize: 999 }).then(r => { this.patientOptions = r.rows })
  },
  methods: {
    getList() {
      this.loading = true
      listQuestionnaire(this.queryParams).then(r => { this.questionnaireList = r.rows; this.total = r.total; this.loading = false })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.$refs.queryForm.resetFields(); this.handleQuery() },
    handleSelectionChange(s) { this.ids = s.map(i => i.qId); this.multiple = !s.length },
    reset() {
      this.form = {}
      this.chronicDiseasesArr = []
      this.ototoxicDrugsArr = []
      this.chemicalExposureArr = []
      if (this.filterPatientId) this.$set(this.form, 'patientId', this.filterPatientId)
    },
    loadForm(data) {
      this.form = { ...data }
      this.chronicDiseasesArr = data.chronicDiseases ? data.chronicDiseases.split(',').filter(Boolean) : []
      this.ototoxicDrugsArr = data.ototoxicDrugs ? data.ototoxicDrugs.split(',').filter(Boolean) : []
      this.chemicalExposureArr = data.chemicalExposure ? data.chemicalExposure.split(',').filter(Boolean) : []
    },
    handleAdd() { this.reset(); this.title = '新增调查问卷'; this.viewMode = false; this.open = true },
    handleView(row) { getQuestionnaire(row.qId).then(r => { this.loadForm(r.data); this.title = '查看调查问卷'; this.viewMode = true; this.open = true }) },
    handleUpdate(row) { getQuestionnaire(row.qId).then(r => { this.loadForm(r.data); this.title = '修改调查问卷'; this.viewMode = false; this.open = true }) },
    handleDelete(row) {
      const qIds = row.qId || this.ids
      this.$confirm('确认删除该问卷？', '警告', { type: 'warning' }).then(() => {
        delQuestionnaire(qIds).then(() => { this.getList(); this.$message.success('删除成功') })
      })
    },
    submitForm() {
      this.form.chronicDiseases = this.chronicDiseasesArr.join(',')
      this.form.ototoxicDrugs = this.ototoxicDrugsArr.join(',')
      this.form.chemicalExposure = this.chemicalExposureArr.join(',')
      const fn = this.form.qId ? updateQuestionnaire : addQuestionnaire
      fn(this.form).then(() => { this.$message.success(this.form.qId ? '修改成功' : '新增成功'); this.open = false; this.getList() })
    }
  }
}
</script>

