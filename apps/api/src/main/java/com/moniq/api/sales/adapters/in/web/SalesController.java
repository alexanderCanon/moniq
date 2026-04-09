package com.moniq.api.sales.adapters.in.web;

import com.moniq.api.sales.application.SalesApplicationService;
import com.moniq.api.sales.domain.Sale;
import com.moniq.api.sales.domain.SaleItem;
import com.moniq.api.sales.domain.SaleOrigin;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import com.moniq.api.shared.application.PageResult;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/sales")
@Tag(name = "Sales")
@SecurityRequirement(name = "basicAuth")
public class SalesController {

    private final SalesApplicationService salesApplicationService;

    public SalesController(SalesApplicationService salesApplicationService) {
        this.salesApplicationService = salesApplicationService;
    }

    @GetMapping
    @Operation(summary = "List sales", description = "Returns paginated sales for the current workspace.")
    public ApiEnvelope.SuccessResponse<SalePageResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String origin
    ) {
        PageResult<Sale> result = salesApplicationService.list(page, Math.min(pageSize, 100), search, status, origin);
        return ApiEnvelope.success(new SalePageResponse(
                result.items().stream().map(SalesController::toResponse).toList(),
                result.page(),
                result.pageSize(),
                result.totalItems(),
                result.totalPages()
        ));
    }

    @PostMapping
    @Operation(summary = "Create sale", description = "Creates a sale in pending state without affecting inventory.")
    public ApiEnvelope.SuccessResponse<SaleDetailResponse> create(@Valid @RequestBody CreateSaleRequest request) {
        SalesApplicationService.SaleDetail saleDetail = salesApplicationService.create(new SalesApplicationService.CreateSaleCommand(
                request.customerId(),
                SaleOrigin.valueOf(request.origin().toUpperCase()),
                request.subtotal(),
                request.total(),
                request.currency(),
                request.items().stream()
                        .map(item -> new SalesApplicationService.CreateSaleItem(item.variantId(), item.quantity(), item.unitPrice(), item.lineTotal()))
                        .toList()
        ));
        return ApiEnvelope.success(toDetailResponse(saleDetail));
    }

    @GetMapping("/{saleId}")
    @Operation(summary = "Get sale detail", description = "Returns the detail for a sale in the current workspace.")
    public ApiEnvelope.SuccessResponse<SaleDetailResponse> get(@PathVariable UUID saleId) {
        return ApiEnvelope.success(toDetailResponse(salesApplicationService.get(saleId)));
    }

    private static SaleResponse toResponse(Sale sale) {
        return new SaleResponse(
                sale.id(),
                sale.workspaceId(),
                sale.customerId(),
                sale.status().toDatabaseValue(),
                sale.origin().toDatabaseValue(),
                sale.subtotal(),
                sale.total(),
                sale.currency(),
                sale.createdAt(),
                sale.approvedAt()
        );
    }

    private static SaleDetailResponse toDetailResponse(SalesApplicationService.SaleDetail detail) {
        return new SaleDetailResponse(
                toResponse(detail.sale()),
                detail.items().stream().map(item -> new SaleItemResponse(
                        item.id(),
                        item.saleId(),
                        item.variantId(),
                        item.quantity(),
                        item.unitPrice(),
                        item.lineTotal()
                )).toList()
        );
    }

    public record SalePageResponse(
            List<SaleResponse> items,
            int page,
            int pageSize,
            long totalItems,
            int totalPages
    ) {
    }

    public record SaleDetailResponse(
            SaleResponse sale,
            List<SaleItemResponse> items
    ) {
    }

    public record SaleResponse(
            UUID id,
            UUID workspaceId,
            UUID customerId,
            String status,
            String origin,
            BigDecimal subtotal,
            BigDecimal total,
            String currency,
            Instant createdAt,
            Instant approvedAt
    ) {
    }

    public record SaleItemResponse(
            UUID id,
            UUID saleId,
            UUID variantId,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
    }

    public record CreateSaleRequest(
            @NotNull UUID customerId,
            @NotBlank @Size(max = 30) String origin,
            @NotNull BigDecimal subtotal,
            @NotNull BigDecimal total,
            @NotBlank @Size(max = 10) String currency,
            @NotEmpty Collection<CreateSaleItemRequest> items
    ) {
    }

    public record CreateSaleItemRequest(
            @NotNull UUID variantId,
            @Min(1) int quantity,
            @NotNull BigDecimal unitPrice,
            @NotNull BigDecimal lineTotal
    ) {
    }
}
