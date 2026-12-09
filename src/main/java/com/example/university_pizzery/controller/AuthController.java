package com.example.university_pizzery.controller;

import com.example.university_pizzery.dto.auth.RegistrationForm;
import com.example.university_pizzery.exception.EmailAlreadyExistsException;
import com.example.university_pizzery.exception.PasswordMismatchException;
import com.example.university_pizzery.exception.UsernameAlreadyExistsException;
import com.example.university_pizzery.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final CustomerService customerService;

    public AuthController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult bindingResult,
                           RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            customerService.register(form);
        } catch (PasswordMismatchException e) {
            bindingResult.rejectValue("confirmPassword", "password.mismatch", e.getMessage());
            return "auth/register";
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", e.getMessage());
            return "auth/register";
        } catch (UsernameAlreadyExistsException e) {
            bindingResult.rejectValue("username", "username.exists", e.getMessage());
            return "auth/register";
        }

        redirectAttributes.addFlashAttribute("registerSuccess", true);
        return "redirect:/auth/login";
    }
}