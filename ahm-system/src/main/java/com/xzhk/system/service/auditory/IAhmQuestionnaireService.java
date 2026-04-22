package com.xzhk.system.service.auditory;

import com.xzhk.system.domain.auditory.AhmQuestionnaire;

import java.util.List;

public interface IAhmQuestionnaireService {
    List<AhmQuestionnaire> selectQuestionnaireList(AhmQuestionnaire questionnaire);

    AhmQuestionnaire selectQuestionnaireById(Long qId);

    List<AhmQuestionnaire> selectQuestionnaireByPatientId(Long patientId);

    int insertQuestionnaire(AhmQuestionnaire questionnaire);

    int updateQuestionnaire(AhmQuestionnaire questionnaire);

    int deleteQuestionnaireByIds(Long[] qIds);

    int deleteQuestionnaireById(Long qId);
}

