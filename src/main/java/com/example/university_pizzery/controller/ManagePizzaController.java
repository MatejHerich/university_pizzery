package com.example.university_pizzery.controller;

import com.example.university_pizzery.dto.manage.PizzaForm;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.DuplicateNameException;
import com.example.university_pizzery.service.IngredientService;
import com.example.university_pizzery.service.ManagePizzaService;
import com.example.university_pizzery.service.TagService;
import jakarta.validation.Valid;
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
@RequestMapping("/manage/pizzas")
public class ManagePizzaController {

    private final ManagePizzaService managePizzaService;
    private final IngredientService ingredientService;
    private final TagService tagService;

    public ManagePizzaController(ManagePizzaService managePizzaService,
                                 IngredientService ingredientService,
                                 TagService tagService) {
        this.managePizzaService = managePizzaService;
        this.ingredientService = ingredientService;
        this.tagService = tagService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("pizzas", managePizzaService.findAllForAdmin());
        return "manage/pizzas";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("pizzaForm", managePizzaService.createEmptyForm());
        populateReferenceData(model);
        return "manage/pizza-form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("pizzaForm") PizzaForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            return "manage/pizza-form";
        }

        try {
            managePizzaService.create(form);
        } catch (DuplicateNameException e) {
            bindingResult.rejectValue("slug", "slug.duplicate", e.getMessage());
            populateReferenceData(model);
            return "manage/pizza-form";
        } catch (BusinessRuleException e) {
            model.addAttribute("errorMessage", e.getMessage());
            populateReferenceData(model);
            return "manage/pizza-form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Pizza bola úspešne pridaná do ponuky.");
        return "redirect:/manage/pizzas";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("pizzaForm", managePizzaService.getEditForm(id));
        model.addAttribute("editingId", id);
        populateReferenceData(model);
        return "manage/pizza-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("pizzaForm") PizzaForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("editingId", id);
            populateReferenceData(model);
            return "manage/pizza-form";
        }

        try {
            managePizzaService.update(id, form);
        } catch (DuplicateNameException e) {
            bindingResult.rejectValue("slug", "slug.duplicate", e.getMessage());
            model.addAttribute("editingId", id);
            populateReferenceData(model);
            return "manage/pizza-form";
        } catch (BusinessRuleException e) {
            model.addAttribute("editingId", id);
            model.addAttribute("errorMessage", e.getMessage());
            populateReferenceData(model);
            return "manage/pizza-form";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Zmeny pizze boli uložené.");
        return "redirect:/manage/pizzas";
    }

    @PostMapping("/{id}/delete")
    public String softDelete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        managePizzaService.softDelete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Pizza bola vyradená z ponuky.");
        return "redirect:/manage/pizzas";
    }

    @PostMapping("/{id}/restore")
    public String restore(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        managePizzaService.restore(id);
        redirectAttributes.addFlashAttribute("successMessage", "Pizza bola opätovne zaradená do ponuky.");
        return "redirect:/manage/pizzas";
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("allSizes", managePizzaService.findAllSizes());
        model.addAttribute("allIngredients", ingredientService.findAll());
        model.addAttribute("allTags", tagService.findAll());
    }
}