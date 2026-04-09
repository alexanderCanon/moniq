package com.moniq.api.identity.adapters.in.security;

import com.moniq.api.identity.application.port.out.UserReader;
import com.moniq.api.shared.application.Exceptions;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MoniqUserDetailsService implements UserDetailsService {

    private final UserReader userReader;

    public MoniqUserDetailsService(UserReader userReader) {
        this.userReader = userReader;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userReader.findActiveByEmail(username)
                .map(AuthenticatedUser::new)
                .orElseThrow(() -> new UsernameNotFoundException(Exceptions.unauthorized("Invalid credentials").getMessage()));
    }
}
