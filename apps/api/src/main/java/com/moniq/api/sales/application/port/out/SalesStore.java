package com.moniq.api.sales.application.port.out;

import com.moniq.api.sales.domain.Sale;
import com.moniq.api.sales.domain.SaleItem;
import com.moniq.api.sales.domain.SaleOrigin;
import com.moniq.api.sales.domain.SaleStatus;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SalesStore {

    PageResult<Sale> listByWorkspaceId(UUID workspaceId, String search, SaleStatus status, SaleOrigin origin, Pageable pageable);

    Optional<Sale> findById(UUID workspaceId, UUID saleId);

    Optional<Sale> findByIdForUpdate(UUID workspaceId, UUID saleId);

    Sale saveSale(Sale sale);

    List<SaleItem> saveItems(Collection<SaleItem> items);

    List<SaleItem> findItemsBySaleId(UUID workspaceId, UUID saleId);
}
