package com.example.university_pizzery.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

    @NotBlank(message = "Používateľské meno je povinné.")
    @Size(min = 3, max = 25, message = "Používateľské meno musí mať 3 až 25 znakov.")
    private String username;

    @NotBlank(message = "Meno je povinné.")
    @Size(max = 50, message = "Meno môže mať najviac 50 znakov.")
    private String firstName;

    @NotBlank(message = "Priezvisko je povinné.")
    @Size(max = 50, message = "Priezvisko môže mať najviac 50 znakov.")
    private String lastName;

    @NotBlank(message = "Email je povinný.")
    @Email(message = "Email nemá správny formát.")
    @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Email musí obsahovať platnú doménu.")
    @Size(max = 100, message = "Email môže mať najviac 100 znakov.")
    private String email;

    @NotBlank(message = "Telefónne číslo je povinné.")
    @Pattern(
            regexp = "^\\+421\\d{9}$",
            message = "Telefónne číslo musí byť vo formáte +421XXXXXXXXX."
    )
    private String phone;

    @Size(max = 25, message = "Mesto môže mať najviac 25 znakov.")
    private String city;

    @Size(max = 255, message = "Adresa môže mať najviac 255 znakov.")
    private String address;

    @NotBlank(message = "Heslo je povinné.")
    @Size(min = 8, message = "Heslo musí mať aspoň 8 znakov.")
    private String password;

    @NotBlank(message = "Potvrdenie hesla je povinné.")
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}