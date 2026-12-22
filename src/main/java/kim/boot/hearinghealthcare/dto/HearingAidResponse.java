package kim.boot.hearinghealthcare.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class HearingAidResponse {

    private final String hearingAidId;
    private final String memberId;
    private final String productId;
    private final String manufacturer;
    private final String modelName;
    private final String nickname;
    private final String earSide;
    private final LocalDate purchaseDate;
    private final String status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public HearingAidResponse(
            String hearingAidId,
            String memberId,
            String productId,
            String manufacturer,
            String modelName,
            String nickname,
            String earSide,
            LocalDate purchaseDate,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.hearingAidId = hearingAidId;
        this.memberId = memberId;
        this.productId = productId;
        this.manufacturer = manufacturer;
        this.modelName = modelName;
        this.nickname = nickname;
        this.earSide = earSide;
        this.purchaseDate = purchaseDate;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getHearingAidId() {
        return hearingAidId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getProductId() {
        return productId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModelName() {
        return modelName;
    }

    public String getNickname() {
        return nickname;
    }

    public String getEarSide() {
        return earSide;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}