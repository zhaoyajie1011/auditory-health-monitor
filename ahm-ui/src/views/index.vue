<template>
  <div class="dashboard-container">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="6">
        <div class="stat-card stat-blue" @click="$router.push('/auditory/patient')">
          <div class="stat-icon"><i class="el-icon-user"></i></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.patientTotal || 0 }}</div>
            <div class="stat-label">患者总数</div>
          </div>
          <div class="stat-sub">本月新增 <b>{{ stats.patientThisMonth || 0 }}</b></div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card stat-green" @click="$router.push('/auditory/questionnaire')">
          <div class="stat-icon"><i class="el-icon-document"></i></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.questionnaireTotal || 0 }}</div>
            <div class="stat-label">问卷总数</div>
          </div>
          <div class="stat-sub">噪声暴露评估</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card stat-orange" @click="$router.push('/auditory/hearingtest')">
          <div class="stat-icon"><i class="el-icon-data-line"></i></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.hearingTestTotal || 0 }}</div>
            <div class="stat-label">听力测试总数</div>
          </div>
          <div class="stat-sub">纯音测听记录</div>
        </div>
      </el-col>
      <el-col :xs="12" :sm="6">
        <div class="stat-card stat-purple">
          <div class="stat-icon"><i class="el-icon-male"></i></div>
          <div class="stat-info">
            <div class="stat-num">{{ stats.maleCount || 0 }} / {{ stats.femaleCount || 0 }}</div>
            <div class="stat-label">男 / 女</div>
          </div>
          <div class="stat-sub">性别分布</div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表第一行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :sm="24" :md="14">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">近6个月趋势</div>
          <div ref="trendChart" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :sm="24" :md="10">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">听力级别分布</div>
          <div ref="gradeChart" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表第二行 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :sm="24" :md="8">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">性别分布</div>
          <div ref="genderChart" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :sm="24" :md="8">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">年龄段分布</div>
          <div ref="ageChart" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :sm="24" :md="8">
        <el-card shadow="hover" class="chart-card">
          <div slot="header">噪声暴露症状评分(Q1-Q6)</div>
          <div ref="noiseChart" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import { getDashboardStats } from '@/api/auditory/dashboard'

