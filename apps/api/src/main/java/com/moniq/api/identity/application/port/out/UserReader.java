package com.moniq.api.identity.application.port.out;

import com.moniq.api.identity.domain.User;

import java.util.Optional;

public interface UserReader {

    Optional<User> findActiveByEmail(String email);
}
