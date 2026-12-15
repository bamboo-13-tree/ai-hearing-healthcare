package kim.boot.hearinghealthcare.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "USER_FEEDBACKS")
public class UserFeedback {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FEEDBACK_ID", nullable = false, precision = 19)
    private Long feedbackId;
    @Column(name = "HEARING_AID_ID", nullable = false, precision = 19)
    private Long hearingAidId;
    @Column(name = "SETTING_ID", precision = 19)
    private Long settingId;
    @Column(name = "USAGE_LOG_ID", precision = 19)
    private Long usageLogId;
    @Column(name = "SATISFACTION_SCORE", nullable = false, precision = 1)
    private Integer satisfactionScore;
    @Lob @Column(name = "CONTENT")
    private String content;
    @Column(name = "FEEDBACK_DATE", nullable = false)
    private LocalDate feedbackDate;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    public UserFeedback() { }
    public Long getFeedbackId() { return feedbackId; }
    public Long getHearingAidId() { return hearingAidId; }
    public void setHearingAidId(Long hearingAidId) { this.hearingAidId = hearingAidId; }
    public Long getSettingId() { return settingId; }
    public void setSettingId(Long settingId) { this.settingId = settingId; }
    public Long getUsageLogId() { return usageLogId; }
    public void setUsageLogId(Long usageLogId) { this.usageLogId = usageLogId; }
    public Integer getSatisfactionScore() { return satisfactionScore; }
    public void setSatisfactionScore(Integer satisfactionScore) { this.satisfactionScore = satisfactionScore; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDate getFeedbackDate() { return feedbackDate; }
    public void setFeedbackDate(LocalDate feedbackDate) { this.feedbackDate = feedbackDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
