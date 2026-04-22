package com.xzhk.system.domain.auditory;

/**
 * 听觉健康监测系统 - 首页统计数据
 */
public class AhmDashboardStats {

    /**
     * 患者总数
     */
    private Long patientTotal;
    /**
     * 本月新增患者
     */
    private Long patientThisMonth;
    /**
     * 问卷总数
     */
    private Long questionnaireTotal;
    /**
     * 听力测试总数
     */
    private Long hearingTestTotal;

    /**
     * 听力级别分布：[正常, 轻度, 中度, 中重度, 重度, 极重度]
     */
    private java.util.List<GradeCount> hearingGradeDistribution;

    /**
     * 性别分布：男、女
     */
    private Long maleCount;
    private Long femaleCount;

    /**
     * 近6个月新增患者趋势：月份+数量
     */
    private java.util.List<MonthCount> patientTrend;

    /**
     * 近6个月听力测试趋势
     */
    private java.util.List<MonthCount> testTrend;

    /**
     * 年龄段分布
     */
    private java.util.List<AgeCount> ageDistribution;

    /**
     * 噪声暴露频率统计（Q1-Q6平均分布）
     */
    private java.util.List<NoiseFreqStat> noiseFreqStats;

    public static class GradeCount {
        private String grade;
        private Long count;

        public GradeCount() {
        }

        public GradeCount(String grade, Long count) {
            this.grade = grade;
            this.count = count;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }

        public Long getCount() {
            return count;
        }

        public void setCount(Long count) {
            this.count = count;
        }
    }

    public static class MonthCount {
        private String month;
        private Long count;

        public MonthCount() {
        }

        public MonthCount(String month, Long count) {
            this.month = month;
            this.count = count;
        }

        public String getMonth() {
            return month;
        }

        public void setMonth(String month) {
            this.month = month;
        }

        public Long getCount() {
            return count;
        }

        public void setCount(Long count) {
            this.count = count;
        }
    }

    public static class AgeCount {
        private String ageRange;
        private Long count;

        public AgeCount() {
        }

        public AgeCount(String ageRange, Long count) {
            this.ageRange = ageRange;
            this.count = count;
        }

        public String getAgeRange() {
            return ageRange;
        }

        public void setAgeRange(String ageRange) {
            this.ageRange = ageRange;
        }

        public Long getCount() {
            return count;
        }

        public void setCount(Long count) {
            this.count = count;
        }
    }

    public static class NoiseFreqStat {
        private String label;
        private Double avgScore;

        public NoiseFreqStat() {
        }

        public NoiseFreqStat(String label, Double avgScore) {
            this.label = label;
            this.avgScore = avgScore;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public Double getAvgScore() {
            return avgScore;
        }

        public void setAvgScore(Double avgScore) {
            this.avgScore = avgScore;
        }
    }

    public Long getPatientTotal() {
        return patientTotal;
    }

    public void setPatientTotal(Long patientTotal) {
        this.patientTotal = patientTotal;
    }

    public Long getPatientThisMonth() {
        return patientThisMonth;
    }

    public void setPatientThisMonth(Long patientThisMonth) {
        this.patientThisMonth = patientThisMonth;
    }

    public Long getQuestionnaireTotal() {
        return questionnaireTotal;
    }

    public void setQuestionnaireTotal(Long questionnaireTotal) {
        this.questionnaireTotal = questionnaireTotal;
    }

    public Long getHearingTestTotal() {
        return hearingTestTotal;
    }

    public void setHearingTestTotal(Long hearingTestTotal) {
        this.hearingTestTotal = hearingTestTotal;
    }

    public java.util.List<GradeCount> getHearingGradeDistribution() {
        return hearingGradeDistribution;
    }

    public void setHearingGradeDistribution(java.util.List<GradeCount> v) {
        this.hearingGradeDistribution = v;
    }

    public Long getMaleCount() {
        return maleCount;
    }

    public void setMaleCount(Long maleCount) {
        this.maleCount = maleCount;
    }

    public Long getFemaleCount() {
        return femaleCount;
    }

    public void setFemaleCount(Long femaleCount) {
        this.femaleCount = femaleCount;
    }

    public java.util.List<MonthCount> getPatientTrend() {
        return patientTrend;
    }

    public void setPatientTrend(java.util.List<MonthCount> v) {
        this.patientTrend = v;
    }

    public java.util.List<MonthCount> getTestTrend() {
        return testTrend;
    }

    public void setTestTrend(java.util.List<MonthCount> v) {
        this.testTrend = v;
    }

    public java.util.List<AgeCount> getAgeDistribution() {
        return ageDistribution;
    }

    public void setAgeDistribution(java.util.List<AgeCount> v) {
        this.ageDistribution = v;
    }

    public java.util.List<NoiseFreqStat> getNoiseFreqStats() {
        return noiseFreqStats;
    }

    public void setNoiseFreqStats(java.util.List<NoiseFreqStat> v) {
        this.noiseFreqStats = v;
    }
}

