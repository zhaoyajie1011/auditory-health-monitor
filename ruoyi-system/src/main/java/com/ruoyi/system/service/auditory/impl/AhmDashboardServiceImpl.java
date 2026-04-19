package com.ruoyi.system.service.auditory.impl;

import com.ruoyi.system.domain.auditory.AhmDashboardStats;
import com.ruoyi.system.mapper.auditory.AhmDashboardMapper;
import com.ruoyi.system.service.auditory.IAhmDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AhmDashboardServiceImpl implements IAhmDashboardService {

    @Autowired
    private AhmDashboardMapper dashboardMapper;

    @Override
    public AhmDashboardStats getDashboardStats() {
        AhmDashboardStats stats = new AhmDashboardStats();
        stats.setPatientTotal(dashboardMapper.countPatientTotal());
        stats.setPatientThisMonth(dashboardMapper.countPatientThisMonth());
        stats.setQuestionnaireTotal(dashboardMapper.countQuestionnaireTotal());
        stats.setHearingTestTotal(dashboardMapper.countHearingTestTotal());
        stats.setHearingGradeDistribution(dashboardMapper.selectHearingGradeDistribution());
        stats.setMaleCount(dashboardMapper.countMale());
        stats.setFemaleCount(dashboardMapper.countFemale());
        stats.setPatientTrend(dashboardMapper.selectPatientTrend());
        stats.setTestTrend(dashboardMapper.selectTestTrend());
        stats.setAgeDistribution(dashboardMapper.selectAgeDistribution());
        stats.setNoiseFreqStats(dashboardMapper.selectNoiseFreqStats());
        return stats;
    }
}

