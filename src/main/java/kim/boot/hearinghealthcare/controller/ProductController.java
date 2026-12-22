package kim.boot.hearinghealthcare.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kim.boot.hearinghealthcare.common.JsonInputValidator;
import kim.boot.hearinghealthcare.dto.ProductCreateRequest;
import kim.boot.hearinghealthcare.dto.ProductPatchRequest;
import kim.boot.hearinghealthcare.dto.ProductResponse;
import kim.boot.hearinghealthcare.service.ProductService;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping(path = "/api/products", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> list(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId) {
        return productService.list(memberId);
    }

    @GetMapping("/{productId}")
    public ProductResponse get(@RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
                               @PathVariable String productId) {
        return productService.get(memberId, JsonInputValidator.externalId(productId));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProductResponse> create(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @RequestBody JsonNode input) {
        ProductCreateRequest request = ProductCreateRequest.fromJson(input);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.create(memberId, request));
    }

    @PatchMapping(path = "/{productId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ProductResponse patch(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable String productId,
            @RequestBody JsonNode input) {
        ProductPatchRequest request = ProductPatchRequest.fromJson(input);
        return productService.patch(
                memberId,
                JsonInputValidator.externalId(productId),
                request);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(
            @RequestAttribute(name = "verifiedMemberId", required = false) Long memberId,
            @PathVariable String productId) {
        productService.delete(memberId, JsonInputValidator.externalId(productId));
        return ResponseEntity.noContent().build();
    }
}
