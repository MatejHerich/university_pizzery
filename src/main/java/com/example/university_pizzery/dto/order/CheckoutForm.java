package com.example.university_pizzery.dto.order;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CheckoutForm {

    @NotBlank(message = "Kontaktné meno je povinné.")
    @Size(max = 100, message = "Kontaktné meno môže mať najviac 100 znakov.")
    private String contactName;

    @NotBlank(message = "Kontaktný email je povinný.")
    @Email(message = "Email nemá správny formát.")
    @Pattern(regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$", message = "Email musí obsahovať platnú doménu.")
    @Size(max = 100, message = "Email môže mať najviac 100 znakov.")
    private String contactEmail;

    @NotBlank(message = "Telefónne číslo je povinné.")
    @Pattern(
            regexp = "^\\+421\\d{9}$",
            message = "Telefónne číslo musí byť vo formáte +421XXXXXXXXX."
    )
    private String contactPhone;

    @NotBlank(message = "Ulica a číslo domu sú povinné.")
    @Size(max = 100, message = "Ulica môže mať najviac 100 znakov.")
    private String deliveryStreet;

    @NotBlank(message = "Mesto je povinné.")
    @Size(max = 45, message = "Mesto môže mať najviac 45 znakov.")
    private String deliveryCity;

    @NotBlank(message = "PSČ je povinné.")
    @Pattern(
            regexp = "^\\d{3}\\s?\\d{2}$",
            message = "PSČ musí byť vo formáte XXXXX alebo XXX XX (napr. 949 01)."
    )
    private String deliveryPostalCode;

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getDeliveryStreet() {
        return deliveryStreet;
    }

    public void setDeliveryStreet(String deliveryStreet) {
        this.deliveryStreet = deliveryStreet;
    }

    public String getDeliveryCity() {
        return deliveryCity;
    }

    public void setDeliveryCity(String deliveryCity) {
        this.deliveryCity = deliveryCity;
    }

    public String getDeliveryPostalCode() {
        return deliveryPostalCode;
    }

    public void setDeliveryPostalCode(String deliveryPostalCode) {
        this.deliveryPostalCode = deliveryPostalCode;
    }
}