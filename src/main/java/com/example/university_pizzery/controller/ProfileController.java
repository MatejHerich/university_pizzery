package com.example.university_pizzery.controller;

import com.example.university_pizzery.config.UserPrincipal;
import com.example.university_pizzery.dto.profile.PasswordChangeForm;
import com.example.university_pizzery.dto.profile.ProfileForm;
import com.example.university_pizzery.entity.Customer;
import com.example.university_pizzery.exception.EmailAlreadyExistsException;
import com.example.university_pizzery.exception.InvalidCurrentPasswordException;
import com.example.university_pizzery.exception.PasswordMismatchException;
import com.example.university_pizzery.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final CustomerService customerService;

    public ProfileController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public String showProfile(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("profileForm", customerService.getProfileForm(principal.getId()));
        model.addAttribute("passwordChangeForm", new PasswordChangeForm());
        return "profile/index";
    }

    @PostMapping
    public String updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                @Valid @ModelAttribute("profileForm") ProfileForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes,
                                HttpServletRequest request,
                                HttpServletResponse response) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("passwordChangeForm", new PasswordChangeForm());
            return "profile/index";
        }

        try {
            Customer updated = customerService.updateProfile(principal.getId(), form);
            refreshPrincipal(updated, request, response);
        } catch (EmailAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exists", e.getMessage());
            model.addAttribute("passwordChangeForm", new PasswordChangeForm());
            return "profile/index";
        }

        redirectAttributes.addFlashAttribute("profileSuccess", true);
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(@AuthenticationPrincipal UserPrincipal principal,
                                 @Valid @ModelAttribute("passwordChangeForm") PasswordChangeForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("profileForm", customerService.getProfileForm(principal.getId()));
            return "profile/index";
        }

        try {
            customerService.changePassword(principal.getId(), form);
        } catch (InvalidCurrentPasswordException e) {
            bindingResult.rejectValue("currentPassword", "password.invalid", e.getMessage());
            model.addAttribute("profileForm", customerService.getProfileForm(principal.getId()));
            return "profile/index";
        } catch (PasswordMismatchException e) {
            bindingResult.rejectValue("confirmNewPassword", "password.mismatch", e.getMessage());
            model.addAttribute("profileForm", customerService.getProfileForm(principal.getId()));
            return "profile/index";
        }

        redirectAttributes.addFlashAttribute("passwordSuccess", true);
        return "redirect:/profile";
    }

    private void refreshPrincipal(Customer updatedCustomer,
                                  HttpServletRequest request,
                                  HttpServletResponse response) {
        Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal updatedPrincipal = new UserPrincipal(updatedCustomer);
        Authentication newAuth = new UsernamePasswordAuthenticationToken(
                updatedPrincipal,
                currentAuth.getCredentials(),
                updatedPrincipal.getAuthorities()
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(newAuth);
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, request, response);
    }
}