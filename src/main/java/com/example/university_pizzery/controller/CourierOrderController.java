package com.example.university_pizzery.controller;

import com.example.university_pizzery.config.UserPrincipal;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.service.CourierOrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courier/orders")
public class CourierOrderController {

    private final CourierOrderService courierOrderService;

    public CourierOrderController(CourierOrderService courierOrderService) {
        this.courierOrderService = courierOrderService;
    }

    @GetMapping
    public String showCourierBoard(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        boolean manager = isManager(principal);

        model.addAttribute("readyOrders", courierOrderService.findReadyOrders());
        model.addAttribute("deliveringOrders", courierOrderService.findDeliveringOrders(principal.getId(), manager));
        model.addAttribute("deliveredOrders", courierOrderService.findRecentlyDeliveredOrders(principal.getId(), manager));
        model.addAttribute("isManager", manager);
        return "courier/orders";
    }

    @PostMapping("/{id}/pickup")
    public String pickUpOrder(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
        try {
            courierOrderService.pickUpOrder(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka #" + id + " bola prevzatá na rozvoz.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/courier/orders";
    }

    @PostMapping("/{id}/deliver")
    public String markAsDelivered(@AuthenticationPrincipal UserPrincipal principal,
                                  @PathVariable Integer id,
                                  RedirectAttributes redirectAttributes) {
        try {
            courierOrderService.markAsDelivered(id, principal.getId(), isManager(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka #" + id + " bola označená ako doručená.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/courier/orders";
    }

    private boolean isManager(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_MANAGER".equals(auth.getAuthority()));
    }
}