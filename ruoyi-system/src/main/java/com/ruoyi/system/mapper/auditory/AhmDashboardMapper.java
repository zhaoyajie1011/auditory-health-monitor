package com.ruoyi.system.mapper.auditory;

import com.ruoyi.system.domain.auditory.AhmDashboardStats;
import java.util.List;

/**
 * 首页统计 Mapper
 */
public interface AhmDashboardMapper {

    Long countPatientTotal();

    Long countPatientThisMonth();

    Long countQuestionnaireTotal();

    Long countHearingTestTotal();

    List<AhmDashboardStats.GradeCount> selectHearingGradeDistribution();

    Long countMale();

    Long countFemale();

    List<AhmDashboardStats.MonthCount> selectPatientTrend();

    List<AhmDashboardStats.MonthCount> selectTestTrend();

    List<AhmDashboardStats.AgeCount> selectAgeDistribution();

    List<AhmDashboardStats.NoiseFreqStat> selectNoiseFreqStats();
}

