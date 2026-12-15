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
@Table(name = "HEARING_TESTS")
public class HearingTest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HEARING_TEST_ID", nullable = false, precision = 19)
    private Long hearingTestId;
    @Column(name = "MEMBER_ID", nullable = false, precision = 19)
    private Long memberId;
    @Column(name = "TEST_TYPE", nullable = false, length = 20)
    private String testType;
    @Column(name = "TEST_DATE", nullable = false)
    private LocalDate testDate;
    @Column(name = "TEST_PROVIDER", length = 100)
    private String testProvider;
    @Lob @Column(name = "RESULT_SUMMARY")
    private String resultSummary;
    @Column(name = "DATA_SOURCE", nullable = false, length = 20)
    private String dataSource;
    @Column(name = "MEMO", length = 500)
    private String memo;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    public HearingTest() { }
    public Long getHearingTestId() { return hearingTestId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getTestType() { return testType; }
    public void setTestType(String testType) { this.testType = testType; }
    public LocalDate getTestDate() { return testDate; }
    public void setTestDate(LocalDate testDate) { this.testDate = testDate; }
    public String getTestProvider() { return testProvider; }
    public void setTestProvider(String testProvider) { this.testProvider = testProvider; }
    public String getResultSummary() { return resultSummary; }
    public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }
    public String getMemo() { return memo; }
    public void setMemo(String memo) { this.memo = memo; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
