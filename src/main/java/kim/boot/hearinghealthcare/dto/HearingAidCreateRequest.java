package kim.boot.hearinghealthcare.dto;

import java.time.LocalDate;
import java.util.Set;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingAidCreateRequest {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "product_id", "manufacturer", "model_name", "nickname",
            "ear_side", "purchase_date", "status");

    private final Long productId;
    private final String manufacturer;
    private final String modelName;
    private final String nickname;
    private final String earSide;
    private final LocalDate purchaseDate;
    private final String status;

    public HearingAidCreateRequest(
            Long productId,
            String manufacturer,
            String modelName,
            String nickname,
            String earSide,
            LocalDate purchaseDate,
            String status) {

        this.productId = productId;
        this.manufacturer = manufacturer;
        this.modelName = modelName;
        this.nickname = nickname;
        this.earSide = earSide;
        this.purchaseDate = purchaseDate;
        this.status = status;
    }

    public static HearingAidCreateRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        Long productId = nullableId(object, "product_id");
        String manufacturer = nullableString(object, "manufacturer", 100);
        String modelName = nullableString(object, "model_name", 100);
        String nickname = nullableString(object, "nickname", 50);
        JsonNode earSideNode = JsonInputValidator.field(object, "ear_side", true, false);
        String earSide = JsonInputValidator.string(earSideNode, 10, true, true);
        LocalDate purchaseDate = nullableDate(object, "purchase_date");

        String status = null;
        if (object.has("status")) {
            JsonNode statusNode = JsonInputValidator.field(object, "status", false, false);
            status = JsonInputValidator.string(statusNode, 20, true, true);
        }
        return new HearingAidCreateRequest(
                productId, manufacturer, modelName, nickname,
                earSide, purchaseDate, status);
    }

    private static Long nullableId(JsonNode object, String fieldName) {
        if (!object.has(fieldName) || object.get(fieldName).isNull()) {
            return null;
        }
        return JsonInputValidator.externalId(object.get(fieldName));
    }

    private static String nullableString(
            JsonNode object,
            String fieldName,
            int maximumCodePoints) {
        if (!object.has(fieldName) || object.get(fieldName).isNull()) {
            return null;
        }
        return JsonInputValidator.string(
                object.get(fieldName), maximumCodePoints, true, true);
    }

    private static LocalDate nullableDate(JsonNode object, String fieldName) {
        if (!object.has(fieldName) || object.get(fieldName).isNull()) {
            return null;
        }
        return JsonInputValidator.localDate(object.get(fieldName));
    }

    public Long getProductId() {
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
}
