package com.moniq.api.catalog.application;

import com.moniq.api.audit.application.AuditApplicationService;
import com.moniq.api.catalog.application.port.out.CatalogProductStore;
import com.moniq.api.catalog.application.port.out.CatalogVariantStore;
import com.moniq.api.catalog.domain.Product;
import com.moniq.api.catalog.domain.ProductVariant;
import com.moniq.api.shared.application.CurrentUser;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

@Service
public class CatalogApplicationService {

    private final CatalogProductStore catalogProductStore;
    private final CatalogVariantStore catalogVariantStore;
    private final CurrentUserProvider currentUserProvider;
    private final AuditApplicationService auditApplicationService;

    public CatalogApplicationService(
            CatalogProductStore catalogProductStore,
            CatalogVariantStore catalogVariantStore,
            CurrentUserProvider currentUserProvider,
            AuditApplicationService auditApplicationService
    ) {
        this.catalogProductStore = catalogProductStore;
        this.catalogVariantStore = catalogVariantStore;
        this.currentUserProvider = currentUserProvider;
        this.auditApplicationService = auditApplicationService;
    }

    public PageResult<Product> listProducts(int page, int pageSize, String search, Boolean active) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        return catalogProductStore.listByWorkspaceId(workspaceId, search, active, PageRequest.of(page, pageSize));
    }

    @Transactional
    public Product createProduct(CreateProductCommand command) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        validateProductInput(command.name(), command.baseSku());
        if (catalogProductStore.existsByBaseSku(currentUser.workspaceId(), command.baseSku())) {
            throw Exceptions.conflict("A product with the same base SKU already exists in this workspace");
        }

        Product product = new Product(
                UUID.randomUUID(),
                currentUser.workspaceId(),
                command.name().trim(),
                normalizeNullable(command.description()),
                command.baseSku().trim(),
                command.category().trim(),
                command.active(),
                Instant.now(),
                Instant.now()
        );

        return catalogProductStore.save(product);
    }

    @Transactional
    public Product updateProduct(UUID productId, UpdateProductCommand command) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        Product existingProduct = getProduct(productId);
        validateProductInput(command.name(), command.baseSku());

        if (!existingProduct.baseSku().equalsIgnoreCase(command.baseSku())
                && catalogProductStore.existsByBaseSku(currentUser.workspaceId(), command.baseSku())) {
            throw Exceptions.conflict("A product with the same base SKU already exists in this workspace");
        }

        Product updatedProduct = new Product(
                existingProduct.id(),
                existingProduct.workspaceId(),
                command.name().trim(),
                normalizeNullable(command.description()),
                command.baseSku().trim(),
                command.category().trim(),
                command.active(),
                existingProduct.createdAt(),
                Instant.now()
        );

        return catalogProductStore.save(updatedProduct);
    }

    public PageResult<ProductVariant> listVariants(UUID productId, int page, int pageSize) {
        Product product = getProduct(productId);
        return catalogVariantStore.listByProduct(product.workspaceId(), productId, PageRequest.of(page, pageSize));
    }

    @Transactional
    public ProductVariant createVariant(UUID productId, CreateVariantCommand command) {
        Product product = getProduct(productId);
        validateVariantInput(command.sku(), command.price(), command.cost(), command.stockOnHand(), command.attributes());
        if (catalogVariantStore.existsBySku(product.workspaceId(), command.sku())) {
            throw Exceptions.conflict("A product variant with the same SKU already exists in this workspace");
        }

        ProductVariant productVariant = new ProductVariant(
                UUID.randomUUID(),
                product.workspaceId(),
                product.id(),
                command.sku().trim(),
                command.attributes(),
                command.price(),
                command.cost(),
                command.stockOnHand(),
                command.active(),
                Instant.now(),
                Instant.now()
        );

        return catalogVariantStore.save(productVariant);
    }

    @Transactional
    public ProductVariant updateVariant(UUID variantId, UpdateVariantCommand command) {
        ProductVariant existingVariant = getVariant(variantId);
        validateVariantInput(command.sku(), command.price(), command.cost(), command.stockOnHand(), command.attributes());

        if (!existingVariant.sku().equalsIgnoreCase(command.sku())
                && catalogVariantStore.existsBySku(existingVariant.workspaceId(), command.sku())) {
            throw Exceptions.conflict("A product variant with the same SKU already exists in this workspace");
        }

        ProductVariant updatedVariant = new ProductVariant(
                existingVariant.id(),
                existingVariant.workspaceId(),
                existingVariant.productId(),
                command.sku().trim(),
                command.attributes(),
                command.price(),
                command.cost(),
                command.stockOnHand(),
                command.active(),
                existingVariant.createdAt(),
                Instant.now()
        );

        ProductVariant persisted = catalogVariantStore.save(updatedVariant);
        if (existingVariant.price().compareTo(updatedVariant.price()) != 0) {
            auditApplicationService.record("price_changed", "product_variant", persisted.id(), existingVariant, persisted);
        }

        return persisted;
    }

    public Product getProduct(UUID productId) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        return catalogProductStore.findProductById(workspaceId, productId)
                .orElseThrow(() -> Exceptions.notFound("Product was not found"));
    }

    public ProductVariant getVariant(UUID variantId) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        return catalogVariantStore.findVariantById(workspaceId, variantId)
                .orElseThrow(() -> Exceptions.notFound("Variant was not found"));
    }

    public ProductVariant getVariantForUpdate(UUID workspaceId, UUID variantId) {
        return catalogVariantStore.findByIdForUpdate(workspaceId, variantId)
                .orElseThrow(() -> Exceptions.notFound("Variant was not found"));
    }

    public Collection<ProductVariant> getVariants(UUID workspaceId, Collection<UUID> variantIds) {
        return catalogVariantStore.findAllByIds(workspaceId, variantIds);
    }

    private void validateProductInput(String name, String baseSku) {
        if (!StringUtils.hasText(name) || !StringUtils.hasText(baseSku)) {
            throw Exceptions.validation("Product name and base SKU are required", Map.of("name", name, "baseSku", baseSku));
        }
    }

    private void validateVariantInput(String sku, BigDecimal price, BigDecimal cost, int stockOnHand, Map<String, String> attributes) {
        if (!StringUtils.hasText(sku)) {
            throw Exceptions.validation("Variant SKU is required", Map.of("sku", sku));
        }

        if (price == null || cost == null || price.signum() < 0 || cost.signum() < 0) {
            throw Exceptions.validation("Price and cost must be non-negative", Map.of("price", price, "cost", cost));
        }

        if (stockOnHand < 0) {
            throw Exceptions.validation("Stock on hand must be non-negative", Map.of("stockOnHand", stockOnHand));
        }

        if (attributes == null || attributes.isEmpty()) {
            throw Exceptions.validation("At least one variant attribute is required", Map.of("attributes", attributes));
        }
    }

    private String normalizeNullable(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    public record CreateProductCommand(
            String name,
            String description,
            String baseSku,
            String category,
            boolean active
    ) {
    }

    public record UpdateProductCommand(
            String name,
            String description,
            String baseSku,
            String category,
            boolean active
    ) {
    }

    public record CreateVariantCommand(
            String sku,
            Map<String, String> attributes,
            BigDecimal price,
            BigDecimal cost,
            int stockOnHand,
            boolean active
    ) {
    }

    public record UpdateVariantCommand(
            String sku,
            Map<String, String> attributes,
            BigDecimal price,
            BigDecimal cost,
            int stockOnHand,
            boolean active
    ) {
    }
}
