package com.ruoyi.system.service.auditory;

import java.util.List;
import com.ruoyi.system.domain.auditory.AhmPatient;

public interface IAhmPatientService {
    List<AhmPatient> selectPatientList(AhmPatient patient);
    AhmPatient selectPatientById(Long patientId);
    int insertPatient(AhmPatient patient);
    int updatePatient(AhmPatient patient);
    int deletePatientByIds(Long[] patientIds);
    int deletePatientById(Long patientId);
}

