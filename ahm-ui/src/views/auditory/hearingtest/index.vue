<template>
  <div class="ahm-page">
    <!-- 顶部患者标题栏 -->
    <div v-if="filterPatientName" class="patient-banner">
      <i class="el-icon-headset"></i>
      <span>{{ filterPatientName }}</span>
      <span class="sub">的听力测试档案</span>
      <el-button size="mini" icon="el-icon-s-unfold" class="back-btn" style="margin-left:auto" @click="clearPatientFilter">查看全部</el-button>
      <el-button size="mini" icon="el-icon-back" class="back-btn" @click="$router.push('/auditory/patient')">返回患者列表</el-button>
    </div>

    <el-row :gutter="16" class="main-layout">
      <!-- ===== 左侧面板 ===== -->
      <el-col :span="6" class="left-panel">
        <!-- 统计卡片 -->
        <div class="stat-cards">
          <div class="stat-card total">
            <div class="stat-icon"><i class="el-icon-data-analysis"></i></div>
            <div class="stat-info">
              <div class="stat-num">{{ total }}</div>
              <div class="stat-label">测试总次数</div>
            </div>
          </div>
          <div class="stat-card grade" v-if="filterPatientId">
            <div class="stat-icon"><i class="el-icon-trophy"></i></div>
            <div class="stat-info">
              <div class="stat-num" :style="latestGradeColor">{{ latestGrade || '—' }}</div>
              <div class="stat-label">最新听力级别</div>
            </div>
          </div>
          <div class="stat-card pta" v-if="filterPatientId">
            <div class="stat-icon"><i class="el-icon-odometer"></i></div>
            <div class="stat-info">
              <div class="stat-num">{{ latestPta != null ? latestPta + ' dB' : '—' }}</div>
              <div class="stat-label">最新双耳均值PTA</div>
            </div>
          </div>
        </div>

        <!-- 日历卡片 -->
        <div class="calendar-card">
          <div class="calendar-header">
            <span class="cal-title"><i class="el-icon-date"></i> 测试日历</span>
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
            <span class="legend-dot"></span><span>有测试记录</span>
            <el-button v-if="selectedCalDate" type="text" size="mini" @click="clearCalFilter" class="clear-filter">清除筛选</el-button>
          </div>
        </div>

        <!-- PTA趋势迷你图（仅患者筛选时显示） -->
        <div v-if="filterPatientId" class="trend-card">
          <div class="trend-title"><i class="el-icon-trend-charts"></i> PTA历史趋势</div>
          <div ref="trendRef" class="trend-chart"></div>
          <div v-if="!trendHasData" class="trend-empty"><i class="el-icon-data-line"></i> 暂无多次测试数据</div>
        </div>
      </el-col>

      <!-- ===== 右侧主内容 ===== -->
      <el-col :span="18" class="right-panel">
        <!-- 工具栏 -->
        <div class="toolbar">
          <div class="toolbar-left">
            <el-button type="primary" icon="el-icon-plus" size="small" @click="handleAdd" v-hasPermi="['auditory:hearingtest:add']">新增测试</el-button>
            <el-button type="danger" plain icon="el-icon-delete" size="small" :disabled="multiple" @click="handleDelete" v-hasPermi="['auditory:hearingtest:remove']">删除</el-button>
            <el-button type="warning" plain icon="el-icon-download" size="small" @click="handleExport" v-hasPermi="['auditory:hearingtest:export']">导出</el-button>
          </div>
          <div class="toolbar-right">
            <el-input v-model="queryParams.patientName" placeholder="搜索患者姓名" prefix-icon="el-icon-search" size="small" clearable style="width:160px;margin-right:8px" @keyup.enter.native="handleQuery" />
            <el-select v-model="queryParams.hearingGrade" placeholder="听力级别" clearable size="small" style="width:110px;margin-right:8px">
              <el-option v-for="opt in gradeOptions" :key="opt" :label="opt" :value="opt" />
            </el-select>
            <el-button type="primary" size="small" @click="handleQuery">搜索</el-button>
            <el-button size="small" @click="resetQuery">重置</el-button>
          </div>
        </div>

        <!-- 日历筛选提示 -->
        <div v-if="selectedCalDate" class="filter-tip">
          <i class="el-icon-date"></i> 当前显示 <b>{{ selectedCalDate }}</b> 的测试记录
        </div>

        <!-- 数据表格 -->
        <div class="table-wrap">
          <el-table v-loading="loading" :data="testList" @selection-change="handleSelectionChange" class="ahm-table" stripe highlight-current-row>
            <el-table-column type="selection" width="42" align="center" />
            <el-table-column label="ID" prop="testId" width="60" align="center">
              <template slot-scope="s"><span class="id-badge">#{{ s.row.testId }}</span></template>
            </el-table-column>
            <el-table-column label="患者" prop="patientName" width="90">
              <template slot-scope="s">
                <span class="patient-link" @click="selectPatient(s.row)">{{ s.row.patientName }}</span>
              </template>
            </el-table-column>
            <el-table-column label="测试日期" prop="testDate" width="112" align="center">
              <template slot-scope="s"><span class="date-chip"><i class="el-icon-date"></i> {{ s.row.testDate }}</span></template>
            </el-table-column>
            <el-table-column label="类型" prop="testType" width="90" />
            <el-table-column label="左耳PTA" prop="leftPta" width="90" align="center">
              <template slot-scope="s">
                <span class="pta-val" :style="ptaStyle(s.row.leftPta)">{{ s.row.leftPta != null ? s.row.leftPta + ' dB' : '—' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="右耳PTA" prop="rightPta" width="90" align="center">
              <template slot-scope="s">
                <span class="pta-val" :style="ptaStyle(s.row.rightPta)">{{ s.row.rightPta != null ? s.row.rightPta + ' dB' : '—' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="听力级别" width="90" align="center">
              <template slot-scope="s">
                <el-tag :type="gradeTagType(s.row.hearingGrade)" size="small" effect="dark">{{ s.row.hearingGrade || '—' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="测试人员" prop="tester" width="90" />
            <el-table-column label="机构" prop="hospital" :show-overflow-tooltip="true" />
            <el-table-column label="操作" align="center" width="170" fixed="right">
              <template slot-scope="scope">
                <el-button size="mini" type="text" icon="el-icon-data-analysis" @click="handleChart(scope.row)">图表</el-button>
                <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['auditory:hearingtest:edit']">编辑</el-button>
                <el-button size="mini" type="text" icon="el-icon-delete" style="color:#f56c6c" @click="handleDelete(scope.row)" v-hasPermi="['auditory:hearingtest:remove']">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />
      </el-col>
    </el-row>

    <!-- ===== 新增/编辑对话框 ===== -->
    <el-dialog :title="title" :visible.sync="open" width="860px" append-to-body custom-class="ahm-dialog">
      <el-form ref="testForm" :model="form" label-width="120px">
        <el-row>
          <el-col :span="12">
            <el-form-item label="患者" prop="patientId">
              <el-select v-model="form.patientId" placeholder="请选择患者" style="width:100%" filterable :disabled="!!filterPatientId">
                <el-option v-for="p in patientOptions" :key="p.patientId" :label="p.patientName" :value="p.patientId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="测试日期" prop="testDate">
              <el-date-picker v-model="form.testDate" type="date" value-format="yyyy-MM-dd" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="测试类型" prop="testType">
              <el-input v-model="form.testType" placeholder="如：纯音测听" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="测试人员" prop="tester">
              <el-input v-model="form.tester" placeholder="测试人员姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="测试机构" prop="hospital">
              <el-input v-model="form.hospital" placeholder="请输入测试医院/机构" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-table :data="freqRows" border size="small" style="margin-top:12px">
          <el-table-column label="频率(Hz)" prop="label" width="120" align="center" />
          <el-table-column v-for="freq in freqList" :key="freq" :label="String(freq)" align="center">
            <template slot-scope="s">
              <el-input-number v-model="form[s.row.prefix + freq + 'hz']" :min="-10" :max="120" :precision="0" size="small" style="width:80px" controls-position="right" />
            </template>
          </el-table-column>
        </el-table>
        <div style="font-size:12px;color:#999;margin-top:4px">* 单位：dB HL；PTA与听力级别由系统自动计算（500+1000+2000+4000 Hz 均值）</div>
        <el-row style="margin-top:12px">
          <el-col :span="24">
            <el-form-item label="测试结论" prop="conclusion">
              <el-input v-model="form.conclusion" type="textarea" :rows="2" placeholder="请输入测试结论" />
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
        <el-button @click="open = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </el-dialog>

    <!-- ===== 听力图表对话框（增强版）===== -->
    <el-dialog title="听力测试详情" :visible.sync="chartOpen" width="820px" append-to-body custom-class="ahm-chart-dialog">
      <div class="chart-dialog-header">
        <div class="chart-tags">
          <el-tag type="primary" effect="plain"><i class="el-icon-user"></i> {{ chartData.patientName }}</el-tag>
          <el-tag effect="plain"><i class="el-icon-date"></i> {{ chartData.testDate }}</el-tag>
          <el-tag :type="gradeTagType(chartData.hearingGrade)" effect="dark">{{ chartData.hearingGrade }}</el-tag>
        </div>
        <div class="chart-pta-row">
          <div class="chart-pta-item left">
            <span class="pta-ear">左耳</span>
            <span class="pta-number" :style="ptaStyle(chartData.leftPta)">{{ chartData.leftPta != null ? chartData.leftPta + ' dB' : '—' }}</span>
          </div>
          <div class="pta-divider"></div>
          <div class="chart-pta-item right">
            <span class="pta-ear">右耳</span>
            <span class="pta-number" :style="ptaStyle(chartData.rightPta)">{{ chartData.rightPta != null ? chartData.rightPta + ' dB' : '—' }}</span>
          </div>
        </div>
      </div>
      <!-- 听力图区域背景色带 -->
      <div class="audiogram-wrap">
        <div ref="chartRef" style="width:100%;height:380px"></div>
      </div>
      <!-- 频率阈值数据表 -->
      <el-table :data="chartTableData" border size="small" style="margin-top:12px" class="freq-table">
        <el-table-column label="频率(Hz)" prop="freq" align="center" width="100" />
        <el-table-column label="左耳(dBHL)" prop="left" align="center">
          <template slot-scope="s"><span :style="ptaStyle(s.row.left)">{{ s.row.left !== '--' ? s.row.left : '—' }}</span></template>
        </el-table-column>
        <el-table-column label="右耳(dBHL)" prop="right" align="center">
          <template slot-scope="s"><span :style="ptaStyle(s.row.right)">{{ s.row.right !== '--' ? s.row.right : '—' }}</span></template>
        </el-table-column>
        <el-table-column label="级别判定" align="center">
          <template slot-scope="s">
            <el-tag :type="gradeTagType(levelByThreshold(Math.max(s.row.left || 0, s.row.right || 0)))" size="mini">
              {{ levelByThreshold(Math.max(s.row.left !== '--' ? s.row.left : 0, s.row.right !== '--' ? s.row.right : 0)) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { listHearingTest, getHearingTest, addHearingTest, updateHearingTest, delHearingTest } from '@/api/auditory/hearingtest'
import { listPatient } from '@/api/auditory/patient'

export default {
  name: 'AuditoryHearingTest',
  data() {
    const now = new Date()
    return {
      loading: false,
      total: 0,
      testList: [],
      open: false,
      chartOpen: false,
      title: '',
      multiple: true,
      ids: [],
      patientOptions: [],
      filterPatientId: null,
      filterPatientName: '',
      chartData: {},
      chartTableData: [],
      calYear: now.getFullYear(),
      calMonth: now.getMonth() + 1,
      selectedCalDate: null,
      recordDates: [],
      allPatientTests: [], // 用于趋势图
      trendHasData: false,
      gradeOptions: ['正常', '轻度', '中度', '中重度', '重度', '极重度'],
      freqRows: [{ label: '左耳(dBHL)', prefix: 'left' }, { label: '右耳(dBHL)', prefix: 'right' }],
      freqList: [250, 500, 1000, 2000, 3000, 4000, 6000, 8000],
      queryParams: { pageNum: 1, pageSize: 10, patientName: '', hearingGrade: '', patientId: null, testDate: null },
      form: { testType: '纯音测听' }
    }
  },
  computed: {
    calCells() {
      const year = this.calYear, month = this.calMonth
      const today = new Date(), todayStr = this.fmt(today)
      const firstDay = new Date(year, month - 1, 1)
      const lastDay = new Date(year, month, 0)
      const startWd = firstDay.getDay()
      const cells = []
      for (let i = 0; i < startWd; i++) {
        const d = new Date(year, month - 1, -startWd + i + 1)
        cells.push({ day: d.getDate(), curMonth: false, dateStr: this.fmt(d), hasRecord: false, isToday: false, selected: false })
      }
      for (let d = 1; d <= lastDay.getDate(); d++) {
        const dt = new Date(year, month - 1, d), ds = this.fmt(dt)
        cells.push({ day: d, curMonth: true, dateStr: ds, hasRecord: this.recordDates.includes(ds), isToday: ds === todayStr, selected: ds === this.selectedCalDate })
      }
      const remaining = 42 - cells.length
      for (let i = 1; i <= remaining; i++) {
        const d = new Date(year, month, i)
        cells.push({ day: d.getDate(), curMonth: false, dateStr: this.fmt(d), hasRecord: false, isToday: false, selected: false })
      }
      return cells
    },
    latestGrade() {
      const sorted = [...this.testList].filter(r => r.testDate).sort((a, b) => b.testDate.localeCompare(a.testDate))
      return sorted[0] ? sorted[0].hearingGrade : null
    },
    latestGradeColor() {
      const colorMap = { '正常': 'color:#52c41a', '轻度': 'color:#1890ff', '中度': 'color:#faad14', '中重度': 'color:#fa8c16', '重度': 'color:#f5222d', '极重度': 'color:#820014' }
      return colorMap[this.latestGrade] || 'color:#333'
    },
    latestPta() {
      const sorted = [...this.testList].filter(r => r.testDate).sort((a, b) => b.testDate.localeCompare(a.testDate))
      if (!sorted[0]) return null
      const r = sorted[0]
      if (r.leftPta != null && r.rightPta != null) return Math.round((r.leftPta + r.rightPta) / 2)
      return r.leftPta != null ? r.leftPta : r.rightPta
    }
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
      const y = d.getFullYear(), m = String(d.getMonth() + 1).padStart(2, '0'), day = String(d.getDate()).padStart(2, '0')
      return `${y}-${m}-${day}`
    },
    getList() {
      this.loading = true
      listHearingTest(this.queryParams).then(r => {
        this.testList = r.rows
        this.total = r.total
        this.loading = false
      })
    },
    loadAllDates() {
      const q = Object.assign({}, this.queryParams, { pageNum: 1, pageSize: 9999, testDate: null })
      listHearingTest(q).then(r => {
        this.recordDates = r.rows.filter(i => i.testDate).map(i => i.testDate)
        this.allPatientTests = r.rows.filter(i => i.testDate).sort((a, b) => a.testDate.localeCompare(b.testDate))
        this.trendHasData = this.allPatientTests.length > 1
        this.$nextTick(() => { if (this.trendHasData) this.renderTrend() })
      })
    },
    renderTrend() {
      if (!this.$refs.trendRef) return
      const chart = echarts.init(this.$refs.trendRef)
      const dates = this.allPatientTests.map(t => t.testDate)
      const leftData = this.allPatientTests.map(t => t.leftPta)
      const rightData = this.allPatientTests.map(t => t.rightPta)
      chart.setOption({
        backgroundColor: 'transparent',
        tooltip: { trigger: 'axis', formatter: p => `${p[0].axisValue}<br/>左耳: ${p[0].value ?? '—'} dB<br/>右耳: ${p[1] ? (p[1].value ?? '—') + ' dB' : '—'}` },
        legend: { bottom: 0, data: ['左耳PTA', '右耳PTA'], textStyle: { fontSize: 11 }, itemWidth: 14, itemHeight: 8 },
        grid: { left: '14%', right: '5%', top: '12%', bottom: '22%' },
        xAxis: { type: 'category', data: dates, axisLabel: { fontSize: 10, rotate: 30 }, axisLine: { lineStyle: { color: '#dde3ed' } } },
        yAxis: { type: 'value', name: 'dB', inverse: true, min: 0, max: 120, interval: 20, nameTextStyle: { fontSize: 10 }, axisLabel: { fontSize: 10 }, splitLine: { lineStyle: { color: '#f0f3f8' } } },
        series: [
          { name: '左耳PTA', type: 'line', data: leftData, smooth: true, symbol: 'circle', symbolSize: 7, lineStyle: { color: '#5470c6', width: 2 }, itemStyle: { color: '#5470c6' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(84,112,198,0.18)' }, { offset: 1, color: 'rgba(84,112,198,0)' }] } } },
          { name: '右耳PTA', type: 'line', data: rightData, smooth: true, symbol: 'circle', symbolSize: 7, lineStyle: { color: '#ee6666', width: 2 }, itemStyle: { color: '#ee6666' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(238,102,102,0.18)' }, { offset: 1, color: 'rgba(238,102,102,0)' }] } } }
        ]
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
      this.queryParams.hearingGrade = ''
      this.queryParams.testDate = null
      this.selectedCalDate = null
      this.queryParams.pageNum = 1
      this.getList()
    },
    handleSelectionChange(s) { this.ids = s.map(i => i.testId); this.multiple = !s.length },
    prevMonth() { if (this.calMonth === 1) { this.calYear--; this.calMonth = 12 } else { this.calMonth-- } },
    nextMonth() { if (this.calMonth === 12) { this.calYear++; this.calMonth = 1 } else { this.calMonth++ } },
    selectCalDate(cell) {
      this.selectedCalDate = cell.dateStr
      this.queryParams.testDate = cell.dateStr
      this.queryParams.pageNum = 1
      this.getList()
    },
    clearCalFilter() {
      this.selectedCalDate = null
      this.queryParams.testDate = null
      this.queryParams.pageNum = 1
      this.getList()
    },
    reset() { this.form = { testType: '纯音测听' }; if (this.filterPatientId) this.form.patientId = this.filterPatientId },
    handleAdd() { this.reset(); this.title = '新增听力测试'; this.open = true },
    handleUpdate(row) { getHearingTest(row.testId).then(r => { this.form = { ...r.data }; this.title = '修改听力测试'; this.open = true }) },
    handleDelete(row) {
      const testIds = row.testId || this.ids
      this.$confirm('确认删除该听力测试记录？', '警告', { type: 'warning' }).then(() => {
        delHearingTest(testIds).then(() => { this.getList(); this.loadAllDates(); this.$message.success('删除成功') })
      })
    },
    handleExport() {
      this.download('auditory/hearingtest/export', { ...this.queryParams }, `hearing_test_${new Date().getTime()}.xlsx`)
    },
    handleChart(row) {
      this.chartData = { ...row }
      this.chartTableData = this.freqList.map(f => ({ freq: f, left: row['left' + f + 'hz'] != null ? row['left' + f + 'hz'] : '--', right: row['right' + f + 'hz'] != null ? row['right' + f + 'hz'] : '--' }))
      this.chartOpen = true
      this.$nextTick(() => { this.renderAudiogram(row) })
    },
    renderAudiogram(row) {
      if (!this.$refs.chartRef) return
      const chart = echarts.init(this.$refs.chartRef)
      const freqs = ['250', '500', '1000', '2000', '3000', '4000', '6000', '8000']
      const leftData = freqs.map(f => row['left' + f + 'hz'] != null ? row['left' + f + 'hz'] : null)
      const rightData = freqs.map(f => row['right' + f + 'hz'] != null ? row['right' + f + 'hz'] : null)
      // 听力分级背景色区域
      const markAreas = [
        [{ yAxis: -10, itemStyle: { color: 'rgba(82,196,26,0.07)' }, name: '正常' }, { yAxis: 25 }],
        [{ yAxis: 25, itemStyle: { color: 'rgba(24,144,255,0.07)' } }, { yAxis: 40 }],
        [{ yAxis: 40, itemStyle: { color: 'rgba(250,173,20,0.07)' } }, { yAxis: 55 }],
        [{ yAxis: 55, itemStyle: { color: 'rgba(250,140,22,0.1)' } }, { yAxis: 70 }],
        [{ yAxis: 70, itemStyle: { color: 'rgba(245,34,45,0.1)' } }, { yAxis: 90 }],
        [{ yAxis: 90, itemStyle: { color: 'rgba(130,0,20,0.12)' } }, { yAxis: 120 }]
      ]
      chart.setOption({
        backgroundColor: '#fff',
        title: { text: '纯音听力图 (Audiogram)', left: 'center', textStyle: { fontSize: 14, fontWeight: 600, color: '#333' } },
        legend: { bottom: 0, data: ['左耳 ×', '右耳 ○'], textStyle: { fontSize: 13 } },
        xAxis: { type: 'category', data: freqs, name: '频率 (Hz)', nameLocation: 'end', nameTextStyle: { fontSize: 12 }, axisLabel: { fontSize: 12 }, axisLine: { lineStyle: { color: '#aaa' } }, splitLine: { show: true, lineStyle: { color: '#eee' } } },
        yAxis: { type: 'value', name: '听阈 (dB HL)', inverse: true, min: -10, max: 120, interval: 10, nameTextStyle: { fontSize: 12 }, axisLabel: { fontSize: 12 }, splitLine: { lineStyle: { color: '#eee' } } },
        series: [
          { name: '左耳 ×', type: 'line', data: leftData, symbol: 'path://M-5,-5L5,5M5,-5L-5,5', symbolSize: 14, lineStyle: { color: '#1890ff', width: 2.5 }, itemStyle: { color: '#1890ff' }, connectNulls: false, markArea: { silent: true, data: markAreas } },
          { name: '右耳 ○', type: 'line', data: rightData, symbol: 'circle', symbolSize: 10, lineStyle: { color: '#f5222d', width: 2.5, type: 'dashed' }, itemStyle: { color: '#f5222d', borderWidth: 2 }, connectNulls: false }
        ],
        tooltip: { trigger: 'axis', formatter: p => { const f = p[0].axisValue + ' Hz'; return `${f}<br/>${p.map(s => `${s.seriesName}: ${s.value != null ? s.value + ' dB' : '—'}`).join('<br/>')}` } },
        grid: { left: '10%', right: '5%', top: '13%', bottom: '13%' }
      })
    },
    submitForm() {
      const fn = this.form.testId ? updateHearingTest : addHearingTest
      fn(this.form).then(() => { this.$message.success(this.form.testId ? '修改成功' : '新增成功'); this.open = false; this.getList(); this.loadAllDates() })
    },
    ptaStyle(pta) {
      if (pta == null || pta === '--') return 'color:#999'
      if (pta <= 25) return 'color:#52c41a;font-weight:600'
      if (pta <= 40) return 'color:#1890ff;font-weight:600'
      if (pta <= 55) return 'color:#faad14;font-weight:600'
      if (pta <= 70) return 'color:#fa8c16;font-weight:600'
      return 'color:#f5222d;font-weight:700'
    },
    gradeTagType(grade) {
      const map = { '正常': 'success', '轻度': 'primary', '中度': 'warning', '中重度': 'warning', '重度': 'danger', '极重度': 'danger' }
      return map[grade] || 'info'
    },
    levelByThreshold(v) {
      if (v <= 25) return '正常'
      if (v <= 40) return '轻度'
      if (v <= 55) return '中度'
      if (v <= 70) return '中重度'
      if (v <= 90) return '重度'
      return '极重度'
    }
  }
}
</script>

<style scoped>
.ahm-page { padding: 16px; background: #f0f2f7; min-height: 100%; }

.patient-banner {
  background: linear-gradient(135deg, #722ed1 0%, #531dab 100%);
  color: #fff; border-radius: 10px; padding: 12px 20px; margin-bottom: 16px;
  display: flex; align-items: center; font-size: 16px; font-weight: 600;
  box-shadow: 0 4px 12px rgba(114,46,209,0.3);
}
.patient-banner i { font-size: 20px; margin-right: 8px; }
.patient-banner .sub { font-size: 13px; font-weight: 400; margin-left: 4px; opacity: 0.85; }
.back-btn { color: #fff; border-color: rgba(255,255,255,0.6); background: rgba(255,255,255,0.15); margin-left: 8px; }

.main-layout { margin: 0 !important; }
.left-panel { padding-right: 8px !important; }
.right-panel { padding-left: 8px !important; }

.stat-cards { display: flex; flex-direction: column; gap: 10px; margin-bottom: 14px; }
.stat-card { display: flex; align-items: center; padding: 14px 16px; border-radius: 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); background: #fff; }
.stat-card.total { border-left: 4px solid #722ed1; }
.stat-card.grade { border-left: 4px solid #1890ff; }
.stat-card.pta { border-left: 4px solid #13c2c2; }
.stat-icon { font-size: 28px; margin-right: 14px; color: #722ed1; }
.stat-card.grade .stat-icon { color: #1890ff; }
.stat-card.pta .stat-icon { color: #13c2c2; }
.stat-num { font-size: 20px; font-weight: 700; color: #1a1a2e; line-height: 1.2; }
.stat-label { font-size: 12px; color: #8c9ab0; margin-top: 2px; }

.calendar-card { background: #fff; border-radius: 10px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); margin-bottom: 14px; }
.calendar-header { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; }
.cal-title { font-size: 13px; font-weight: 600; color: #1a1a2e; }
.cal-title i { color: #722ed1; margin-right: 4px; }
.cal-nav { display: flex; align-items: center; gap: 2px; }
.cal-month { font-size: 13px; color: #333; min-width: 70px; text-align: center; }
.cal-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 2px; }
.cal-weekday { text-align: center; font-size: 11px; color: #adb5c4; padding: 4px 0; font-weight: 600; }
.cal-cell { position: relative; text-align: center; padding: 5px 0; border-radius: 6px; font-size: 12px; color: #333; cursor: default; transition: all 0.2s; min-height: 32px; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.cal-cell.other-month { color: #ccc; }
.cal-cell.has-record { cursor: pointer; background: #f9f0ff; color: #722ed1; font-weight: 600; }
.cal-cell.has-record:hover { background: #efdbff; transform: scale(1.08); }
.cal-cell.today { background: #f6ffed; color: #52c41a; font-weight: 700; }
.cal-cell.selected { background: #722ed1 !important; color: #fff !important; box-shadow: 0 2px 6px rgba(114,46,209,0.5); }
.cal-dot { width: 5px; height: 5px; border-radius: 50%; background: #722ed1; margin-top: 1px; }
.cal-cell.selected .cal-dot { background: #fff; }
.cal-legend { display: flex; align-items: center; margin-top: 8px; font-size: 11px; color: #8c9ab0; }
.legend-dot { width: 8px; height: 8px; border-radius: 50%; background: #722ed1; margin-right: 4px; }
.clear-filter { margin-left: auto; color: #ff4d4f; font-size: 11px; }

.trend-card { background: #fff; border-radius: 10px; padding: 14px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
.trend-title { font-size: 13px; font-weight: 600; color: #1a1a2e; margin-bottom: 8px; }
.trend-title i { color: #13c2c2; margin-right: 4px; }
.trend-chart { width: 100%; height: 180px; }
.trend-empty { text-align: center; color: #bbb; font-size: 12px; padding: 20px 0; }

.toolbar { display: flex; align-items: center; justify-content: space-between; background: #fff; padding: 12px 16px; border-radius: 10px 10px 0 0; border-bottom: 1px solid #f0f0f0; box-shadow: 0 2px 8px rgba(0,0,0,0.05); }
.toolbar-left { display: flex; gap: 8px; }
.toolbar-right { display: flex; align-items: center; }
.filter-tip { background: #f9f0ff; color: #722ed1; font-size: 12px; padding: 6px 14px; border-left: 3px solid #722ed1; }
.table-wrap { background: #fff; border-radius: 0 0 10px 10px; box-shadow: 0 2px 8px rgba(0,0,0,0.05); overflow: hidden; }
.id-badge { font-size: 11px; background: #f9f0ff; color: #722ed1; padding: 1px 6px; border-radius: 10px; font-weight: 600; }
.date-chip { font-size: 12px; color: #722ed1; }
.patient-link { color: #1890ff; cursor: pointer; font-weight: 500; }
.patient-link:hover { text-decoration: underline; }
.pta-val { font-weight: 600; font-size: 13px; }

/* 听力图对话框 */
.chart-dialog-header { background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%); border-radius: 8px; padding: 16px 20px; margin-bottom: 14px; }
.chart-tags { display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap; }
.chart-pta-row { display: flex; align-items: center; justify-content: center; gap: 20px; }
.chart-pta-item { text-align: center; }
.pta-ear { display: block; font-size: 12px; color: rgba(255,255,255,0.65); margin-bottom: 4px; }
.pta-number { font-size: 26px; font-weight: 700; }
.chart-pta-item.left .pta-number { color: #69c0ff; }
.chart-pta-item.right .pta-number { color: #ff7875; }
.pta-divider { width: 1px; height: 40px; background: rgba(255,255,255,0.2); }
.audiogram-wrap { border-radius: 8px; overflow: hidden; border: 1px solid #f0f0f0; }
.freq-table { border-radius: 8px; overflow: hidden; }
</style>
