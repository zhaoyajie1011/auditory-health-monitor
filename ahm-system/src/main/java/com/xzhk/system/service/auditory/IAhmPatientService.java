package com.xzhk.system.service.auditory;

import com.xzhk.system.domain.auditory.AhmPatient;

import java.util.List;

public interface IAhmPatientService {
    List<AhmPatient> selectPatientList(AhmPatient patient);

    AhmPatient selectPatientById(Long patientId);

    int insertPatient(AhmPatient patient);

    int updatePatient(AhmPatient patient);

    int deletePatientByIds(Long[] patientIds);

    int deletePatientById(Long patientId);
}

