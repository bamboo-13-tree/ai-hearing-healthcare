package kim.boot.hearinghealthcare.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "HEARING_TEST_RESULTS", uniqueConstraints = @UniqueConstraint(
        name = "UNIQUE_HEARING_TEST_RESULTS_84",
        columnNames = {"HEARING_TEST_ID", "EAR_SIDE", "FREQUENCY_HZ", "MEASUREMENT_METHOD"}))
public class HearingTestResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HEARING_TEST_RESULT_ID", nullable = false, precision = 19)
    private Long hearingTestResultId;
    @Column(name = "HEARING_TEST_ID", nullable = false, precision = 19)
    private Long hearingTestId;
    @Column(name = "EAR_SIDE", nullable = false, length = 10)
    private String earSide;
    @Column(name = "FREQUENCY_HZ", nullable = false, precision = 10)
    private Integer frequencyHz;
    @Column(name = "HEARING_THRESHOLD", precision = 6, scale = 2)
    private BigDecimal hearingThreshold;
    @Column(name = "MEASUREMENT_METHOD", nullable = false, length = 20)
    private String measurementMethod;
    @Column(name = "RESULT_STATUS", nullable = false, length = 20)
    private String resultStatus;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "OUTPUT_LIMIT_DB", precision = 6, scale = 2)
    private BigDecimal outputLimitDb;

    public HearingTestResult() { }
    public Long getHearingTestResultId() { return hearingTestResultId; }
    public Long getHearingTestId() { return hearingTestId; }
    public void setHearingTestId(Long hearingTestId) { this.hearingTestId = hearingTestId; }
    public String getEarSide() { return earSide; }
    public void setEarSide(String earSide) { this.earSide = earSide; }
    public Integer getFrequencyHz() { return frequencyHz; }
    public void setFrequencyHz(Integer frequencyHz) { this.frequencyHz = frequencyHz; }
    public BigDecimal getHearingThreshold() { return hearingThreshold; }
    public void setHearingThreshold(BigDecimal hearingThreshold) { this.hearingThreshold = hearingThreshold; }
    public String getMeasurementMethod() { return measurementMethod; }
    public void setMeasurementMethod(String measurementMethod) { this.measurementMethod = measurementMethod; }
    public String getResultStatus() { return resultStatus; }
    public void setResultStatus(String resultStatus) { this.resultStatus = resultStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public BigDecimal getOutputLimitDb() { return outputLimitDb; }
    public void setOutputLimitDb(BigDecimal outputLimitDb) { this.outputLimitDb = outputLimitDb; }
}