export default {
  name: 'Index',
  data() {
    return {
      stats: {},
      charts: {}
    }
  },
  mounted() {
    this.loadStats()
    window.addEventListener('resize', this.resizeCharts)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts)
    Object.values(this.charts).forEach(c => c && c.dispose())
  },
  methods: {
    async loadStats() {
      try {
        const res = await getDashboardStats()
        this.stats = res.data || {}
        this.$nextTick(() => {
          this.initTrendChart()
          this.initGradeChart()
          this.initGenderChart()
          this.initAgeChart()
          this.initNoiseChart()
        })
      } catch (e) {
        // 无数据时用空数据渲染
        this.$nextTick(() => {
          this.initTrendChart()
          this.initGradeChart()
          this.initGenderChart()
          this.initAgeChart()
          this.initNoiseChart()
        })
      }
    },
    initTrendChart() {
      const chart = echarts.init(this.$refs.trendChart)
      this.charts.trend = chart
      const patientTrend = this.stats.patientTrend || []
      const testTrend = this.stats.testTrend || []
      // 合并月份
      const months = [...new Set([...patientTrend.map(i => i.month), ...testTrend.map(i => i.month)])].sort()
      const pMap = Object.fromEntries(patientTrend.map(i => [i.month, i.count]))
      const tMap = Object.fromEntries(testTrend.map(i => [i.month, i.count]))
      chart.setOption({
        tooltip: { trigger: 'axis' },
        legend: { data: ['新增患者', '听力测试'] },
        grid: { left: 40, right: 20, top: 40, bottom: 30 },
        xAxis: { type: 'category', data: months, axisLabel: { fontSize: 11 } },
        yAxis: { type: 'value', minInterval: 1 },
        series: [
          { name: '新增患者', type: 'line', smooth: true, data: months.map(m => pMap[m] || 0),
            itemStyle: { color: '#409EFF' }, areaStyle: { opacity: 0.1 } },
          { name: '听力测试', type: 'line', smooth: true, data: months.map(m => tMap[m] || 0),
            itemStyle: { color: '#E6A23C' }, areaStyle: { opacity: 0.1 } }
        ]
      })
    },
    initGradeChart() {
      const chart = echarts.init(this.$refs.gradeChart)
      this.charts.grade = chart
      const data = this.stats.hearingGradeDistribution || []
      const colorMap = { '正常': '#67C23A', '轻度': '#409EFF', '中度': '#E6A23C', '中重度': '#F56C6C', '重度': '#9B59B6', '极重度': '#2C3E50' }
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 60, right: 20, top: 20, bottom: 30 },
        xAxis: { type: 'value', minInterval: 1 },
        yAxis: { type: 'category', data: data.map(d => d.grade) },
        series: [{
          type: 'bar',
          data: data.map(d => ({ value: d.count, itemStyle: { color: colorMap[d.grade] || '#409EFF' } })),
          label: { show: true, position: 'right' }
        }]
      })
    },
    initGenderChart() {
      const chart = echarts.init(this.$refs.genderChart)
      this.charts.gender = chart
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { bottom: 0 },
        series: [{
          type: 'pie',
          radius: ['40%', '65%'],
          center: ['50%', '45%'],
          data: [
            { name: '男', value: this.stats.maleCount || 0, itemStyle: { color: '#409EFF' } },
            { name: '女', value: this.stats.femaleCount || 0, itemStyle: { color: '#F56C6C' } }
          ],
          label: { formatter: '{b}\n{c}人' }
        }]
      })
    },
    initAgeChart() {
      const chart = echarts.init(this.$refs.ageChart)
      this.charts.age = chart
      const data = this.stats.ageDistribution || []
      chart.setOption({
        tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
        grid: { left: 55, right: 20, top: 20, bottom: 30 },
        xAxis: { type: 'value', minInterval: 1 },
        yAxis: { type: 'category', data: data.map(d => d.ageRange) },
        series: [{
          type: 'bar', barMaxWidth: 24,
          data: data.map(d => d.count),
          itemStyle: { color: '#67C23A' },
          label: { show: true, position: 'right' }
        }]
      })
    },
    initNoiseChart() {
      const chart = echarts.init(this.$refs.noiseChart)
      this.charts.noise = chart
      const data = this.stats.noiseFreqStats || []
      chart.setOption({
        tooltip: {},
        radar: {
          indicator: data.map(d => ({ name: d.label, max: 4 })),
          radius: '65%',
          center: ['50%', '52%']
        },
        series: [{
          type: 'radar',
          data: [{
            value: data.map(d => +(d.avgScore || 0).toFixed(2)),
            name: '平均评分',
            areaStyle: { opacity: 0.3 },
            itemStyle: { color: '#E6A23C' }
          }]
        }]
      })
    },
    resizeCharts() {
      Object.values(this.charts).forEach(c => c && c.resize())
    }
  }
}
</script>

<style scoped lang="scss">
.dashboard-container {
  padding: 16px;
  background: #f0f2f5;
  min-height: calc(100vh - 84px);
}

.stat-row {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 8px;
  padding: 20px 16px 12px;
  color: #fff;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  margin-bottom: 8px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;

  .stat-icon {
    font-size: 40px;
    opacity: 0.85;
    margin-right: 14px;
  }
  .stat-info {
    flex: 1;
    .stat-num { font-size: 28px; font-weight: bold; line-height: 1.2; }
    .stat-label { font-size: 13px; opacity: 0.9; margin-top: 2px; }
  }
  .stat-sub {
    width: 100%;
    font-size: 12px;
    opacity: 0.8;
    margin-top: 8px;
    padding-top: 8px;
    border-top: 1px solid rgba(255,255,255,0.25);
  }

  &.stat-blue   { background: linear-gradient(135deg, #409EFF, #64b5f6); }
  &.stat-green  { background: linear-gradient(135deg, #67C23A, #81c784); }
  &.stat-orange { background: linear-gradient(135deg, #E6A23C, #ffb74d); }
  &.stat-purple { background: linear-gradient(135deg, #9B59B6, #ba68c8); cursor: default; }

  &:hover:not(.stat-purple) { opacity: 0.92; transform: translateY(-2px); transition: all .2s; }
}

.chart-row {
  margin-bottom: 16px;
}

.chart-card {
  border-radius: 8px;
  margin-bottom: 8px;
  .chart-box {
    height: 260px;
    width: 100%;
  }
}
</style>
