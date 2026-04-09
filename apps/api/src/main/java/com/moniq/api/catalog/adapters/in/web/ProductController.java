package com.moniq.api.catalog.adapters.in.web;

import com.moniq.api.catalog.application.CatalogApplicationService;
import com.moniq.api.catalog.domain.Product;
import com.moniq.api.catalog.domain.ProductVariant;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import com.moniq.api.shared.application.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Validated
@RestController
@Tag(name = "Catalog")
@SecurityRequirement(name = "basicAuth")
public class ProductController {

    private final CatalogApplicationService catalogApplicationService;

    public ProductController(CatalogApplicationService catalogApplicationService) {
        this.catalogApplicationService = catalogApplicationService;
    }

    @GetMapping("/products")
    @Operation(summary = "List products", description = "Returns paginated products for the current workspace.")
    public ApiEnvelope.SuccessResponse<ProductPageResponse> listProducts(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int pageSize,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean isActive
    ) {
        PageResult<Product> result = catalogApplicationService.listProducts(page, Math.min(pageSize, 100), search, isActive);
        return ApiEnvelope.success(new ProductPageResponse(
                result.items().stream().map(ProductController::toProductResponse).toList(),
                result.page(),
                result.pageSize(),
                result.totalItems(),
                result.totalPages()
        ));
    }

    @PostMapping("/products")
    @Operation(summary = "Create product", description = "Creates a product inside the current workspace.")
    public ApiEnvelope.SuccessResponse<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        Product product = catalogApplicationService.createProduct(new CatalogApplicationService.CreateProductCommand(
                request.name(),
                request.description(),
                request.baseSku(),
                request.category(),
                request.isActive()
        ));
        return ApiEnvelope.success(toProductResponse(product));
    }

    @PatchMapping("/products/{productId}")
    @Operation(summary = "Update product", description = "Updates an existing product inside the current workspace.")
    public ApiEnvelope.SuccessResponse<ProductResponse> updateProduct(
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        Product product = catalogApplicationService.updateProduct(productId, new CatalogApplicationService.UpdateProductCommand(
                request.name(),
                request.description(),
                request.baseSku(),
                request.category(),
                request.isActive()
        ));
        return ApiEnvelope.success(toProductResponse(product));
    }

    @GetMapping("/products/{productId}/variants")
    @Operation(summary = "List product variants", description = "Returns paginated variants for a product in the current workspace.")
    public ApiEnvelope.SuccessResponse<VariantPageResponse> listVariants(
            @PathVariable UUID productId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int pageSize
    ) {
        PageResult<ProductVariant> result = catalogApplicationService.listVariants(productId, page, Math.min(pageSize, 100));
        return ApiEnvelope.success(new VariantPageResponse(
                result.items().stream().map(ProductController::toVariantResponse).toList(),
                result.page(),
                result.pageSize(),
                result.totalItems(),
                result.totalPages()
        ));
    }

    @PostMapping("/products/{productId}/variants")
    @Operation(summary = "Create product variant", description = "Creates a variant for the selected product.")
    public ApiEnvelope.SuccessResponse<ProductVariantResponse> createVariant(
            @PathVariable UUID productId,
            @Valid @RequestBody CreateVariantRequest request
    ) {
        ProductVariant variant = catalogApplicationService.createVariant(productId, new CatalogApplicationService.CreateVariantCommand(
                request.sku(),
                request.attributes(),
                request.price(),
                request.cost(),
                request.stockOnHand(),
                request.isActive()
        ));
        return ApiEnvelope.success(toVariantResponse(variant));
    }

    @PatchMapping("/variants/{variantId}")
    @Operation(summary = "Update product variant", description = "Updates a product variant. Price changes are audited.")
    public ApiEnvelope.SuccessResponse<ProductVariantResponse> updateVariant(
            @PathVariable UUID variantId,
            @Valid @RequestBody UpdateVariantRequest request
    ) {
        ProductVariant variant = catalogApplicationService.updateVariant(variantId, new CatalogApplicationService.UpdateVariantCommand(
                request.sku(),
                request.attributes(),
                request.price(),
                request.cost(),
                request.stockOnHand(),
                request.isActive()
        ));
        return ApiEnvelope.success(toVariantResponse(variant));
    }

    private static ProductResponse toProductResponse(Product product) {
        return new ProductResponse(
                product.id(),
                product.workspaceId(),
                product.name(),
                product.description(),
                product.baseSku(),
                product.category(),
                product.active(),
                product.createdAt(),
                product.updatedAt()
        );
    }

    private static ProductVariantResponse toVariantResponse(ProductVariant variant) {
        return new ProductVariantResponse(
                variant.id(),
                variant.productId(),
                variant.sku(),
                variant.attributes(),
                variant.price(),
                variant.cost(),
                variant.stockOnHand(),
                variant.active(),
                variant.createdAt(),
                variant.updatedAt()
        );
    }

    public record ProductPageResponse(
            List<ProductResponse> items,
            int page,
            int pageSize,
            long totalItems,
            int totalPages
    ) {
    }

    public record VariantPageResponse(
            List<ProductVariantResponse> items,
            int page,
            int pageSize,
            long totalItems,
            int totalPages
    ) {
    }

    public record ProductResponse(
            UUID id,
            UUID workspaceId,
            String name,
            String description,
            String baseSku,
            String category,
            boolean isActive,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record ProductVariantResponse(
            UUID id,
            UUID productId,
            String sku,
            Map<String, String> attributes,
            BigDecimal price,
            BigDecimal cost,
            int stock,
            boolean isActive,
            Instant createdAt,
            Instant updatedAt
    ) {
    }

    public record CreateProductRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description,
            @NotBlank @Size(max = 80) String baseSku,
            @NotBlank @Size(max = 60) String category,
            @Schema(defaultValue = "true") boolean isActive
    ) {
    }

    public record UpdateProductRequest(
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description,
            @NotBlank @Size(max = 80) String baseSku,
            @NotBlank @Size(max = 60) String category,
            boolean isActive
    ) {
    }

    public record CreateVariantRequest(
            @NotBlank @Size(max = 120) String sku,
            @NotEmpty Map<String, String> attributes,
            @NotNull BigDecimal price,
            @NotNull BigDecimal cost,
            @Min(0) int stockOnHand,
            boolean isActive
    ) {
    }

    public record UpdateVariantRequest(
            @NotBlank @Size(max = 120) String sku,
            @NotEmpty Map<String, String> attributes,
            @NotNull BigDecimal price,
            @NotNull BigDecimal cost,
            @Min(0) int stockOnHand,
            boolean isActive
    ) {
    }
}
