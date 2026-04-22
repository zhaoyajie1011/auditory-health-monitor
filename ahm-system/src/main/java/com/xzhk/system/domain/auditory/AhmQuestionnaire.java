package com.xzhk.system.domain.auditory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xzhk.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 噪声暴露调查问卷
 */
public class AhmQuestionnaire extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long qId;
    private Long patientId;
    /**
     * 患者姓名（关联查询）
     */
    private String patientName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date surveyDate;

    // ===== 既往调研 =====
    private String familyHearingLoss;
    private String chronicDiseases;
    private String traumaHistory;
    private String earHistory;
    private String earHistoryDetail;
    private String ototoxicDrugs;
    private String chemicalExposure;
    private String longTermMedication;
    private String medicationDetail;
    private String smoking;
    private Integer smokingAmount;
    private String alcohol;

    // ===== 噪声接触调研 Q1-Q6 =====
    private String noiseQ1Firearm;
    private String noiseQ2Occupational;
    private String noiseQ3Daily;
    private String noiseQ4Tinnitus;
    private String noiseQ5HearingLoss;
    private String noiseQ6EarPain;

    // Q7
    private String noiseQ7MachineFreq;
    private String noiseQ7MachineDuration;
    private String noiseQ7MachineProtection;
    // Q8
    private String noiseQ8VehicleFreq;
    private String noiseQ8VehicleDuration;
    private String noiseQ8VehicleProtection;
    // Q9
    private String noiseQ9EventFreq;
    private String noiseQ9EventDuration;
    private String noiseQ9EventProtection;
    // Q10
    private String noiseQ10MotoFreq;
    private String noiseQ10MotoDuration;
    private String noiseQ10MotoProtection;
    // Q11
    private String noiseQ11PlaneFreq;
    private String noiseQ11PlaneDuration;
    private String noiseQ11PlaneProtection;
    // Q12
    private String noiseQ12ShootFreq;
    private Integer noiseQ12RifleRounds;
    private Integer noiseQ12PistolRounds;
    private String noiseQ12ShootProtection;
    // Q13
    private String noiseQ13InstrumentFreq;
    private String noiseQ13InstrumentType;
    private String noiseQ13InstrumentDuration;
    private String noiseQ13InstrumentProtection;
    // Q14
    private String noiseQ14MusicFreq;
    private String noiseQ14HeadphoneType;
    private String noiseQ14MusicDuration;
    // Q15
    private String noiseQ15SpeakerFreq;
    private String noiseQ15SpeakerDuration;
    // Q16
    private String noiseQ16SummerNoise;
    private String noiseQ16SummerDesc;
    private BigDecimal noiseQ16SummerHours;
    private String noiseQ16SummerProtection;
    // Q17
    private String noiseQ17_3yrNoise;
    private String noiseQ17_3yrDesc;
    private BigDecimal noiseQ17_3yrHours;
    private String noiseQ17_3yrProtection;

    private String delFlag;

    // Getters and Setters
    public Long getQId() {
        return qId;
    }

    public void setQId(Long qId) {
        this.qId = qId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Date getSurveyDate() {
        return surveyDate;
    }

    public void setSurveyDate(Date surveyDate) {
        this.surveyDate = surveyDate;
    }

    public String getFamilyHearingLoss() {
        return familyHearingLoss;
    }

    public void setFamilyHearingLoss(String familyHearingLoss) {
        this.familyHearingLoss = familyHearingLoss;
    }

    public String getChronicDiseases() {
        return chronicDiseases;
    }

    public void setChronicDiseases(String chronicDiseases) {
        this.chronicDiseases = chronicDiseases;
    }

    public String getTraumaHistory() {
        return traumaHistory;
    }

    public void setTraumaHistory(String traumaHistory) {
        this.traumaHistory = traumaHistory;
    }

    public String getEarHistory() {
        return earHistory;
    }

    public void setEarHistory(String earHistory) {
        this.earHistory = earHistory;
    }

    public String getEarHistoryDetail() {
        return earHistoryDetail;
    }

    public void setEarHistoryDetail(String earHistoryDetail) {
        this.earHistoryDetail = earHistoryDetail;
    }

    public String getOtotoxicDrugs() {
        return ototoxicDrugs;
    }

    public void setOtotoxicDrugs(String ototoxicDrugs) {
        this.ototoxicDrugs = ototoxicDrugs;
    }

    public String getChemicalExposure() {
        return chemicalExposure;
    }

    public void setChemicalExposure(String chemicalExposure) {
        this.chemicalExposure = chemicalExposure;
    }

    public String getLongTermMedication() {
        return longTermMedication;
    }

    public void setLongTermMedication(String longTermMedication) {
        this.longTermMedication = longTermMedication;
    }

    public String getMedicationDetail() {
        return medicationDetail;
    }

    public void setMedicationDetail(String medicationDetail) {
        this.medicationDetail = medicationDetail;
    }

    public String getSmoking() {
        return smoking;
    }

    public void setSmoking(String smoking) {
        this.smoking = smoking;
    }

    public Integer getSmokingAmount() {
        return smokingAmount;
    }

    public void setSmokingAmount(Integer smokingAmount) {
        this.smokingAmount = smokingAmount;
    }

    public String getAlcohol() {
        return alcohol;
    }

    public void setAlcohol(String alcohol) {
        this.alcohol = alcohol;
    }

    public String getNoiseQ1Firearm() {
        return noiseQ1Firearm;
    }

    public void setNoiseQ1Firearm(String v) {
        this.noiseQ1Firearm = v;
    }

    public String getNoiseQ2Occupational() {
        return noiseQ2Occupational;
    }

    public void setNoiseQ2Occupational(String v) {
        this.noiseQ2Occupational = v;
    }

    public String getNoiseQ3Daily() {
        return noiseQ3Daily;
    }

    public void setNoiseQ3Daily(String v) {
        this.noiseQ3Daily = v;
    }

    public String getNoiseQ4Tinnitus() {
        return noiseQ4Tinnitus;
    }

    public void setNoiseQ4Tinnitus(String v) {
        this.noiseQ4Tinnitus = v;
    }

    public String getNoiseQ5HearingLoss() {
        return noiseQ5HearingLoss;
    }

    public void setNoiseQ5HearingLoss(String v) {
        this.noiseQ5HearingLoss = v;
    }

    public String getNoiseQ6EarPain() {
        return noiseQ6EarPain;
    }

    public void setNoiseQ6EarPain(String v) {
        this.noiseQ6EarPain = v;
    }

    public String getNoiseQ7MachineFreq() {
        return noiseQ7MachineFreq;
    }

    public void setNoiseQ7MachineFreq(String v) {
        this.noiseQ7MachineFreq = v;
    }

    public String getNoiseQ7MachineDuration() {
        return noiseQ7MachineDuration;
    }

    public void setNoiseQ7MachineDuration(String v) {
        this.noiseQ7MachineDuration = v;
    }

    public String getNoiseQ7MachineProtection() {
        return noiseQ7MachineProtection;
    }

    public void setNoiseQ7MachineProtection(String v) {
        this.noiseQ7MachineProtection = v;
    }

    public String getNoiseQ8VehicleFreq() {
        return noiseQ8VehicleFreq;
    }

    public void setNoiseQ8VehicleFreq(String v) {
        this.noiseQ8VehicleFreq = v;
    }

    public String getNoiseQ8VehicleDuration() {
        return noiseQ8VehicleDuration;
    }

    public void setNoiseQ8VehicleDuration(String v) {
        this.noiseQ8VehicleDuration = v;
    }

    public String getNoiseQ8VehicleProtection() {
        return noiseQ8VehicleProtection;
    }

    public void setNoiseQ8VehicleProtection(String v) {
        this.noiseQ8VehicleProtection = v;
    }

    public String getNoiseQ9EventFreq() {
        return noiseQ9EventFreq;
    }

    public void setNoiseQ9EventFreq(String v) {
        this.noiseQ9EventFreq = v;
    }

    public String getNoiseQ9EventDuration() {
        return noiseQ9EventDuration;
    }

    public void setNoiseQ9EventDuration(String v) {
        this.noiseQ9EventDuration = v;
    }

    public String getNoiseQ9EventProtection() {
        return noiseQ9EventProtection;
    }

    public void setNoiseQ9EventProtection(String v) {
        this.noiseQ9EventProtection = v;
    }

    public String getNoiseQ10MotoFreq() {
        return noiseQ10MotoFreq;
    }

    public void setNoiseQ10MotoFreq(String v) {
        this.noiseQ10MotoFreq = v;
    }

    public String getNoiseQ10MotoDuration() {
        return noiseQ10MotoDuration;
    }

    public void setNoiseQ10MotoDuration(String v) {
        this.noiseQ10MotoDuration = v;
    }

    public String getNoiseQ10MotoProtection() {
        return noiseQ10MotoProtection;
    }

    public void setNoiseQ10MotoProtection(String v) {
        this.noiseQ10MotoProtection = v;
    }

    public String getNoiseQ11PlaneFreq() {
        return noiseQ11PlaneFreq;
    }

    public void setNoiseQ11PlaneFreq(String v) {
        this.noiseQ11PlaneFreq = v;
    }

    public String getNoiseQ11PlaneDuration() {
        return noiseQ11PlaneDuration;
    }

    public void setNoiseQ11PlaneDuration(String v) {
        this.noiseQ11PlaneDuration = v;
    }

    public String getNoiseQ11PlaneProtection() {
        return noiseQ11PlaneProtection;
    }

    public void setNoiseQ11PlaneProtection(String v) {
        this.noiseQ11PlaneProtection = v;
    }

    public String getNoiseQ12ShootFreq() {
        return noiseQ12ShootFreq;
    }

    public void setNoiseQ12ShootFreq(String v) {
        this.noiseQ12ShootFreq = v;
    }

    public Integer getNoiseQ12RifleRounds() {
        return noiseQ12RifleRounds;
    }

    public void setNoiseQ12RifleRounds(Integer v) {
        this.noiseQ12RifleRounds = v;
    }

    public Integer getNoiseQ12PistolRounds() {
        return noiseQ12PistolRounds;
    }

    public void setNoiseQ12PistolRounds(Integer v) {
        this.noiseQ12PistolRounds = v;
    }

    public String getNoiseQ12ShootProtection() {
        return noiseQ12ShootProtection;
    }

    public void setNoiseQ12ShootProtection(String v) {
        this.noiseQ12ShootProtection = v;
    }

    public String getNoiseQ13InstrumentFreq() {
        return noiseQ13InstrumentFreq;
    }

    public void setNoiseQ13InstrumentFreq(String v) {
        this.noiseQ13InstrumentFreq = v;
    }

    public String getNoiseQ13InstrumentType() {
        return noiseQ13InstrumentType;
    }

    public void setNoiseQ13InstrumentType(String v) {
        this.noiseQ13InstrumentType = v;
    }

    public String getNoiseQ13InstrumentDuration() {
        return noiseQ13InstrumentDuration;
    }

    public void setNoiseQ13InstrumentDuration(String v) {
        this.noiseQ13InstrumentDuration = v;
    }

    public String getNoiseQ13InstrumentProtection() {
        return noiseQ13InstrumentProtection;
    }

    public void setNoiseQ13InstrumentProtection(String v) {
        this.noiseQ13InstrumentProtection = v;
    }

    public String getNoiseQ14MusicFreq() {
        return noiseQ14MusicFreq;
    }

    public void setNoiseQ14MusicFreq(String v) {
        this.noiseQ14MusicFreq = v;
    }

    public String getNoiseQ14HeadphoneType() {
        return noiseQ14HeadphoneType;
    }

    public void setNoiseQ14HeadphoneType(String v) {
        this.noiseQ14HeadphoneType = v;
    }

    public String getNoiseQ14MusicDuration() {
        return noiseQ14MusicDuration;
    }

    public void setNoiseQ14MusicDuration(String v) {
        this.noiseQ14MusicDuration = v;
    }

    public String getNoiseQ15SpeakerFreq() {
        return noiseQ15SpeakerFreq;
    }

    public void setNoiseQ15SpeakerFreq(String v) {
        this.noiseQ15SpeakerFreq = v;
    }

    public String getNoiseQ15SpeakerDuration() {
        return noiseQ15SpeakerDuration;
    }

    public void setNoiseQ15SpeakerDuration(String v) {
        this.noiseQ15SpeakerDuration = v;
    }

    public String getNoiseQ16SummerNoise() {
        return noiseQ16SummerNoise;
    }

    public void setNoiseQ16SummerNoise(String v) {
        this.noiseQ16SummerNoise = v;
    }

    public String getNoiseQ16SummerDesc() {
        return noiseQ16SummerDesc;
    }

    public void setNoiseQ16SummerDesc(String v) {
        this.noiseQ16SummerDesc = v;
    }

    public BigDecimal getNoiseQ16SummerHours() {
        return noiseQ16SummerHours;
    }

    public void setNoiseQ16SummerHours(BigDecimal v) {
        this.noiseQ16SummerHours = v;
    }

    public String getNoiseQ16SummerProtection() {
        return noiseQ16SummerProtection;
    }

    public void setNoiseQ16SummerProtection(String v) {
        this.noiseQ16SummerProtection = v;
    }

    public String getNoiseQ17_3yrNoise() {
        return noiseQ17_3yrNoise;
    }

    public void setNoiseQ17_3yrNoise(String v) {
        this.noiseQ17_3yrNoise = v;
    }

    public String getNoiseQ17_3yrDesc() {
        return noiseQ17_3yrDesc;
    }

    public void setNoiseQ17_3yrDesc(String v) {
        this.noiseQ17_3yrDesc = v;
    }

    public BigDecimal getNoiseQ17_3yrHours() {
        return noiseQ17_3yrHours;
    }

    public void setNoiseQ17_3yrHours(BigDecimal v) {
        this.noiseQ17_3yrHours = v;
    }

    public String getNoiseQ17_3yrProtection() {
        return noiseQ17_3yrProtection;
    }

    public void setNoiseQ17_3yrProtection(String v) {
        this.noiseQ17_3yrProtection = v;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }
}

