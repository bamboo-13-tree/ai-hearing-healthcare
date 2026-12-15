package kim.boot.hearinghealthcare.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "COMPANY_INFO")
public class CompanyInfo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COMPANY_INFO_ID", nullable = false, precision = 19)
    private Long companyInfoId;
    @Column(name = "MEMBER_ID", nullable = false, precision = 19)
    private Long memberId;
    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;
    @Lob @Column(name = "CONTENT", nullable = false)
    private String content;
    @Column(name = "DISPLAY_ORDER", nullable = false, precision = 10)
    private Integer displayOrder;
    @Column(name = "STATUS", nullable = false, length = 20)
    private String status;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    public CompanyInfo() { }
    public Long getCompanyInfoId() { return companyInfoId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
