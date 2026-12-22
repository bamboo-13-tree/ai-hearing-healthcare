package kim.boot.hearinghealthcare.dto;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class HearingAidPatchRequest {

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

    private final boolean productIdPresent;
    private final boolean manufacturerPresent;
    private final boolean modelNamePresent;
    private final boolean nicknamePresent;
    private final boolean earSidePresent;
    private final boolean purchaseDatePresent;
    private final boolean statusPresent;

    public HearingAidPatchRequest(
            Long productId,
            String manufacturer,
            String modelName,
            String nickname,
            String earSide,
            LocalDate purchaseDate,
            String status,
            boolean productIdPresent,
            boolean manufacturerPresent,
            boolean modelNamePresent,
            boolean nicknamePresent,
            boolean earSidePresent,
            boolean purchaseDatePresent,
            boolean statusPresent) {

        this.productId = productId;
        this.manufacturer = manufacturer;
        this.modelName = modelName;
        this.nickname = nickname;
        this.earSide = earSide;
        this.purchaseDate = purchaseDate;
        this.status = status;

        this.productIdPresent = productIdPresent;
        this.manufacturerPresent = manufacturerPresent;
        this.modelNamePresent = modelNamePresent;
        this.nicknamePresent = nicknamePresent;
        this.earSidePresent = earSidePresent;
        this.purchaseDatePresent = purchaseDatePresent;
        this.statusPresent = statusPresent;
    }

    public static HearingAidPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);
        if (object.size() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }

        boolean productIdPresent = object.has("product_id");
        boolean manufacturerPresent = object.has("manufacturer");
        boolean modelNamePresent = object.has("model_name");
        boolean nicknamePresent = object.has("nickname");
        boolean earSidePresent = object.has("ear_side");
        boolean purchaseDatePresent = object.has("purchase_date");
        boolean statusPresent = object.has("status");

        Long productId = productIdPresent
                ? nullableId(object.get("product_id")) : null;
        String manufacturer = manufacturerPresent
                ? nullableString(object.get("manufacturer"), 100) : null;
        String modelName = modelNamePresent
                ? nullableString(object.get("model_name"), 100) : null;
        String nickname = nicknamePresent
                ? nullableString(object.get("nickname"), 50) : null;
        String earSide = earSidePresent
                ? requiredString(object.get("ear_side"), 10) : null;
        LocalDate purchaseDate = purchaseDatePresent
                ? nullableDate(object.get("purchase_date")) : null;
        String status = statusPresent
                ? requiredString(object.get("status"), 20) : null;

        return new HearingAidPatchRequest(
                productId, manufacturer, modelName, nickname,
                earSide, purchaseDate, status,
                productIdPresent, manufacturerPresent, modelNamePresent,
                nicknamePresent, earSidePresent, purchaseDatePresent, statusPresent);
    }

    private static Long nullableId(JsonNode value) {
        return value.isNull() ? null : JsonInputValidator.externalId(value);
    }

    private static String nullableString(JsonNode value, int maximumCodePoints) {
        return value.isNull() ? null
                : JsonInputValidator.string(value, maximumCodePoints, true, true);
    }

    private static String requiredString(JsonNode value, int maximumCodePoints) {
        if (value.isNull()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST");
        }
        return JsonInputValidator.string(value, maximumCodePoints, true, true);
    }

    private static LocalDate nullableDate(JsonNode value) {
        return value.isNull() ? null : JsonInputValidator.localDate(value);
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

    public boolean hasProductId() {
        return productIdPresent;
    }

    public boolean hasManufacturer() {
        return manufacturerPresent;
    }

    public boolean hasModelName() {
        return modelNamePresent;
    }

    public boolean hasNickname() {
        return nicknamePresent;
    }

    public boolean hasEarSide() {
        return earSidePresent;
    }

    public boolean hasPurchaseDate() {
        return purchaseDatePresent;
    }

    public boolean hasStatus() {
        return statusPresent;
    }
}
