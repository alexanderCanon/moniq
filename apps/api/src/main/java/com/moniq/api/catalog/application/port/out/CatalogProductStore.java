package com.moniq.api.catalog.application.port.out;

import com.moniq.api.catalog.domain.Product;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface CatalogProductStore {

    PageResult<Product> listByWorkspaceId(UUID workspaceId, String search, Boolean active, Pageable pageable);

    Optional<Product> findProductById(UUID workspaceId, UUID productId);

    boolean existsByBaseSku(UUID workspaceId, String baseSku);

    Product save(Product product);
}
