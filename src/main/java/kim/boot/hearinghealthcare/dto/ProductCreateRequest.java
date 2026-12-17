package kim.boot.hearinghealthcare.dto;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import tools.jackson.databind.JsonNode;

public final class ProductCreateRequest {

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

    private final String manufacturer;
    private final String productName;
    private final String modelName;
    private final String hearingAidType;
    private final String description;
    private final String status;

    public ProductCreateRequest(
            String manufacturer,
            String productName,
            String modelName,
            String hearingAidType,
            String description,
            String status) {
        this.manufacturer = manufacturer;
        this.productName = productName;
        this.modelName = modelName;
        this.hearingAidType = hearingAidType;
        this.description = description;
        this.status = status;
    }

    public static ProductCreateRequest fromJson(JsonNode input) {
        JsonNode object = JsonInputValidator.requireObject(input);
        JsonInputValidator.validateAllowedFields(object, ALLOWED_FIELDS);

        String manufacturer = requiredString(object, "manufacturer", 100);
        String productName = requiredString(object, "product_name", 100);
        String modelName = requiredString(object, "model_name", 100);
        String hearingAidType = requiredString(object, "hearing_aid_type", 30);
        validateAllowedValue(hearingAidType, HEARING_AID_TYPES);

        JsonNode descriptionNode = JsonInputValidator.field(
                object, "description", false, true);
        String description = descriptionNode == null || descriptionNode.isNull()
                ? null
                : JsonInputValidator.string(
                        descriptionNode, Integer.MAX_VALUE, true, true);

        JsonNode statusNode = JsonInputValidator.field(object, "status", false, false);
        String status = statusNode == null
                ? null
                : JsonInputValidator.string(statusNode, 20, false, false);
        if (status != null) {
            validateAllowedValue(status, STATUSES);
        }

        return new ProductCreateRequest(
                manufacturer,
                productName,
                modelName,
                hearingAidType,
                description,
                status);
    }

    private static String requiredString(JsonNode object, String fieldName, int maximumLength) {
        JsonNode value = JsonInputValidator.field(object, fieldName, true, false);
        return JsonInputValidator.string(value, maximumLength, false, false);
    }

    private static void validateAllowedValue(String value, Set<String> allowedValues) {
        if (!allowedValues.contains(value)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_VALUE");
        }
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
}
