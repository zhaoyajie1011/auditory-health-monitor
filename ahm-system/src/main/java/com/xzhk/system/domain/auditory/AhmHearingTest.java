package com.xzhk.system.domain.auditory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.xzhk.common.annotation.Excel;
import com.xzhk.common.core.domain.BaseEntity;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 纯音听力测试
 */
public class AhmHearingTest extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long testId;
    private Long patientId;
    private String patientName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "测试日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date testDate;

    @Excel(name = "测试类型")
    private String testType;

    @Excel(name = "测试人员")
    private String tester;

    @Excel(name = "测试医院")
    private String hospital;

    // 左耳
    @Excel(name = "左耳250Hz(dB)")
    private BigDecimal left250hz;
    @Excel(name = "左耳500Hz(dB)")
    private BigDecimal left500hz;
    @Excel(name = "左耳1000Hz(dB)")
    private BigDecimal left1000hz;
    @Excel(name = "左耳2000Hz(dB)")
    private BigDecimal left2000hz;
    @Excel(name = "左耳3000Hz(dB)")
    private BigDecimal left3000hz;
    @Excel(name = "左耳4000Hz(dB)")
    private BigDecimal left4000hz;
    @Excel(name = "左耳6000Hz(dB)")
    private BigDecimal left6000hz;
    @Excel(name = "左耳8000Hz(dB)")
    private BigDecimal left8000hz;

    // 右耳
    @Excel(name = "右耳250Hz(dB)")
    private BigDecimal right250hz;
    @Excel(name = "右耳500Hz(dB)")
    private BigDecimal right500hz;
    @Excel(name = "右耳1000Hz(dB)")
    private BigDecimal right1000hz;
    @Excel(name = "右耳2000Hz(dB)")
    private BigDecimal right2000hz;
    @Excel(name = "右耳3000Hz(dB)")
    private BigDecimal right3000hz;
    @Excel(name = "右耳4000Hz(dB)")
    private BigDecimal right4000hz;
    @Excel(name = "右耳6000Hz(dB)")
    private BigDecimal right6000hz;
    @Excel(name = "右耳8000Hz(dB)")
    private BigDecimal right8000hz;

    @Excel(name = "左耳PTA(dB)")
    private BigDecimal leftPta;
    @Excel(name = "右耳PTA(dB)")
    private BigDecimal rightPta;

    @Excel(name = "听力级别")
    private String hearingGrade;

    @Excel(name = "测试结论")
    private String conclusion;

    private String remark;
    private String delFlag;

    public Long getTestId() {
        return testId;
    }

    public void setTestId(Long testId) {
        this.testId = testId;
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

    public Date getTestDate() {
        return testDate;
    }

    public void setTestDate(Date testDate) {
        this.testDate = testDate;
    }

    public String getTestType() {
        return testType;
    }

    public void setTestType(String testType) {
        this.testType = testType;
    }

    public String getTester() {
        return tester;
    }

    public void setTester(String tester) {
        this.tester = tester;
    }

    public String getHospital() {
        return hospital;
    }

    public void setHospital(String hospital) {
        this.hospital = hospital;
    }

    public BigDecimal getLeft250hz() {
        return left250hz;
    }

    public void setLeft250hz(BigDecimal v) {
        this.left250hz = v;
    }

    public BigDecimal getLeft500hz() {
        return left500hz;
    }

    public void setLeft500hz(BigDecimal v) {
        this.left500hz = v;
    }

    public BigDecimal getLeft1000hz() {
        return left1000hz;
    }

    public void setLeft1000hz(BigDecimal v) {
        this.left1000hz = v;
    }

    public BigDecimal getLeft2000hz() {
        return left2000hz;
    }

    public void setLeft2000hz(BigDecimal v) {
        this.left2000hz = v;
    }

    public BigDecimal getLeft3000hz() {
        return left3000hz;
    }

    public void setLeft3000hz(BigDecimal v) {
        this.left3000hz = v;
    }

    public BigDecimal getLeft4000hz() {
        return left4000hz;
    }

    public void setLeft4000hz(BigDecimal v) {
        this.left4000hz = v;
    }

    public BigDecimal getLeft6000hz() {
        return left6000hz;
    }

    public void setLeft6000hz(BigDecimal v) {
        this.left6000hz = v;
    }

    public BigDecimal getLeft8000hz() {
        return left8000hz;
    }

    public void setLeft8000hz(BigDecimal v) {
        this.left8000hz = v;
    }

    public BigDecimal getRight250hz() {
        return right250hz;
    }

    public void setRight250hz(BigDecimal v) {
        this.right250hz = v;
    }

    public BigDecimal getRight500hz() {
        return right500hz;
    }

    public void setRight500hz(BigDecimal v) {
        this.right500hz = v;
    }

    public BigDecimal getRight1000hz() {
        return right1000hz;
    }

    public void setRight1000hz(BigDecimal v) {
        this.right1000hz = v;
    }

    public BigDecimal getRight2000hz() {
        return right2000hz;
    }

    public void setRight2000hz(BigDecimal v) {
        this.right2000hz = v;
    }

    public BigDecimal getRight3000hz() {
        return right3000hz;
    }

    public void setRight3000hz(BigDecimal v) {
        this.right3000hz = v;
    }

    public BigDecimal getRight4000hz() {
        return right4000hz;
    }

    public void setRight4000hz(BigDecimal v) {
        this.right4000hz = v;
    }

    public BigDecimal getRight6000hz() {
        return right6000hz;
    }

    public void setRight6000hz(BigDecimal v) {
        this.right6000hz = v;
    }

    public BigDecimal getRight8000hz() {
        return right8000hz;
    }

    public void setRight8000hz(BigDecimal v) {
        this.right8000hz = v;
    }

    public BigDecimal getLeftPta() {
        return leftPta;
    }

    public void setLeftPta(BigDecimal leftPta) {
        this.leftPta = leftPta;
    }

    public BigDecimal getRightPta() {
        return rightPta;
    }

    public void setRightPta(BigDecimal rightPta) {
        this.rightPta = rightPta;
    }

    public String getHearingGrade() {
        return hearingGrade;
    }

    public void setHearingGrade(String hearingGrade) {
        this.hearingGrade = hearingGrade;
    }

    public String getConclusion() {
        return conclusion;
    }

    public void setConclusion(String conclusion) {
        this.conclusion = conclusion;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(String delFlag) {
        this.delFlag = delFlag;
    }
}

