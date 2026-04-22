package com.xzhk.system.mapper.auditory;

import com.xzhk.system.domain.auditory.AhmQuestionnaire;

import java.util.List;

public interface AhmQuestionnaireMapper {
    List<AhmQuestionnaire> selectQuestionnaireList(AhmQuestionnaire questionnaire);

    AhmQuestionnaire selectQuestionnaireById(Long qId);

    List<AhmQuestionnaire> selectQuestionnaireByPatientId(Long patientId);

    int insertQuestionnaire(AhmQuestionnaire questionnaire);

    int updateQuestionnaire(AhmQuestionnaire questionnaire);

    int deleteQuestionnaireById(Long qId);

    int deleteQuestionnaireByIds(Long[] qIds);
}

