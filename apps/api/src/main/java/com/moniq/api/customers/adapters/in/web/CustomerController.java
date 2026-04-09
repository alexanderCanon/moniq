package com.moniq.api.customers.adapters.in.web;

import com.moniq.api.customers.application.CustomersApplicationService;
import com.moniq.api.customers.domain.Customer;
import com.moniq.api.shared.adapters.in.web.ApiEnvelope;
import com.moniq.api.shared.application.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/customers")
@Tag(name = "Customers")
@SecurityRequirement(name = "basicAuth")
public class CustomerController {

    private final CustomersApplicationService customersApplicationService;

    public CustomerController(CustomersApplicationService customersApplicationService) {
        this.customersApplicationService = customersApplicationService;
    }

    @GetMapping
    @Operation(summary = "List customers", description = "Returns paginated customers filtered by the current workspace.")
    public ApiEnvelope.SuccessResponse<CustomerPageResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) int pageSize,
            @RequestParam(required = false) String search
    ) {
        PageResult<Customer> result = customersApplicationService.list(page, Math.min(pageSize, 100), search);
        return ApiEnvelope.success(new CustomerPageResponse(
                result.items().stream().map(CustomerController::toResponse).toList(),
                result.page(),
                result.pageSize(),
                result.totalItems(),
                result.totalPages()
        ));
    }

    @PostMapping
    @Operation(summary = "Create customer", description = "Creates a customer inside the current workspace.")
    public ApiEnvelope.SuccessResponse<CustomerResponse> create(@Valid @RequestBody UpsertCustomerRequest request) {
        Customer customer = customersApplicationService.create(new CustomersApplicationService.CreateCustomerCommand(
                request.fullName(),
                request.email(),
                request.phone(),
                request.address(),
                request.notes()
        ));
        return ApiEnvelope.success(toResponse(customer));
    }

    @PatchMapping("/{customerId}")
    @Operation(summary = "Update customer", description = "Updates a customer inside the current workspace.")
    public ApiEnvelope.SuccessResponse<CustomerResponse> update(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpsertCustomerRequest request
    ) {
        Customer customer = customersApplicationService.update(customerId, new CustomersApplicationService.UpdateCustomerCommand(
                request.fullName(),
                request.email(),
                request.phone(),
                request.address(),
                request.notes()
        ));
        return ApiEnvelope.success(toResponse(customer));
    }

    private static CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.id(),
                customer.workspaceId(),
                customer.fullName(),
                customer.email(),
                customer.phone(),
                customer.address(),
                List.of(),
                customer.createdAt()
        );
    }

    public record CustomerPageResponse(
            List<CustomerResponse> items,
            int page,
            int pageSize,
            long totalItems,
            int totalPages
    ) {
    }

    public record CustomerResponse(
            UUID id,
            UUID workspaceId,
            String fullName,
            String email,
            String phone,
            String address,
            List<Object> purchaseHistory,
            Instant createdAt
    ) {
    }

    public record UpsertCustomerRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Size(max = 255) String email,
            @NotBlank @Size(max = 40) String phone,
            @Size(max = 255) String address,
            @Size(max = 500) String notes
    ) {
    }
}
