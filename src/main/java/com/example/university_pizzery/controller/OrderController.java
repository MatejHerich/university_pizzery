package com.example.university_pizzery.controller;

import com.example.university_pizzery.config.UserPrincipal;
import com.example.university_pizzery.dto.cart.CartDto;
import com.example.university_pizzery.dto.order.CheckoutForm;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.service.CartService;
import com.example.university_pizzery.service.OrderService;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

    public OrderController(OrderService orderService, CartService cartService) {
        this.orderService = orderService;
        this.cartService = cartService;
    }

    @GetMapping
    public String listOrders(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        model.addAttribute("orders", orderService.findCustomerOrders(principal.getId()));
        return "orders/index";
    }

    @GetMapping("/checkout")
    public String showCheckout(@AuthenticationPrincipal UserPrincipal principal,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        CartDto cart = cartService.getCart(principal.getId());
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Váš košík je prázdny.");
            return "redirect:/cart";
        }
        if (cart.isHasUnavailableItems()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Pred objednávkou odstráňte z košíka nedostupné položky.");
            return "redirect:/cart";
        }

        model.addAttribute("cart", cart);
        model.addAttribute("checkoutForm", orderService.prepareCheckoutForm(principal.getId()));
        return "orders/checkout";
    }

    @PostMapping("/checkout")
    public String submitOrder(@AuthenticationPrincipal UserPrincipal principal,
                              @Valid @ModelAttribute("checkoutForm") CheckoutForm form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cart", cartService.getCart(principal.getId()));
            return "orders/checkout";
        }

        try {
            Integer orderId = orderService.createOrder(principal.getId(), form);
            redirectAttributes.addFlashAttribute("successMessage", "Vaša objednávka #" + orderId + " bola úspešne odoslaná.");
            return "redirect:/orders/" + orderId;
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/{id}")
    public String showOrderDetail(@AuthenticationPrincipal UserPrincipal principal,
                                  @PathVariable Integer id,
                                  Model model) {
        model.addAttribute("order", orderService.findCustomerOrderDetail(principal.getId(), id));
        return "orders/detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
        try {
            orderService.cancelOrder(principal.getId(), id);
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka bola zrušená.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}