package com.example.university_pizzery.controller;

import com.example.university_pizzery.config.UserPrincipal;
import com.example.university_pizzery.dto.order.NewOrdersNotificationDto;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.service.CookOrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cook/orders")
public class CookOrderController {

    private final CookOrderService cookOrderService;

    public CookOrderController(CookOrderService cookOrderService) {
        this.cookOrderService = cookOrderService;
    }

    @GetMapping
    public String showKitchenBoard(@AuthenticationPrincipal UserPrincipal principal, Model model) {
        boolean manager = isManager(principal);
        NewOrdersNotificationDto notification = cookOrderService.getNewOrdersNotification();

        model.addAttribute("newOrders", cookOrderService.findNewOrders());
        model.addAttribute("preparingOrders", cookOrderService.findPreparingOrders(principal.getId(), manager));
        model.addAttribute("readyOrders", cookOrderService.findReadyOrders());
        model.addAttribute("initialNewCount", notification.getNewOrdersCount());
        model.addAttribute("initialLatestOrderId", notification.getLatestOrderId() != null ? notification.getLatestOrderId() : 0);
        model.addAttribute("isManager", manager);
        return "cook/orders";
    }

    @GetMapping("/new-count")
    @ResponseBody
    public NewOrdersNotificationDto checkNewOrders() {
        return cookOrderService.getNewOrdersNotification();
    }

    @PostMapping("/{id}/accept")
    public String acceptOrder(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
        try {
            cookOrderService.acceptOrder(id, principal.getId());
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka #" + id + " bola prevzatá do prípravy.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cook/orders";
    }

    @PostMapping("/{id}/ready")
    public String markAsReady(@AuthenticationPrincipal UserPrincipal principal,
                              @PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
        try {
            cookOrderService.markAsReady(id, principal.getId(), isManager(principal));
            redirectAttributes.addFlashAttribute("successMessage", "Objednávka #" + id + " je pripravená na rozvoz.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cook/orders";
    }

    private boolean isManager(UserPrincipal principal) {
        return principal.getAuthorities().stream()
                .anyMatch(auth -> "ROLE_MANAGER".equals(auth.getAuthority()));
    }
}