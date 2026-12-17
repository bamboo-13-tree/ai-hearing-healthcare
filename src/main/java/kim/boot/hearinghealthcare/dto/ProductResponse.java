package kim.boot.hearinghealthcare.dto;

import java.time.LocalDateTime;

public final class ProductResponse {

    private final String productId;
    private final String manufacturer;
    private final String productName;
    private final String modelName;
    private final String hearingAidType;
    private final String description;
    private final String status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public ProductResponse(
            String productId,
            String manufacturer,
            String productName,
            String modelName,
            String hearingAidType,
            String description,
            String status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.productId = productId;
        this.manufacturer = manufacturer;
        this.productName = productName;
        this.modelName = modelName;
        this.hearingAidType = hearingAidType;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getProductId() {
        return productId;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getProductName() {
        return productName;
    }

    public String getModelName() {
        return modelName;
    }

    public String getHearingAidType() {
        return hearingAidType;
    }

    public String getDescription() {
        return description;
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
