package com.ruoyi.system.mapper.auditory;

import java.util.List;
import com.ruoyi.system.domain.auditory.AhmHearingTest;

public interface AhmHearingTestMapper {
    List<AhmHearingTest> selectHearingTestList(AhmHearingTest hearingTest);
    AhmHearingTest selectHearingTestById(Long testId);
    List<AhmHearingTest> selectHearingTestByPatientId(Long patientId);
    int insertHearingTest(AhmHearingTest hearingTest);
    int updateHearingTest(AhmHearingTest hearingTest);
    int deleteHearingTestById(Long testId);
    int deleteHearingTestByIds(Long[] testIds);
}

