package com.moniq.api.sales.application;

import com.moniq.api.catalog.application.port.out.CatalogVariantStore;
import com.moniq.api.catalog.domain.ProductVariant;
import com.moniq.api.customers.application.CustomersApplicationService;
import com.moniq.api.sales.application.port.out.SalesStore;
import com.moniq.api.sales.domain.Sale;
import com.moniq.api.sales.domain.SaleItem;
import com.moniq.api.sales.domain.SaleOrigin;
import com.moniq.api.sales.domain.SaleStatus;
import com.moniq.api.shared.application.CurrentUser;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SalesApplicationService {

    private final SalesStore salesStore;
    private final CustomersApplicationService customersApplicationService;
    private final CatalogVariantStore catalogVariantStore;
    private final CurrentUserProvider currentUserProvider;

    public SalesApplicationService(
            SalesStore salesStore,
            CustomersApplicationService customersApplicationService,
            CatalogVariantStore catalogVariantStore,
            CurrentUserProvider currentUserProvider
    ) {
        this.salesStore = salesStore;
        this.customersApplicationService = customersApplicationService;
        this.catalogVariantStore = catalogVariantStore;
        this.currentUserProvider = currentUserProvider;
    }

    public PageResult<Sale> list(int page, int pageSize, String search, String status, String origin) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        SaleStatus saleStatus = status == null ? null : SaleStatus.valueOf(status.toUpperCase());
        SaleOrigin saleOrigin = origin == null ? null : SaleOrigin.valueOf(origin.toUpperCase());
        return salesStore.listByWorkspaceId(workspaceId, search, saleStatus, saleOrigin, PageRequest.of(page, pageSize));
    }

    @Transactional
    public SaleDetail create(CreateSaleCommand command) {
        CurrentUser currentUser = currentUserProvider.getCurrentUser();
        if (command.items() == null || command.items().isEmpty()) {
            throw Exceptions.validation("At least one sale item is required", Map.of("items", command.items()));
        }

        customersApplicationService.get(currentUser.workspaceId(), command.customerId());

        Set<UUID> variantIds = command.items().stream().map(CreateSaleItem::variantId).collect(Collectors.toSet());
        Map<UUID, ProductVariant> variants = catalogVariantStore.findAllByIds(currentUser.workspaceId(), variantIds).stream()
                .collect(Collectors.toMap(ProductVariant::id, Function.identity()));

        if (variants.size() != variantIds.size()) {
            throw Exceptions.validation("One or more sale variants do not belong to the current workspace", Map.of("variantIds", variantIds));
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;
        UUID saleId = UUID.randomUUID();
        List<SaleItem> saleItems = command.items().stream().map(item -> {
            if (item.quantity() <= 0 || item.unitPrice() == null || item.unitPrice().signum() < 0) {
                throw Exceptions.validation("Sale items must have positive quantity and non-negative unit price", item);
            }

            ProductVariant variant = variants.get(item.variantId());
            if (variant == null) {
                throw Exceptions.validation("Variant does not belong to the current workspace", Map.of("variantId", item.variantId()));
            }

            BigDecimal computedLineTotal = item.unitPrice()
                    .multiply(BigDecimal.valueOf(item.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            if (computedLineTotal.compareTo(item.lineTotal().setScale(2, RoundingMode.HALF_UP)) != 0) {
                throw Exceptions.validation("Sale item line total is inconsistent", item);
            }

            return new SaleItem(
                    UUID.randomUUID(),
                    currentUser.workspaceId(),
                    saleId,
                    item.variantId(),
                    item.quantity(),
                    item.unitPrice().setScale(2, RoundingMode.HALF_UP),
                    computedLineTotal,
                    Instant.now()
            );
        }).toList();

        for (SaleItem saleItem : saleItems) {
            subtotal = subtotal.add(saleItem.lineTotal());
            total = total.add(saleItem.lineTotal());
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        total = total.setScale(2, RoundingMode.HALF_UP);
        if (subtotal.compareTo(command.subtotal().setScale(2, RoundingMode.HALF_UP)) != 0
                || total.compareTo(command.total().setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw Exceptions.validation("Sale totals are inconsistent", Map.of("subtotal", command.subtotal(), "total", command.total()));
        }

        Sale sale = new Sale(
                saleId,
                currentUser.workspaceId(),
                command.customerId(),
                SaleStatus.PENDING,
                command.origin(),
                subtotal,
                total,
                command.currency(),
                currentUser.userId(),
                Instant.now(),
                Instant.now(),
                null
        );

        Sale persistedSale = salesStore.saveSale(sale);
        List<SaleItem> persistedItems = salesStore.saveItems(saleItems);
        return new SaleDetail(persistedSale, persistedItems);
    }

    public SaleDetail get(UUID saleId) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        Sale sale = salesStore.findById(workspaceId, saleId)
                .orElseThrow(() -> Exceptions.notFound("Sale was not found"));
        List<SaleItem> items = salesStore.findItemsBySaleId(workspaceId, saleId);
        return new SaleDetail(sale, items);
    }

    public Sale getForUpdate(UUID workspaceId, UUID saleId) {
        return salesStore.findByIdForUpdate(workspaceId, saleId)
                .orElseThrow(() -> Exceptions.notFound("Sale was not found"));
    }

    public List<SaleItem> getItems(UUID workspaceId, UUID saleId) {
        return salesStore.findItemsBySaleId(workspaceId, saleId);
    }

    @Transactional
    public Sale save(Sale sale) {
        return salesStore.saveSale(sale);
    }

    public record CreateSaleCommand(
            UUID customerId,
            SaleOrigin origin,
            BigDecimal subtotal,
            BigDecimal total,
            String currency,
            Collection<CreateSaleItem> items
    ) {
    }

    public record CreateSaleItem(
            UUID variantId,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
    }

    public record SaleDetail(
            Sale sale,
            List<SaleItem> items
    ) {
    }
}
