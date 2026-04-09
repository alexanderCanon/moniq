package com.moniq.api.catalog.adapters.out.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.moniq.api.catalog.application.port.out.CatalogProductStore;
import com.moniq.api.catalog.application.port.out.CatalogVariantStore;
import com.moniq.api.catalog.domain.Product;
import com.moniq.api.catalog.domain.ProductVariant;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Component
public class CatalogPersistenceAdapter implements CatalogProductStore, CatalogVariantStore {

    private static final TypeReference<Map<String, String>> ATTRIBUTE_MAP_TYPE = new TypeReference<>() {
    };

    private final ProductJpaRepository productJpaRepository;
    private final ProductVariantJpaRepository productVariantJpaRepository;
    private final ObjectMapper objectMapper;

    public CatalogPersistenceAdapter(
            ProductJpaRepository productJpaRepository,
            ProductVariantJpaRepository productVariantJpaRepository,
            ObjectMapper objectMapper
    ) {
        this.productJpaRepository = productJpaRepository;
        this.productVariantJpaRepository = productVariantJpaRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public PageResult<Product> listByWorkspaceId(UUID workspaceId, String search, Boolean active, Pageable pageable) {
        Page<ProductJpaEntity> page = productJpaRepository.search(workspaceId, search, active, pageable);
        return new PageResult<>(
                page.map(this::toProductDomain).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public Optional<Product> findProductById(UUID workspaceId, UUID productId) {
        return productJpaRepository.findByIdAndWorkspaceId(productId, workspaceId).map(this::toProductDomain);
    }

    @Override
    public boolean existsByBaseSku(UUID workspaceId, String baseSku) {
        return productJpaRepository.existsByWorkspaceIdAndBaseSkuIgnoreCase(workspaceId, baseSku);
    }

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = new ProductJpaEntity();
        entity.setId(product.id());
        entity.setWorkspaceId(product.workspaceId());
        entity.setName(product.name());
        entity.setDescription(product.description());
        entity.setBaseSku(product.baseSku());
        entity.setCategory(product.category());
        entity.setActive(product.active());
        entity.setCreatedAt(product.createdAt());
        entity.setUpdatedAt(product.updatedAt());
        return toProductDomain(productJpaRepository.save(entity));
    }

    @Override
    public PageResult<ProductVariant> listByProduct(UUID workspaceId, UUID productId, Pageable pageable) {
        Page<ProductVariantJpaEntity> page = productVariantJpaRepository.findByWorkspaceIdAndProductIdOrderByUpdatedAtDesc(workspaceId, productId, pageable);
        return new PageResult<>(
                page.map(this::toVariantDomain).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public Optional<ProductVariant> findVariantById(UUID workspaceId, UUID variantId) {
        return productVariantJpaRepository.findByIdAndWorkspaceId(variantId, workspaceId).map(this::toVariantDomain);
    }

    @Override
    public Optional<ProductVariant> findByIdForUpdate(UUID workspaceId, UUID variantId) {
        return productVariantJpaRepository.findForUpdate(variantId, workspaceId).map(this::toVariantDomain);
    }

    @Override
    public List<ProductVariant> findAllByIds(UUID workspaceId, Collection<UUID> variantIds) {
        return productVariantJpaRepository.findByWorkspaceIdAndIdIn(workspaceId, variantIds).stream()
                .map(this::toVariantDomain)
                .toList();
    }

    @Override
    public boolean existsBySku(UUID workspaceId, String sku) {
        return productVariantJpaRepository.existsByWorkspaceIdAndSkuIgnoreCase(workspaceId, sku);
    }

    @Override
    public ProductVariant save(ProductVariant productVariant) {
        ProductVariantJpaEntity entity = new ProductVariantJpaEntity();
        entity.setId(productVariant.id());
        entity.setWorkspaceId(productVariant.workspaceId());
        entity.setProductId(productVariant.productId());
        entity.setSku(productVariant.sku());
        entity.setAttributeSnapshot(writeAttributes(productVariant.attributes()));
        entity.setPrice(productVariant.price());
        entity.setCost(productVariant.cost());
        entity.setStockOnHand(productVariant.stockOnHand());
        entity.setActive(productVariant.active());
        entity.setCreatedAt(productVariant.createdAt());
        entity.setUpdatedAt(productVariant.updatedAt());
        return toVariantDomain(productVariantJpaRepository.save(entity));
    }

    private Product toProductDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getName(),
                entity.getDescription(),
                entity.getBaseSku(),
                entity.getCategory(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private ProductVariant toVariantDomain(ProductVariantJpaEntity entity) {
        return new ProductVariant(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getProductId(),
                entity.getSku(),
                readAttributes(entity.getAttributeSnapshot()),
                entity.getPrice(),
                entity.getCost(),
                entity.getStockOnHand(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    private String writeAttributes(Map<String, String> attributes) {
        try {
            return objectMapper.writeValueAsString(attributes);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize variant attributes", exception);
        }
    }

    private Map<String, String> readAttributes(String payload) {
        try {
            return objectMapper.readValue(payload, ATTRIBUTE_MAP_TYPE);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to read variant attributes", exception);
        }
    }
}
