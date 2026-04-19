package com.ruoyi.system.mapper.auditory;

import java.util.List;
import com.ruoyi.system.domain.auditory.AhmPatient;

public interface AhmPatientMapper {
    List<AhmPatient> selectPatientList(AhmPatient patient);
    AhmPatient selectPatientById(Long patientId);
    int insertPatient(AhmPatient patient);
    int updatePatient(AhmPatient patient);
    int deletePatientById(Long patientId);
    int deletePatientByIds(Long[] patientIds);
}

