package com.xzhk.system.service.auditory.impl;

import com.xzhk.common.utils.DateUtils;
import com.xzhk.system.domain.auditory.AhmPatient;
import com.xzhk.system.mapper.auditory.AhmPatientMapper;
import com.xzhk.system.service.auditory.IAhmPatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AhmPatientServiceImpl implements IAhmPatientService {

    @Autowired
    private AhmPatientMapper patientMapper;

    @Override
    public List<AhmPatient> selectPatientList(AhmPatient patient) {
        return patientMapper.selectPatientList(patient);
    }

    @Override
    public AhmPatient selectPatientById(Long patientId) {
        return patientMapper.selectPatientById(patientId);
    }

    @Override
    public int insertPatient(AhmPatient patient) {
        patient.setCreateTime(DateUtils.getNowDate());
        return patientMapper.insertPatient(patient);
    }

    @Override
    public int updatePatient(AhmPatient patient) {
        patient.setUpdateTime(DateUtils.getNowDate());
        return patientMapper.updatePatient(patient);
    }

    @Override
    public int deletePatientByIds(Long[] patientIds) {
        return patientMapper.deletePatientByIds(patientIds);
    }

    @Override
    public int deletePatientById(Long patientId) {
        return patientMapper.deletePatientById(patientId);
    }
}

