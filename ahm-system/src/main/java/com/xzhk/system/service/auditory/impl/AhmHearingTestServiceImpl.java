package com.xzhk.system.service.auditory.impl;

import com.xzhk.common.utils.DateUtils;
import com.xzhk.system.domain.auditory.AhmHearingTest;
import com.xzhk.system.mapper.auditory.AhmHearingTestMapper;
import com.xzhk.system.service.auditory.IAhmHearingTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AhmHearingTestServiceImpl implements IAhmHearingTestService {

    @Autowired
    private AhmHearingTestMapper hearingTestMapper;

    @Override
    public List<AhmHearingTest> selectHearingTestList(AhmHearingTest hearingTest) {
        return hearingTestMapper.selectHearingTestList(hearingTest);
    }

    @Override
    public AhmHearingTest selectHearingTestById(Long testId) {
        return hearingTestMapper.selectHearingTestById(testId);
    }

    @Override
    public List<AhmHearingTest> selectHearingTestByPatientId(Long patientId) {
        return hearingTestMapper.selectHearingTestByPatientId(patientId);
    }

    @Override
    public int insertHearingTest(AhmHearingTest hearingTest) {
        hearingTest.setCreateTime(DateUtils.getNowDate());
        // 自动计算PTA（500+1000+2000+4000的平均值）
        calculatePta(hearingTest);
        // 自动评级
        hearingTest.setHearingGrade(gradeHearing(hearingTest.getLeftPta(), hearingTest.getRightPta()));
        return hearingTestMapper.insertHearingTest(hearingTest);
    }

    @Override
    public int updateHearingTest(AhmHearingTest hearingTest) {
        hearingTest.setUpdateTime(DateUtils.getNowDate());
        calculatePta(hearingTest);
        hearingTest.setHearingGrade(gradeHearing(hearingTest.getLeftPta(), hearingTest.getRightPta()));
        return hearingTestMapper.updateHearingTest(hearingTest);
    }

    @Override
    public int deleteHearingTestByIds(Long[] testIds) {
        return hearingTestMapper.deleteHearingTestByIds(testIds);
    }

    @Override
    public int deleteHearingTestById(Long testId) {
        return hearingTestMapper.deleteHearingTestById(testId);
    }

    /**
     * 计算言语频率平均听阈 PTA = (500Hz + 1000Hz + 2000Hz + 4000Hz) / 4
     */
    private void calculatePta(AhmHearingTest t) {
        t.setLeftPta(calcAvg(t.getLeft500hz(), t.getLeft1000hz(), t.getLeft2000hz(), t.getLeft4000hz()));
        t.setRightPta(calcAvg(t.getRight500hz(), t.getRight1000hz(), t.getRight2000hz(), t.getRight4000hz()));
    }

    private BigDecimal calcAvg(BigDecimal v1, BigDecimal v2, BigDecimal v3, BigDecimal v4) {
        int count = 0;
        BigDecimal sum = BigDecimal.ZERO;
        if (v1 != null) {
            sum = sum.add(v1);
            count++;
        }
        if (v2 != null) {
            sum = sum.add(v2);
            count++;
        }
        if (v3 != null) {
            sum = sum.add(v3);
            count++;
        }
        if (v4 != null) {
            sum = sum.add(v4);
            count++;
        }
        if (count == 0) return null;
        return sum.divide(BigDecimal.valueOf(count), 1, java.math.RoundingMode.HALF_UP);
    }

    /**
     * 根据较差耳PTA进行WHO听力分级
     */
    private String gradeHearing(BigDecimal leftPta, BigDecimal rightPta) {
        if (leftPta == null && rightPta == null) return null;
        BigDecimal worse = leftPta == null ? rightPta :
                rightPta == null ? leftPta :
                        leftPta.compareTo(rightPta) >= 0 ? leftPta : rightPta;
        double db = worse.doubleValue();
        if (db <= 25) return "正常";
        if (db <= 40) return "轻度";
        if (db <= 55) return "中度";
        if (db <= 70) return "中重度";
        if (db <= 90) return "重度";
        return "极重度";
    }
}

