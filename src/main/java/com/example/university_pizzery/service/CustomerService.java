package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.auth.RegistrationForm;
import com.example.university_pizzery.dto.profile.PasswordChangeForm;
import com.example.university_pizzery.dto.profile.ProfileForm;
import com.example.university_pizzery.entity.Customer;
import com.example.university_pizzery.entity.enums.Role;
import com.example.university_pizzery.exception.EmailAlreadyExistsException;
import com.example.university_pizzery.exception.InvalidCurrentPasswordException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.exception.PasswordMismatchException;
import com.example.university_pizzery.exception.UsernameAlreadyExistsException;
import com.example.university_pizzery.repository.CustomerRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    public CustomerService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegistrationForm form) {
        if (form.getPassword() != null && form.getConfirmPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            throw new PasswordMismatchException();
        }

        String normalizedEmail = form.getEmail().trim().toLowerCase();
        String normalizedUsername = form.getUsername().trim();

        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        if (customerRepository.existsByUsername(normalizedUsername)) {
            throw new UsernameAlreadyExistsException(normalizedUsername);
        }

        Customer customer = new Customer();
        customer.setUsername(normalizedUsername);
        customer.setFirstName(form.getFirstName().trim());
        customer.setLastName(form.getLastName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(form.getPhone().trim());
        customer.setCity(form.getCity() != null && !form.getCity().isBlank() ? form.getCity().trim() : null);
        customer.setAddress(form.getAddress() != null && !form.getAddress().isBlank() ? form.getAddress().trim() : null);
        customer.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        customer.setRole(Role.ROLE_CUSTOMER);

        customerRepository.save(customer);
    }
    @Transactional(readOnly = true)
    @PreAuthorize("isAuthenticated() and #customerId == authentication.principal.id")
    public ProfileForm getProfileForm(Integer customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Používateľ", customerId));

        ProfileForm form = new ProfileForm();
        form.setFirstName(customer.getFirstName());
        form.setLastName(customer.getLastName());
        form.setEmail(customer.getEmail());
        form.setPhone(customer.getPhone());
        form.setCity(customer.getCity());
        form.setAddress(customer.getAddress());
        form.setBirthDate(customer.getBirthDate());
        return form;
    }

    @Transactional
    @PreAuthorize("isAuthenticated() and #customerId == authentication.principal.id")
    public Customer updateProfile(Integer customerId, ProfileForm form) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Používateľ", customerId));

        String normalizedEmail = form.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmailAndIdNot(normalizedEmail, customerId)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        customer.setFirstName(form.getFirstName().trim());
        customer.setLastName(form.getLastName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(form.getPhone() != null && !form.getPhone().isBlank() ? form.getPhone().trim() : null);
        customer.setCity(form.getCity() != null && !form.getCity().isBlank() ? form.getCity().trim() : null);
        customer.setAddress(form.getAddress() != null && !form.getAddress().isBlank() ? form.getAddress().trim() : null);
        customer.setBirthDate(form.getBirthDate());

        return customerRepository.save(customer);
    }

    @Transactional
    @PreAuthorize("isAuthenticated() and #customerId == authentication.principal.id")
    public void changePassword(Integer customerId, PasswordChangeForm form) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ObjectNotFoundException("Používateľ", customerId));

        if (!passwordEncoder.matches(form.getCurrentPassword(), customer.getPasswordHash())) {
            throw new InvalidCurrentPasswordException();
        }

        if (!form.getNewPassword().equals(form.getConfirmNewPassword())) {
            throw new PasswordMismatchException();
        }

        customer.setPasswordHash(passwordEncoder.encode(form.getNewPassword()));
        customerRepository.save(customer);
    }
}