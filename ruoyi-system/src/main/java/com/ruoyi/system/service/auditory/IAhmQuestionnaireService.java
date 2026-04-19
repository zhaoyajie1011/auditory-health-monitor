package com.ruoyi.system.service.auditory;

import java.util.List;
import com.ruoyi.system.domain.auditory.AhmQuestionnaire;

public interface IAhmQuestionnaireService {
    List<AhmQuestionnaire> selectQuestionnaireList(AhmQuestionnaire questionnaire);
    AhmQuestionnaire selectQuestionnaireById(Long qId);
    List<AhmQuestionnaire> selectQuestionnaireByPatientId(Long patientId);
    int insertQuestionnaire(AhmQuestionnaire questionnaire);
    int updateQuestionnaire(AhmQuestionnaire questionnaire);
    int deleteQuestionnaireByIds(Long[] qIds);
    int deleteQuestionnaireById(Long qId);
}

