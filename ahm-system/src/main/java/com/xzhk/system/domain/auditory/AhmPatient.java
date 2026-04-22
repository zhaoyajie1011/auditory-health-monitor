package com.xzhk.system.domain.auditory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xzhk.common.annotation.Excel;
import com.xzhk.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 患者基础信息
 */
public class AhmPatient extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Excel(name = "患者ID")
    private Long patientId;

    @Excel(name = "就诊医院")
    private String hospital;

    @Excel(name = "就诊ID")
    private String patientNo;

    @Excel(name = "姓名")
    private String patientName;

    @Excel(name = "性别", readConverterExp = "0=男,1=女")
    private String gender;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "出生年月", width = 30, dateFormat = "yyyy-MM-dd")
    private Date birthDate;

    /**
     * 年龄（根据出生年月自动计算）
     */
    private Integer age;

    @Excel(name = "身高(cm)")
    private java.math.BigDecimal height;

    @Excel(name = "体重(kg)")
    private java.math.BigDecimal weight;

    @Excel(name = "民族")
    private String ethnicity;

    @Excel(name = "职业")
    private String occupation;

    @Excel(name = "兵种")
    private String militaryBranch;

    @Excel(name = "工作年限")
    private Integer workYears;

    @Excel(name = "教育程度", readConverterExp = "1=小学以下,2=初中,3=高中,4=大学,5=研究生以上")
    private String educationLevel;

    @Excel(name = "联系电话")
    private String phone;

    private String delFlag;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public String getPatientNo() {
        return patientNo;
    }

    public void setPatientNo(String patientNo) {
        this.patientNo = patientNo;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public java.math.BigDecimal getHeight() {
        return height;
    }

    public void setHeight(java.math.BigDecimal height) {
        this.height = height;
    }

    public java.math.BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(java.math.BigDecimal weight) {
        this.weight = weight;
    }

    public String getEthnicity() {
        return ethnicity;
    }

    public void setEthnicity(String ethnicity) {
        this.ethnicity = ethnicity;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getMilitaryBranch() {
        return militaryBranch;
    }

    public void setMilitaryBranch(String militaryBranch) {
        this.militaryBranch = militaryBranch;
    }

    public Integer getWorkYears() {
        return workYears;
    }

    public void setWorkYears(Integer workYears) {
        this.workYears = workYears;
    }

    public String getEducationLevel() {
        return educationLevel;
    }

    public void setEducationLevel(String educationLevel) {
        this.educationLevel = educationLevel;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("patientId", getPatientId())
                .append("patientName", getPatientName())
                .append("gender", getGender())
                .append("birthDate", getBirthDate())
                .toString();
    }
}

