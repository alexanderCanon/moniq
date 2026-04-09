package com.moniq.api.catalog.application.port.out;

import com.moniq.api.catalog.domain.ProductVariant;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogVariantStore {

    PageResult<ProductVariant> listByProduct(UUID workspaceId, UUID productId, Pageable pageable);

    Optional<ProductVariant> findVariantById(UUID workspaceId, UUID variantId);

    Optional<ProductVariant> findByIdForUpdate(UUID workspaceId, UUID variantId);

    List<ProductVariant> findAllByIds(UUID workspaceId, Collection<UUID> variantIds);

    boolean existsBySku(UUID workspaceId, String sku);

    ProductVariant save(ProductVariant productVariant);
}
