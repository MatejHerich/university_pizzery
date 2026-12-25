package com.example.university_pizzery.controller;

import com.example.university_pizzery.config.UserPrincipal;
import com.example.university_pizzery.dto.cart.AddToCartForm;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String showCart(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("cart", cartService.getCart(principal.getId()));
        return "cart/index";
    }

    @PostMapping("/add")
    public String addToCart(@AuthenticationPrincipal UserPrincipal principal,
                            @Valid @ModelAttribute AddToCartForm form,
                            BindingResult bindingResult,
                            @RequestParam(required = false) String returnSlug,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            String message = bindingResult.getAllErrors().getFirst().getDefaultMessage();
            redirectAttributes.addFlashAttribute("errorMessage", message);
            return redirectTarget(returnSlug);
        }

        try {
            cartService.addItem(principal.getId(), form.getPizzaSizeId(), form.getQuantity());
            redirectAttributes.addFlashAttribute("successMessage", "Pizza bola pridaná do košíka.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return redirectTarget(returnSlug);
        }

        return "redirect:/cart";
    }

    @PostMapping("/items/{id}/quantity")
    public String updateQuantity(@AuthenticationPrincipal UserPrincipal principal,
                                 @PathVariable Integer id,
                                 @RequestParam int quantity,
                                 RedirectAttributes redirectAttributes) {
        try {
            cartService.updateQuantity(principal.getId(), id, quantity);
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/items/{id}/delete")
    public String removeItem(@AuthenticationPrincipal UserPrincipal principal,
                             @PathVariable Integer id,
                             RedirectAttributes redirectAttributes) {
        cartService.removeItem(principal.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Položka bola odstránená z košíka.");
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(@AuthenticationPrincipal UserPrincipal principal,
                            RedirectAttributes redirectAttributes) {
        cartService.clearCart(principal.getId());
        redirectAttributes.addFlashAttribute("successMessage", "Košík bol vyprázdnený.");
        return "redirect:/cart";
    }

    private String redirectTarget(String returnSlug) {
        if (returnSlug != null && !returnSlug.isBlank()) {
            return "redirect:/pizzas/" + returnSlug;
        }
        return "redirect:/cart";
    }
}