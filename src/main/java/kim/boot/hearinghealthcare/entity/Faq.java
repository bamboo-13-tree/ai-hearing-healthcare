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
@Table(name = "FAQS")
public class Faq {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "FAQ_ID", nullable = false, precision = 19)
    private Long faqId;
    @Column(name = "MEMBER_ID", nullable = false, precision = 19)
    private Long memberId;
    @Column(name = "CATEGORY", nullable = false, length = 30)
    private String category;
    @Column(name = "QUESTION", nullable = false, length = 500)
    private String question;
    @Lob @Column(name = "ANSWER", nullable = false)
    private String answer;
    @Column(name = "DISPLAY_ORDER", nullable = false, precision = 10)
    private Integer displayOrder;
    @Column(name = "STATUS", nullable = false, length = 20)
    private String status;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    public Faq() { }
    public Long getFaqId() { return faqId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
