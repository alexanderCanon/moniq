package com.moniq.api.customers.adapters.out.persistence;

import com.moniq.api.customers.application.port.out.CustomerStore;
import com.moniq.api.customers.domain.Customer;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CustomerPersistenceAdapter implements CustomerStore {

    private final CustomerJpaRepository customerJpaRepository;

    public CustomerPersistenceAdapter(CustomerJpaRepository customerJpaRepository) {
        this.customerJpaRepository = customerJpaRepository;
    }

    @Override
    public PageResult<Customer> listByWorkspaceId(UUID workspaceId, String search, Pageable pageable) {
        Page<CustomerJpaEntity> page = customerJpaRepository.search(workspaceId, search, pageable);
        return new PageResult<>(
                page.map(this::toDomain).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public Optional<Customer> findById(UUID workspaceId, UUID customerId) {
        return customerJpaRepository.findByIdAndWorkspaceId(customerId, workspaceId).map(this::toDomain);
    }

    @Override
    public Customer save(Customer customer) {
        CustomerJpaEntity entity = new CustomerJpaEntity();
        entity.setId(customer.id());
        entity.setWorkspaceId(customer.workspaceId());
        entity.setFullName(customer.fullName());
        entity.setEmail(customer.email());
        entity.setPhone(customer.phone());
        entity.setAddress(customer.address());
        entity.setNotes(customer.notes());
        entity.setCreatedAt(customer.createdAt());
        entity.setUpdatedAt(customer.updatedAt());
        return toDomain(customerJpaRepository.save(entity));
    }

    private Customer toDomain(CustomerJpaEntity entity) {
        return new Customer(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getPhone(),
                entity.getAddress(),
                entity.getNotes(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
