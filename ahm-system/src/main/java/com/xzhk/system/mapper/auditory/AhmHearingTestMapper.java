package com.xzhk.system.mapper.auditory;

import com.xzhk.system.domain.auditory.AhmHearingTest;

import java.util.List;

public interface AhmHearingTestMapper {
    List<AhmHearingTest> selectHearingTestList(AhmHearingTest hearingTest);

    AhmHearingTest selectHearingTestById(Long testId);

    List<AhmHearingTest> selectHearingTestByPatientId(Long patientId);

    int insertHearingTest(AhmHearingTest hearingTest);

    int updateHearingTest(AhmHearingTest hearingTest);

    int deleteHearingTestById(Long testId);

    int deleteHearingTestByIds(Long[] testIds);
}

