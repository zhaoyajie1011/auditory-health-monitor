<template>
  <div class="app-container">
    <el-alert v-if="filterPatientName" :title="'当前显示：' + filterPatientName + ' 的听力测试记录'" type="info" show-icon :closable="false" class="mb8" />

    <el-form :model="queryParams" ref="queryForm" :inline="true" v-show="showSearch" label-width="80px">
      <el-form-item label="患者姓名" prop="patientName">
        <el-input v-model="queryParams.patientName" placeholder="请输入患者姓名" clearable @keyup.enter.native="handleQuery" />
      </el-form-item>
      <el-form-item label="听力级别" prop="hearingGrade">
        <el-select v-model="queryParams.hearingGrade" placeholder="请选择" clearable>
          <el-option v-for="opt in gradeOptions" :key="opt" :label="opt" :value="opt" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="el-icon-plus" size="mini" @click="handleAdd" v-hasPermi="['auditory:hearingtest:add']">新增测试</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="el-icon-delete" size="mini" :disabled="multiple" @click="handleDelete" v-hasPermi="['auditory:hearingtest:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="el-icon-download" size="mini" @click="handleExport" v-hasPermi="['auditory:hearingtest:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5" v-if="filterPatientId">
        <el-button size="mini" icon="el-icon-back" @click="$router.push('/auditory/patient')">返回患者列表</el-button>
      </el-col>
      <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
    </el-row>

    <el-table v-loading="loading" :data="testList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="测试ID" prop="testId" width="80" align="center" />
      <el-table-column label="患者姓名" prop="patientName" width="100" />
      <el-table-column label="测试日期" prop="testDate" width="120" align="center" />
      <el-table-column label="测试类型" prop="testType" width="100" />
      <el-table-column label="左耳PTA(dB)" prop="leftPta" width="110" align="center">
        <template slot-scope="s"><span :style="ptaColor(s.row.leftPta)">{{ s.row.leftPta }}</span></template>
      </el-table-column>
      <el-table-column label="右耳PTA(dB)" prop="rightPta" width="110" align="center">
        <template slot-scope="s"><span :style="ptaColor(s.row.rightPta)">{{ s.row.rightPta }}</span></template>
      </el-table-column>
      <el-table-column label="听力级别" prop="hearingGrade" width="110" align="center">
        <template slot-scope="s">
          <el-tag :type="gradeTagType(s.row.hearingGrade)">{{ s.row.hearingGrade }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="测试人员" prop="tester" width="100" />
      <el-table-column label="测试机构" prop="hospital" :show-overflow-tooltip="true" />
      <el-table-column label="操作" align="center" width="210">
        <template slot-scope="scope">
          <el-button size="mini" type="text" icon="el-icon-data-analysis" @click="handleChart(scope.row)">图表</el-button>
          <el-button size="mini" type="text" icon="el-icon-edit" @click="handleUpdate(scope.row)" v-hasPermi="['auditory:hearingtest:edit']">编辑</el-button>
          <el-button size="mini" type="text" icon="el-icon-delete" style="color:red" @click="handleDelete(scope.row)" v-hasPermi="['auditory:hearingtest:remove']">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination v-show="total > 0" :total="total" :page.sync="queryParams.pageNum" :limit.sync="queryParams.pageSize" @pagination="getList" />

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="860px" append-to-body>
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

        <!-- 听力阈值录入表格 -->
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

    <!-- 听力图表对话框 -->
    <el-dialog title="纯音听力图" :visible.sync="chartOpen" width="780px" append-to-body>
      <div style="text-align:center;margin-bottom:8px">
        <el-tag>患者：{{ chartData.patientName }}</el-tag>
        <el-tag style="margin-left:8px">测试日期：{{ chartData.testDate }}</el-tag>
        <el-tag :type="gradeTagType(chartData.hearingGrade)" style="margin-left:8px">{{ chartData.hearingGrade }}</el-tag>
        <el-tag style="margin-left:8px">左耳PTA：{{ chartData.leftPta }} dB</el-tag>
        <el-tag style="margin-left:8px">右耳PTA：{{ chartData.rightPta }} dB</el-tag>
      </div>
      <div ref="chartRef" style="width:100%;height:380px"></div>
      <el-table :data="chartTableData" border size="small" style="margin-top:12px">
        <el-table-column label="频率(Hz)" prop="freq" align="center" width="90" />
        <el-table-column label="左耳(dB)" prop="left" align="center" />
        <el-table-column label="右耳(dB)" prop="right" align="center" />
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
    return {
      loading: false,
      showSearch: true,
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
      gradeOptions: ['正常', '轻度', '中度', '中重度', '重度', '极重度'],
      freqRows: [{ label: '左耳(dBHL)', prefix: 'left' }, { label: '右耳(dBHL)', prefix: 'right' }],
      freqList: [250, 500, 1000, 2000, 3000, 4000, 6000, 8000],
      queryParams: { pageNum: 1, pageSize: 10, patientName: '', hearingGrade: '', patientId: null },
      form: { testType: '纯音测听' }
    }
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
      listHearingTest(this.queryParams).then(r => { this.testList = r.rows; this.total = r.total; this.loading = false })
    },
    handleQuery() { this.queryParams.pageNum = 1; this.getList() },
    resetQuery() { this.$refs.queryForm.resetFields(); this.handleQuery() },
    handleSelectionChange(s) { this.ids = s.map(i => i.testId); this.multiple = !s.length },
    reset() {
      this.form = { testType: '纯音测听' }
      if (this.filterPatientId) this.form.patientId = this.filterPatientId
    },
    handleAdd() { this.reset(); this.title = '新增听力测试'; this.open = true },
    handleUpdate(row) {
      getHearingTest(row.testId).then(r => { this.form = { ...r.data }; this.title = '修改听力测试'; this.open = true })
    },
    handleDelete(row) {
      const testIds = row.testId || this.ids
      this.$confirm('确认删除该听力测试记录？', '警告', { type: 'warning' }).then(() => {
        delHearingTest(testIds).then(() => { this.getList(); this.$message.success('删除成功') })
      })
    },
    handleExport() {
      this.$download.excel('/auditory/hearingtest/export', this.queryParams)
    },
    handleChart(row) {
      this.chartData = { ...row }
      this.chartTableData = this.freqList.map(f => ({
        freq: f,
        left: row['left' + f + 'hz'] != null ? row['left' + f + 'hz'] : '--',
        right: row['right' + f + 'hz'] != null ? row['right' + f + 'hz'] : '--'
      }))
      this.chartOpen = true
      this.$nextTick(() => { this.renderChart(row) })
    },
    renderChart(row) {
      if (!this.$refs.chartRef) return
      const chart = echarts.init(this.$refs.chartRef)
      const freqs = ['250', '500', '1000', '2000', '3000', '4000', '6000', '8000']
      const leftData = freqs.map(f => row['left' + f + 'hz'] != null ? row['left' + f + 'hz'] : null)
      const rightData = freqs.map(f => row['right' + f + 'hz'] != null ? row['right' + f + 'hz'] : null)
      chart.setOption({
        title: { text: '纯音听力图（Audiogram）', left: 'center', textStyle: { fontSize: 14 } },
        legend: { bottom: 0, data: ['左耳(X)', '右耳(O)'] },
        xAxis: { type: 'category', data: freqs, name: '频率 (Hz)', nameLocation: 'end' },
        yAxis: { type: 'value', name: '听阈 (dB HL)', inverse: true, min: -10, max: 120, interval: 10 },
        series: [
          { name: '左耳(X)', type: 'line', data: leftData, symbol: 'path://M-5,-5L5,5M5,-5L-5,5', symbolSize: 12, lineStyle: { color: '#5470c6', width: 2 }, itemStyle: { color: '#5470c6' }, connectNulls: false },
          { name: '右耳(O)', type: 'line', data: rightData, symbol: 'circle', symbolSize: 12, lineStyle: { color: '#ee6666', width: 2, type: 'dashed' }, itemStyle: { color: '#ee6666' }, connectNulls: false }
        ],
        tooltip: { trigger: 'axis' },
        grid: { left: '10%', right: '5%', top: '15%', bottom: '15%' }
      })
    },
    submitForm() {
      const fn = this.form.testId ? updateHearingTest : addHearingTest
      fn(this.form).then(() => { this.$message.success(this.form.testId ? '修改成功' : '新增成功'); this.open = false; this.getList() })
    },
    ptaColor(pta) {
      if (pta == null) return ''
      if (pta <= 25) return 'color:#67c23a'
      if (pta <= 40) return 'color:#409eff'
      if (pta <= 55) return 'color:#e6a23c'
      return 'color:#f56c6c;font-weight:bold'
    },
    gradeTagType(grade) {
      const map = { '正常': 'success', '轻度': 'primary', '中度': 'warning', '中重度': 'warning', '重度': 'danger', '极重度': 'danger' }
      return map[grade] || 'info'
    }
  }
}
</script>

