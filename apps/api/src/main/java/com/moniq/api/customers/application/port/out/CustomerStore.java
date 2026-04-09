package com.moniq.api.customers.application.port.out;

import com.moniq.api.customers.domain.Customer;
import com.moniq.api.shared.application.PageResult;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface CustomerStore {

    PageResult<Customer> listByWorkspaceId(UUID workspaceId, String search, Pageable pageable);

    Optional<Customer> findById(UUID workspaceId, UUID customerId);

    Customer save(Customer customer);
}
