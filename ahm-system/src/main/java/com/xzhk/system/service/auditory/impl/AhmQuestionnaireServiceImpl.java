package com.xzhk.system.service.auditory.impl;

import com.xzhk.common.utils.DateUtils;
import com.xzhk.system.domain.auditory.AhmQuestionnaire;
import com.xzhk.system.mapper.auditory.AhmQuestionnaireMapper;
import com.xzhk.system.service.auditory.IAhmQuestionnaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AhmQuestionnaireServiceImpl implements IAhmQuestionnaireService {

    @Autowired
    private AhmQuestionnaireMapper questionnaireMapper;

    @Override
    public List<AhmQuestionnaire> selectQuestionnaireList(AhmQuestionnaire questionnaire) {
        return questionnaireMapper.selectQuestionnaireList(questionnaire);
    }

    @Override
    public AhmQuestionnaire selectQuestionnaireById(Long qId) {
        return questionnaireMapper.selectQuestionnaireById(qId);
    }

    @Override
    public List<AhmQuestionnaire> selectQuestionnaireByPatientId(Long patientId) {
        return questionnaireMapper.selectQuestionnaireByPatientId(patientId);
    }

    @Override
    public int insertQuestionnaire(AhmQuestionnaire questionnaire) {
        questionnaire.setCreateTime(DateUtils.getNowDate());
        return questionnaireMapper.insertQuestionnaire(questionnaire);
    }

    @Override
    public int updateQuestionnaire(AhmQuestionnaire questionnaire) {
        questionnaire.setUpdateTime(DateUtils.getNowDate());
        return questionnaireMapper.updateQuestionnaire(questionnaire);
    }

    @Override
    public int deleteQuestionnaireByIds(Long[] qIds) {
        return questionnaireMapper.deleteQuestionnaireByIds(qIds);
    }

    @Override
    public int deleteQuestionnaireById(Long qId) {
        return questionnaireMapper.deleteQuestionnaireById(qId);
    }
}

