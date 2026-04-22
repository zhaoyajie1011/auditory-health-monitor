package com.xzhk.system.mapper.auditory;

import com.xzhk.system.domain.auditory.AhmPatient;

import java.util.List;

public interface AhmPatientMapper {
    List<AhmPatient> selectPatientList(AhmPatient patient);

    AhmPatient selectPatientById(Long patientId);

    int insertPatient(AhmPatient patient);

    int updatePatient(AhmPatient patient);

    int deletePatientById(Long patientId);

    int deletePatientByIds(Long[] patientIds);
}

