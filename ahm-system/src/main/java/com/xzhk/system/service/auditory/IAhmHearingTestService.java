package com.xzhk.system.service.auditory;

import com.xzhk.system.domain.auditory.AhmHearingTest;

import java.util.List;

public interface IAhmHearingTestService {
    List<AhmHearingTest> selectHearingTestList(AhmHearingTest hearingTest);

    AhmHearingTest selectHearingTestById(Long testId);

    List<AhmHearingTest> selectHearingTestByPatientId(Long patientId);

    int insertHearingTest(AhmHearingTest hearingTest);

    int updateHearingTest(AhmHearingTest hearingTest);

    int deleteHearingTestByIds(Long[] testIds);

    int deleteHearingTestById(Long testId);
}

