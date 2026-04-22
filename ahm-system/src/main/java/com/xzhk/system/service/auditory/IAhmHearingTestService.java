package com.xzhk.system.service.auditory;

import java.util.List;
import com.xzhk.system.domain.auditory.AhmHearingTest;

public interface IAhmHearingTestService {
    List<AhmHearingTest> selectHearingTestList(AhmHearingTest hearingTest);
    AhmHearingTest selectHearingTestById(Long testId);
    List<AhmHearingTest> selectHearingTestByPatientId(Long patientId);
    int insertHearingTest(AhmHearingTest hearingTest);
    int updateHearingTest(AhmHearingTest hearingTest);
    int deleteHearingTestByIds(Long[] testIds);
    int deleteHearingTestById(Long testId);
}

