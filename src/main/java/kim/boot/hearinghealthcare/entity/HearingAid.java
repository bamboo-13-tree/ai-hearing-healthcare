package kim.boot.hearinghealthcare.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "HEARING_AIDS")
public class HearingAid {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HEARING_AID_ID", nullable = false, precision = 19)
    private Long hearingAidId;
    @Column(name = "MEMBER_ID", nullable = false, precision = 19)
    private Long memberId;
    @Column(name = "PRODUCT_ID", precision = 19)
    private Long productId;
    @Column(name = "MANUFACTURER", length = 100)
    private String manufacturer;
    @Column(name = "MODEL_NAME", length = 100)
    private String modelName;
    @Column(name = "NICKNAME", length = 50)
    private String nickname;
    @Column(name = "EAR_SIDE", nullable = false, length = 10)
    private String earSide;
    @Column(name = "PURCHASE_DATE")
    private LocalDate purchaseDate;
    @Column(name = "STATUS", nullable = false, length = 20)
    private String status;
    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    public HearingAid() { }
    public Long getHearingAidId() { return hearingAidId; }
    public Long getMemberId() { return memberId; }
    public void setMemberId(Long memberId) { this.memberId = memberId; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getEarSide() { return earSide; }
    public void setEarSide(String earSide) { this.earSide = earSide; }
    public LocalDate getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(LocalDate purchaseDate) { this.purchaseDate = purchaseDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
