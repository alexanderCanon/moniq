package com.moniq.api.customers.application;

import com.moniq.api.customers.application.port.out.CustomerStore;
import com.moniq.api.customers.domain.Customer;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
public class CustomersApplicationService {

    private final CustomerStore customerStore;
    private final CurrentUserProvider currentUserProvider;

    public CustomersApplicationService(CustomerStore customerStore, CurrentUserProvider currentUserProvider) {
        this.customerStore = customerStore;
        this.currentUserProvider = currentUserProvider;
    }

    public PageResult<Customer> list(int page, int pageSize, String search) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        return customerStore.listByWorkspaceId(workspaceId, search, PageRequest.of(page, pageSize));
    }

    @Transactional
    public Customer create(CreateCustomerCommand command) {
        validate(command.fullName(), command.phone());
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        Customer customer = new Customer(
                UUID.randomUUID(),
                workspaceId,
                command.fullName().trim(),
                normalizeNullable(command.email()),
                command.phone().trim(),
                normalizeNullable(command.address()),
                normalizeNullable(command.notes()),
                Instant.now(),
                Instant.now()
        );
        return customerStore.save(customer);
    }

    @Transactional
    public Customer update(UUID customerId, UpdateCustomerCommand command) {
        validate(command.fullName(), command.phone());
        Customer existing = get(customerId);
        Customer updated = new Customer(
                existing.id(),
                existing.workspaceId(),
                command.fullName().trim(),
                normalizeNullable(command.email()),
                command.phone().trim(),
                normalizeNullable(command.address()),
                normalizeNullable(command.notes()),
                existing.createdAt(),
                Instant.now()
        );
        return customerStore.save(updated);
    }

    public Customer get(UUID customerId) {
        UUID workspaceId = currentUserProvider.getCurrentUser().workspaceId();
        return get(workspaceId, customerId);
    }

    public Customer get(UUID workspaceId, UUID customerId) {
        return customerStore.findById(workspaceId, customerId)
                .orElseThrow(() -> Exceptions.notFound("Customer was not found"));
    }

    private void validate(String fullName, String phone) {
        if (!StringUtils.hasText(fullName) || !StringUtils.hasText(phone)) {
            throw Exceptions.validation("Customer full name and phone are required", Map.of("fullName", fullName, "phone", phone));
        }
    }

    private String normalizeNullable(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    public record CreateCustomerCommand(
            String fullName,
            String email,
            String phone,
            String address,
            String notes
    ) {
    }

    public record UpdateCustomerCommand(
            String fullName,
            String email,
            String phone,
            String address,
            String notes
    ) {
    }
}
