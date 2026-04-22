<template>
  <div class="ahm-page">
    <!-- 顶部患者标题栏 -->
    <div v-if="filterPatientName" class="patient-banner">
      <i class="el-icon-user-solid"></i>
      <span>{{ filterPatientName }}</span>
      <span class="sub">的调查问卷档案</span>
      <el-button size="mini" icon="el-icon-s-unfold" class="back-btn" style="margin-left:auto" @click="clearPatientFilter">查看全部</el-button>
      <el-button size="mini" icon="el-icon-back" class="back-btn" @click="$router.push('/auditory/patient')">返回患者列表</el-button>
    </div>

    <el-row :gutter="16" class="main-layout">
      <!-- ===== 左侧面板 ===== -->
      <el-col :span="6" class="left-panel">
        <!-- 统计卡片 -->
        <div class="stat-cards">
          <div class="stat-card total">
            <div class="stat-icon"><i class="el-icon-document"></i></div>
            <div class="stat-info">
              <div class="stat-num">{{ total }}</div>
              <div class="stat-label">问卷总数</div>
            </div>
          </div>
          <div class="stat-card risk" v-if="filterPatientId">
            <div class="stat-icon"><i class="el-icon-warning"></i></div>
            <div class="stat-info">
              <div class="stat-num">{{ riskCount }}</div>
              <div class="stat-label">风险项数</div>
            </div>
          </div>
          <div class="stat-card latest" v-if="filterPatientId">
            <div class="stat-icon"><i class="el-icon-time"></i></div>
            <div class="stat-info">
              <div class="stat-num">{{ latestDate || '—' }}</div>
              <div class="stat-label">最近调查</div>
            </div>
          </div>
        </div>

        <!-- 日历卡片 -->
        <div class="calendar-card">
          <div class="calendar-header">
            <span class="cal-title"><i class="el-icon-date"></i> 问卷日历</span>
            <div class="cal-nav">
              <el-button type="text" icon="el-icon-arrow-left" size="mini" @click="prevMonth"></el-button>
              <span class="cal-month">{{ calYear }}年{{ calMonth }}月</span>
              <el-button type="text" icon="el-icon-arrow-right" size="mini" @click="nextMonth"></el-button>
            </div>
          </div>
          <div class="cal-grid">
            <div class="cal-weekday" v-for="d in ['日','一','二','三','四','五','六']" :key="d">{{ d }}</div>
            <div
              v-for="(cell, idx) in calCells"
              :key="idx"
              class="cal-cell"
              :class="{
                'other-month': !cell.curMonth,
                'has-record': cell.hasRecord,
                'today': cell.isToday,
                'selected': cell.selected
              }"
              @click="cell.hasRecord && selectCalDate(cell)"
            >
              <span class="cal-day">{{ cell.day }}</span>
              <span v-if="cell.hasRecord" class="cal-dot"></span>
            </div>
          </div>
          <div class="cal-legend">
            <span class="legend-dot"></span><span>有问卷记录</span>
            <el-button v-if="selectedCalDate" type="text" size="mini" @click="clearCalFilter" class="clear-filter">清除筛选</el-button>
          </div>
        </div>

        <!-- 风险摘要（仅有患者筛选时显示） -->
        <div v-if="filterPatientId && riskItems.length" class="risk-summary-card">
          <div class="risk-title"><i class="el-icon-trophy"></i> 最新风险摘要</div>
          <div class="risk-items">
            <div class="risk-item" v-for="r in riskItems" :key="r.label" :class="r.level">
              <span class="risk-label">{{ r.label }}</span>
              <el-tag :type="r.tagType" size="mini">{{ r.value }}</el-tag>
            </div>
          </div>
        </div>
      </el-col>

      <!-- ===== 右侧主内容 ===== -->
      <el-col :span="18" class="right-panel">
        <!-- 工具栏 -->
        <div class="toolbar">
          <div class="toolbar-left">
            <el-button type="primary" icon="el-icon-plus" size="small" @click="handleAdd" v-hasPermi="['auditory:questionnaire:add']">新增问卷</el-button>
            <el-button type="danger" plain icon="el-icon-delete" size="small" :disabled="multiple" @click="handleDelete" v-hasPermi="['auditory:questionnaire:remove']">删除</el-button>
          </div>
          <div class="toolbar-right">
            <el-input v-model="queryParams.patientName" placeholder="搜索患者姓名" prefix-icon="el-icon-search" size="small" clearable style="width:180px;margin-right:8px" @keyup.enter.native="handleQuery" />
            <el-button type="primary" size="small" @click="handleQuery">搜索</el-button>
            <el-button size="small" @click="resetQuery">重置</el-button>
          </div>
        </div>

        <!-- 日历筛选提示 -->
        <div v-if="selectedCalDate" class="filter-tip">
          <i class="el-icon-date"></i> 当前显示 <b>{{ selectedCalDate }}</b> 的问卷记录
        </div>

        <!-- 数据表格 -->
        <div class="table-wrap">
          <el-table v-loading="loading" :data="questionnaireList" @selection-change="handleSelectionChange" class="ahm-table" stripe highlight-current-row>
            <el-table-column type="selection" width="42" align="center" />
            <el-table-column label="问卷ID" prop="qId" width="72" align="center">
              <template slot-scope="s"><span class="id-badge">#{{ s.row.qId }}</span></template>
            </el-table-column>
            <el-table-column label="患者" prop="patientName" width="90">
              <template slot-scope="s">
                <span class="patient-link" @click="selectPatient(s.row)">{{ s.row.patientName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="调查日期" prop="surveyDate" width="115" align="center">
              <template slot-scope="s"><span class="date-chip"><i class="el-icon-date"></i> {{ s.row.surveyDate }}</span></template>
            </el-table-column>
            <el-table-column label="家族听力史" width="95" align="center">
              <template slot-scope="s">
                <el-tag :type="s.row.familyHearingLoss==='1'?'danger':'success'" size="mini" effect="dark">{{ s.row.familyHearingLoss==='1'?'有':'无' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="慢性病" prop="chronicDiseases" :show-overflow-tooltip="true" />
            <el-table-column label="耳部病史" width="90" align="center">
              <template slot-scope="s">
                <el-tag :type="s.row.earHistory==='1'?'warning':'success'" size="mini" effect="dark">{{ s.row.earHistory==='1'?'有':'无' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="吸烟" width="75" align="center">
              <template slot-scope="s">
                <span class="smoke-badge" :class="{'smoke-yes': s.row.smoking!=='0'}">{{ {0:'不吸',1:'每天',2:'偶尔',3:'曾经'}[s.row.smoking] }}</span>
              </template>
            </el-table-column>
            <el-table-column label="饮酒" width="65" align="center">
              <template slot-scope="s">
                <el-tag :type="s.row.alcohol==='1'?'warning':'success'" size="mini">{{ s.row.alcohol==='1'?'是':'否' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" align="center" width="190" fixed="right">
              <template slot-scope="scope">
                <div style="white-space:nowrap">
                  <el-button size="mini" type="text" icon="el-icon-view" @click="handleView(scope.row)">查看</el-button>
                  <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['auditory:questionnaire:edit']">编辑</el-button>
                  <el-button size="mini" type="text" icon="el-icon-delete" style="color:#f56c6c" @click="handleDelete(scope.row)" v-hasPermi="['auditory:questionnaire:remove']">删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
      </el-col>
    </el-row>

    <!-- ===== 问卷表单对话框 ===== -->
    <el-dialog :title="title" :visible.sync="open" width="980px" append-to-body :close-on-click-modal="false" custom-class="ahm-dialog">
      <el-form ref="questionForm" :model="form" label-width="200px" :disabled="viewMode" class="questionnaire-form">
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
    const now = new Date()
    return {
      loading: false,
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
      calYear: now.getFullYear(),
      calMonth: now.getMonth() + 1,
      selectedCalDate: null,
      recordDates: [],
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
      queryParams: { pageNum: 1, pageSize: 10, patientName: '', patientId: null, surveyDate: null },
      form: {}
    }
  },
  computed: {
    calCells() {
      const year = this.calYear
      const month = this.calMonth
      const today = new Date()
      const todayStr = this.fmt(today)
      const firstDay = new Date(year, month - 1, 1)
      const lastDay = new Date(year, month, 0)
      const startWd = firstDay.getDay()
      const cells = []
      for (let i = 0; i < startWd; i++) {
        const d = new Date(year, month - 1, -startWd + i + 1)
        cells.push({ day: d.getDate(), curMonth: false, dateStr: this.fmt(d), hasRecord: false, isToday: false, selected: false })
      }
      for (let d = 1; d <= lastDay.getDate(); d++) {
        const dt = new Date(year, month - 1, d)
        const ds = this.fmt(dt)
        cells.push({ day: d, curMonth: true, dateStr: ds, hasRecord: this.recordDates.includes(ds), isToday: ds === todayStr, selected: ds === this.selectedCalDate })
      }
      const remaining = 42 - cells.length
      for (let i = 1; i <= remaining; i++) {
        const d = new Date(year, month, i)
        cells.push({ day: d.getDate(), curMonth: false, dateStr: this.fmt(d), hasRecord: false, isToday: false, selected: false })
      }
      return cells
    },
    latestDate() {
      const sorted = [...this.questionnaireList].filter(r => r.surveyDate).sort((a, b) => b.surveyDate.localeCompare(a.surveyDate))
      return sorted[0] ? sorted[0].surveyDate : null
    },
    riskCount() {
      const latest = this.questionnaireList[0]
      if (!latest) return 0
      let c = 0
      if (latest.familyHearingLoss === '1') c++
      if (latest.earHistory === '1') c++
      if (latest.smoking === '1') c++
      if (latest.alcohol === '1') c++
      if (latest.traumaHistory === '1') c++
      return c
    },
    riskItems() {
      const latest = this.questionnaireList[0]
      if (!latest) return []
      return [
        { label: '家族听力史', value: latest.familyHearingLoss === '1' ? '有' : '无', level: latest.familyHearingLoss === '1' ? 'danger' : 'safe', tagType: latest.familyHearingLoss === '1' ? 'danger' : 'success' },
        { label: '耳部病史', value: latest.earHistory === '1' ? '有' : '无', level: latest.earHistory === '1' ? 'warn' : 'safe', tagType: latest.earHistory === '1' ? 'warning' : 'success' },
        { label: '吸烟', value: { 0: '不吸', 1: '每天', 2: '偶尔', 3: '曾经' }[latest.smoking] || '—', level: latest.smoking === '1' ? 'warn' : 'safe', tagType: latest.smoking === '1' ? 'warning' : 'success' },
        { label: '饮酒', value: latest.alcohol === '1' ? '是' : '否', level: latest.alcohol === '1' ? 'warn' : 'safe', tagType: latest.alcohol === '1' ? 'warning' : 'success' },
        { label: '外伤史', value: latest.traumaHistory === '1' ? '有' : '无', level: latest.traumaHistory === '1' ? 'danger' : 'safe', tagType: latest.traumaHistory === '1' ? 'danger' : 'success' }
      ]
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
    this.loadAllDates()
    listPatient({ pageNum: 1, pageSize: 999 }).then(r => { this.patientOptions = r.rows })
  },
  methods: {
    fmt(d) {
      const y = d.getFullYear()
      const m = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      return `${y}-${m}-${day}`
    },
    getList() {
      this.loading = true
      listQuestionnaire(this.queryParams).then(r => {
        this.questionnaireList = r.rows
        this.total = r.total
        this.loading = false
      })
    },
    loadAllDates() {
      const q = Object.assign({}, this.queryParams, { pageNum: 1, pageSize: 9999, surveyDate: null })
      listQuestionnaire(q).then(r => {
        this.recordDates = r.rows.filter(i => i.surveyDate).map(i => i.surveyDate)
      })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    selectPatient(row) {
      this.filterPatientId = row.patientId
      this.filterPatientName = row.patientName
      this.queryParams.patientId = row.patientId
      this.queryParams.patientName = ''
      this.queryParams.pageNum = 1
      this.getList()
      this.loadAllDates()
    },
    clearPatientFilter() {
      this.filterPatientId = null
      this.filterPatientName = ''
      this.queryParams.patientId = null
      this.queryParams.pageNum = 1
      this.getList()
      this.loadAllDates()
    },
    resetQuery() {
      this.queryParams.patientName = ''
      this.queryParams.surveyDate = null
      this.selectedCalDate = null
      this.queryParams.pageNum = 1
      this.getList()
    },
    handleSelectionChange(s) { this.ids = s.map(i => i.qId); this.multiple = !s.length },
    prevMonth() {
      if (this.calMonth === 1) { this.calYear--; this.calMonth = 12 } else { this.calMonth-- }
    },
    nextMonth() {
      if (this.calMonth === 12) { this.calYear++; this.calMonth = 1 } else { this.calMonth++ }
    },
    selectCalDate(cell) {
      this.selectedCalDate = cell.dateStr
      this.queryParams.surveyDate = cell.dateStr
      this.queryParams.pageNum = 1
      this.getList()
    },
    clearCalFilter() {
      this.selectedCalDate = null
      this.queryParams.surveyDate = null
      this.queryParams.pageNum = 1
      this.getList()
    },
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
        delQuestionnaire(qIds).then(() => { this.getList(); this.loadAllDates(); this.$message.success('删除成功') })
      })
    },
    submitForm() {
      this.form.chronicDiseases = this.chronicDiseasesArr.join(',')
      this.form.ototoxicDrugs = this.ototoxicDrugsArr.join(',')
      this.form.chemicalExposure = this.chemicalExposureArr.join(',')
      const fn = this.form.qId ? updateQuestionnaire : addQuestionnaire
      fn(this.form).then(() => { this.$message.success(this.form.qId ? '修改成功' : '新增成功'); this.open = false; this.getList(); this.loadAllDates() })
    }
  }
}
</script>

<style scoped>
.ahm-page { padding: 16px; background: #f0f2f7; min-height: 100%; }

.patient-banner {
  background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%);
  color: #fff; border-radius: 10px; padding: 12px 20px; margin-bottom: 16px;
  display: flex; align-items: center; font-size: 16px; font-weight: 600;
  box-shadow: 0 4px 12px rgba(24,144,255,0.3);
}
.patient-banner i { font-size: 20px; margin-right: 8px; }
.patient-banner .sub { font-size: 13px; font-weight: 400; margin-left: 4px; opacity: 0.85; }
.back-btn { color: #fff; border-color: rgba(255,255,255,0.6); background: rgba(255,255,255,0.15); margin-left: 8px; }

.main-layout { margin: 0 !important; }
.left-panel { padding-right: 8px !important; }
.right-panel { padding-left: 8px !important; }

.stat-cards { display: flex; flex-direction: column; gap: 10px; margin-bottom: 14px; }
.stat-card { display: flex; align-items: center; padding: 14px 16px; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); background: #fff; }
.stat-card.total { border-left: 4px solid #1890ff; }
.stat-card.risk { border-left: 4px solid #ff4d4f; }
.stat-card.latest { border-left: 4px solid #52c41a; }
.stat-icon { font-size: 28px; margin-right: 14px; color: #1890ff; }
.stat-card.risk .stat-icon { color: #ff4d4f; }
.stat-card.latest .stat-icon { color: #52c41a; }
.stat-num { font-size: 22px; font-weight: 700; color: #1a1a2e; line-height: 1.2; }
.stat-label { font-size: 12px; color: #8c9ab0; margin-top: 2px; }

.calendar-card { background: #fff; border-radius: 10px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); margin-bottom: 14px; }
.calendar-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.cal-title { font-size: 13px; font-weight: 600; color: #1a1a2e; }
.cal-title i { color: #1890ff; margin-right: 4px; }
.cal-nav { display: flex; align-items: center; gap: 2px; }
.cal-month { font-size: 13px; color: #333; min-width: 70px; text-align: center; }
.cal-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 2px; }
.cal-weekday { text-align: center; font-size: 11px; color: #adb5c4; padding: 4px 0; font-weight: 600; }
.cal-cell { position: relative; text-align: center; padding: 5px 0; border-radius: 6px; font-size: 12px; color: #333; cursor: default; transition: all 0.2s; min-height: 32px; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.cal-cell.other-month { color: #ccc; }
.cal-cell.has-record { cursor: pointer; background: #e6f4ff; color: #1890ff; font-weight: 600; }
.cal-cell.has-record:hover { background: #bae0ff; transform: scale(1.08); }
.cal-cell.today { background: #f6ffed; color: #52c41a; font-weight: 700; }
.cal-cell.today.has-record { background: #d9f7be; }
.cal-cell.selected { background: #1890ff !important; color: #fff !important; box-shadow: 0 2px 6px rgba(24,144,255,0.5); }
.cal-dot { width: 5px; height: 5px; border-radius: 50%; background: #1890ff; margin-top: 1px; }
.cal-cell.selected .cal-dot { background: #fff; }
.cal-legend { display: flex; align-items: center; margin-top: 8px; font-size: 11px; color: #8c9ab0; }
.legend-dot { width: 8px; height: 8px; border-radius: 50%; background: #1890ff; margin-right: 4px; }
.clear-filter { margin-left: auto; color: #ff4d4f; font-size: 11px; }

.risk-summary-card { background: #fff; border-radius: 10px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
.risk-title { font-size: 13px; font-weight: 600; color: #1a1a2e; margin-bottom: 10px; }
.risk-title i { color: #faad14; margin-right: 4px; }
.risk-items { display: flex; flex-direction: column; gap: 7px; }
.risk-item { display: flex; align-items: center; justify-content: space-between; padding: 5px 8px; border-radius: 6px; background: #f9fafc; }
.risk-label { font-size: 12px; color: #555; }
.risk-item.danger { background: #fff1f0; }
.risk-item.warn { background: #fffbe6; }

.toolbar { display: flex; align-items: center; justify-content: space-between; background: #fff; padding: 12px 16px; border-radius: 10px 10px 0 0; border-bottom: 1px solid #f0f0f0; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.toolbar-left { display: flex; gap: 8px; }
.toolbar-right { display: flex; align-items: center; }

.filter-tip { background: #e6f4ff; color: #1890ff; font-size: 12px; padding: 6px 14px; border-left: 3px solid #1890ff; }

.table-wrap { background: #fff; border-radius: 0 0 10px 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); overflow: hidden; }
.ahm-table { border-radius: 0; }
.id-badge { font-size: 11px; background: #f0f2ff; color: #597ef7; padding: 1px 6px; border-radius: 10px; font-weight: 600; }
.date-chip { font-size: 12px; color: #1890ff; }
.smoke-badge { font-size: 12px; color: #555; padding: 2px 6px; border-radius: 10px; background: #f5f5f5; }
.smoke-badge.smoke-yes { background: #fff7e6; color: #d46b08; }
.patient-link { color: #1890ff; cursor: pointer; font-weight: 500; }
.patient-link:hover { text-decoration: underline; }

.questionnaire-form >>> .el-form-item__label { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; line-height: 36px; }
</style>
