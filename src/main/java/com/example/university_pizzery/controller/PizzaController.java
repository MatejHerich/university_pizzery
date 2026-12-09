package com.example.university_pizzery.controller;

import com.example.university_pizzery.dto.pizza.PizzaDetailDto;
import com.example.university_pizzery.service.PizzaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PizzaController {

    private final PizzaService pizzaService;

    public PizzaController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }

    @GetMapping({"/", "/pizzas"})
    public String listPizzas(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) Integer tagId,
                             Model model) {
        model.addAttribute("pizzas", pizzaService.findActivePizzas(keyword, tagId));
        model.addAttribute("tags", pizzaService.findAllTags());
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("selectedTagId", tagId);
        return "pizza/index";
    }

    @GetMapping("/pizzas/{slug}")
    public String showPizzaDetail(@PathVariable String slug, Model model) {
        PizzaDetailDto pizza = pizzaService.findActivePizzaDetailBySlug(slug);
        model.addAttribute("pizza", pizza);
        return "pizza/detail";
    }
}