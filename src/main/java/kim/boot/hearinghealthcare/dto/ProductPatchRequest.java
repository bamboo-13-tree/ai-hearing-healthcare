package kim.boot.hearinghealthcare.dto;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class ProductPatchRequest {

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "manufacturer",
            "product_name",
            "model_name",
            "hearing_aid_type",
            "description",
            "status");
    private static final Set<String> HEARING_AID_TYPES = Set.of(
            "BTE", "RIC", "ITE", "ITC", "CIC", "IIC", "OTHER");
    private static final Set<String> STATUSES = Set.of("ACTIVE", "INACTIVE");

    private final boolean manufacturerPresent;
    private final String manufacturer;
    private final boolean productNamePresent;
    private final String productName;
    private final boolean modelNamePresent;
    private final String modelName;
    private final boolean hearingAidTypePresent;
    private final String hearingAidType;
    private final boolean descriptionPresent;
    private final String description;
    private final boolean statusPresent;
    private final String status;

    private ProductPatchRequest(
            boolean manufacturerPresent,
            String manufacturer,
            boolean productNamePresent,
            String productName,
            boolean modelNamePresent,
            String modelName,
            boolean hearingAidTypePresent,
            String hearingAidType,
            boolean descriptionPresent,
            String description,
            boolean statusPresent,
            String status) {
        this.manufacturerPresent = manufacturerPresent;
        this.manufacturer = manufacturer;
        this.productNamePresent = productNamePresent;
        this.productName = productName;
        this.modelNamePresent = modelNamePresent;
        this.modelName = modelName;
        this.hearingAidTypePresent = hearingAidTypePresent;
        this.hearingAidType = hearingAidType;
        this.descriptionPresent = descriptionPresent;
        this.description = description;
        this.statusPresent = statusPresent;
        this.status = status;
    }

    public static ProductPatchRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        boolean manufacturerPresent = object.has("manufacturer");
        String manufacturer = optionalNonNullString(
                object, "manufacturer", manufacturerPresent, 100);
        boolean productNamePresent = object.has("product_name");
        String productName = optionalNonNullString(
                object, "product_name", productNamePresent, 100);
        boolean modelNamePresent = object.has("model_name");
        String modelName = optionalNonNullString(
                object, "model_name", modelNamePresent, 100);
        boolean hearingAidTypePresent = object.has("hearing_aid_type");
        String hearingAidType = optionalNonNullString(
                object, "hearing_aid_type", hearingAidTypePresent, 30);
        if (hearingAidTypePresent) {
            validateAllowedValue(hearingAidType, HEARING_AID_TYPES);
        }

        boolean descriptionPresent = object.has("description");
        JsonNode descriptionNode = JsonInputValidator.field(
                object, "description", false, true);
        String description = descriptionNode == null || descriptionNode.isNull()
                ? null
                : JsonInputValidator.string(
                        descriptionNode, Integer.MAX_VALUE, true, true);

        boolean statusPresent = object.has("status");
        String status = optionalNonNullString(object, "status", statusPresent, 20);
        if (statusPresent) {
            validateAllowedValue(status, STATUSES);
        }

        return new ProductPatchRequest(
                manufacturerPresent,
                manufacturer,
                productNamePresent,
                productName,
                modelNamePresent,
                modelName,
                hearingAidTypePresent,
                hearingAidType,
                descriptionPresent,
                description,
                statusPresent,
                status);
    }

    private static String optionalNonNullString(
            JsonNode object,
            String fieldName,
            boolean present,
            int maximumLength) {
        JsonNode value = JsonInputValidator.field(object, fieldName, false, false);
        if (!present) {
            return null;
        }
        return JsonInputValidator.string(value, maximumLength, false, false);
    }

    private static void validateAllowedValue(String value, Set<String> allowedValues) {
        if (!allowedValues.contains(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
    }

    public boolean hasManufacturer() {
        return manufacturerPresent;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public boolean hasProductName() {
        return productNamePresent;
    }

    public String getProductName() {
        return productName;
    }

    public boolean hasModelName() {
        return modelNamePresent;
    }

    public String getModelName() {
        return modelName;
    }

    public boolean hasHearingAidType() {
        return hearingAidTypePresent;
    }

    public String getHearingAidType() {
        return hearingAidType;
    }

    public boolean hasDescription() {
        return descriptionPresent;
    }

    public String getDescription() {
        return description;
    }

    public boolean hasStatus() {
        return statusPresent;
    }

    public String getStatus() {
        return status;
    }
}
