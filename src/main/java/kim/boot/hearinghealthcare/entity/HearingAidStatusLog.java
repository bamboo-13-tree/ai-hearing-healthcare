package kim.boot.hearinghealthcare.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "HEARING_AID_STATUS_LOGS")
public class HearingAidStatusLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "STATUS_LOG_ID", nullable = false, precision = 19)
    private Long statusLogId;
    @Column(name = "HEARING_AID_ID", nullable = false, precision = 19)
    private Long hearingAidId;
    @Column(name = "BATTERY_LEVEL", precision = 5, scale = 2)
    private BigDecimal batteryLevel;
    @Column(name = "DEVICE_STATUS", nullable = false, length = 30)
    private String deviceStatus;
    @Column(name = "ERROR_CODE", length = 50)
    private String errorCode;
    @Column(name = "SYMPTOM", length = 500)
    private String symptom;
    @Column(name = "DATA_SOURCE", nullable = false, length = 20)
    private String dataSource;
    @Column(name = "MEASURED_AT", nullable = false)
    private LocalDateTime measuredAt;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;
    @Column(name = "VERIFIED_FAULT_STATUS", nullable = false, length = 20)
    private String verifiedFaultStatus;
    @Column(name = "FAULT_VERIFIED_BY", precision = 19)
    private Long faultVerifiedBy;
    @Column(name = "FAULT_VERIFIED_AT")
    private LocalDateTime faultVerifiedAt;
    @Column(name = "FAULT_VERIFICATION_NOTE", length = 500)
    private String faultVerificationNote;
    @Column(name = "FAULT_LABEL_SOURCE", length = 30)
    private String faultLabelSource;

    public HearingAidStatusLog() { }
    public Long getStatusLogId() { return statusLogId; }
    public Long getHearingAidId() { return hearingAidId; }
    public void setHearingAidId(Long hearingAidId) { this.hearingAidId = hearingAidId; }
    public BigDecimal getBatteryLevel() { return batteryLevel; }
    public void setBatteryLevel(BigDecimal batteryLevel) { this.batteryLevel = batteryLevel; }
    public String getDeviceStatus() { return deviceStatus; }
    public void setDeviceStatus(String deviceStatus) { this.deviceStatus = deviceStatus; }
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    public String getSymptom() { return symptom; }
    public void setSymptom(String symptom) { this.symptom = symptom; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public LocalDateTime getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(LocalDateTime measuredAt) { this.measuredAt = measuredAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getVerifiedFaultStatus() { return verifiedFaultStatus; }
    public void setVerifiedFaultStatus(String verifiedFaultStatus) { this.verifiedFaultStatus = verifiedFaultStatus; }
    public Long getFaultVerifiedBy() { return faultVerifiedBy; }
    public void setFaultVerifiedBy(Long faultVerifiedBy) { this.faultVerifiedBy = faultVerifiedBy; }
    public LocalDateTime getFaultVerifiedAt() { return faultVerifiedAt; }
    public void setFaultVerifiedAt(LocalDateTime faultVerifiedAt) { this.faultVerifiedAt = faultVerifiedAt; }
    public String getFaultVerificationNote() { return faultVerificationNote; }
    public void setFaultVerificationNote(String faultVerificationNote) { this.faultVerificationNote = faultVerificationNote; }
    public String getFaultLabelSource() { return faultLabelSource; }
    public void setFaultLabelSource(String faultLabelSource) { this.faultLabelSource = faultLabelSource; }
}
