package kim.boot.hearinghealthcare.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "ML_ANALYSIS_RESULTS", uniqueConstraints = @UniqueConstraint(
        name = "UNIQUE_ML_ANALYSIS_RESULTS_44", columnNames = {"ANALYSIS_KEY"}))
public class MlAnalysisResult {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ANALYSIS_ID", nullable = false, precision = 19)
    private Long analysisId;
    @Column(name = "MEMBER_ID", nullable = false, precision = 19)
    private Long memberId;
    @Column(name = "HEARING_AID_ID", precision = 19)
    private Long hearingAidId;
    @Column(name = "ANALYSIS_TYPE", nullable = false, length = 50)
    private String analysisType;
    @Column(name = "LEARNING_TYPE", nullable = false, length = 20)
    private String learningType;
    @Column(name = "ANALYSIS_KEY", nullable = false, length = 64)
    private String analysisKey;
    @Column(name = "MODEL_VERSION", nullable = false, length = 50)
    private String modelVersion;
    @Column(name = "PERIOD_START")
    private LocalDateTime periodStart;
    @Column(name = "PERIOD_END")
    private LocalDateTime periodEnd;
    @Lob @Column(name = "INPUT_DATA", nullable = false)
    private String inputData;
    @Lob @Column(name = "RESULT_DATA", nullable = false)
    private String resultData;
    @Column(name = "DATA_SOURCE", nullable = false, length = 30)
    private String dataSource;
    @Column(name = "ANALYZED_AT", nullable = false)
    private LocalDateTime analyzedAt;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    public MlAnalysisResult() { }
    public Long getAnalysisId() { return analysisId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public Long getHearingAidId() { return hearingAidId; }
    public void setHearingAidId(Long hearingAidId) { this.hearingAidId = hearingAidId; }
    public String getAnalysisType() { return analysisType; }
    public void setAnalysisType(String analysisType) { this.analysisType = analysisType; }
    public String getLearningType() { return learningType; }
    public void setLearningType(String learningType) { this.learningType = learningType; }
    public String getAnalysisKey() { return analysisKey; }
    public void setAnalysisKey(String analysisKey) { this.analysisKey = analysisKey; }
    public String getModelVersion() { return modelVersion; }
    public void setModelVersion(String modelVersion) { this.modelVersion = modelVersion; }
    public LocalDateTime getPeriodStart() { return periodStart; }
    public void setPeriodStart(LocalDateTime periodStart) { this.periodStart = periodStart; }
    public LocalDateTime getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(LocalDateTime periodEnd) { this.periodEnd = periodEnd; }
    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }
    public String getResultData() { return resultData; }
    public void setResultData(String resultData) { this.resultData = resultData; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
