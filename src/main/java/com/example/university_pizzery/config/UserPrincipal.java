package com.example.university_pizzery.config;

import com.example.university_pizzery.entity.Customer;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;

public class UserPrincipal implements UserDetails {

    private final Integer id;
    private final String firstName;
    private final String lastName;
    private final String email;
    private final String password;
    private final Set<GrantedAuthority> authorities;

    public UserPrincipal(Customer customer) {
        this.id = customer.getId();
        this.firstName = customer.getFirstName();
        this.lastName = customer.getLastName();
        this.email = customer.getEmail();
        this.password = customer.getPasswordHash();
        this.authorities = Set.of(new SimpleGrantedAuthority(customer.getRole().name()));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public @Nullable String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    public String getInitials() {
        String first = firstName != null && !firstName.isBlank()
                ? firstName.substring(0, 1) : "";
        String last = lastName != null && !lastName.isBlank()
                ? lastName.substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    public Integer getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }
}