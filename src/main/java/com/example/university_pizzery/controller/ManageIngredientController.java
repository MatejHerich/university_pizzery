package com.example.university_pizzery.controller;

import com.example.university_pizzery.dto.manage.IngredientForm;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.DuplicateNameException;
import com.example.university_pizzery.service.IngredientService;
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
@RequestMapping("/manage/ingredients")
public class ManageIngredientController {

    private final IngredientService ingredientService;

    public ManageIngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("ingredients", ingredientService.findAll());
        model.addAttribute("ingredientForm", new IngredientForm());
        return "manage/ingredients";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("ingredients", ingredientService.findAll());
        model.addAttribute("ingredientForm", ingredientService.getEditForm(id));
        model.addAttribute("editingId", id);
        return "manage/ingredients";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("ingredientForm") IngredientForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("ingredients", ingredientService.findAll());
            return "manage/ingredients";
        }

        try {
            ingredientService.create(form);
        } catch (DuplicateNameException e) {
            bindingResult.rejectValue("name", "name.duplicate", e.getMessage());
            model.addAttribute("ingredients", ingredientService.findAll());
            return "manage/ingredients";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola pridaná.");
        return "redirect:/manage/ingredients";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("ingredientForm") IngredientForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("ingredients", ingredientService.findAll());
            model.addAttribute("editingId", id);
            return "manage/ingredients";
        }

        try {
            ingredientService.update(id, form);
        } catch (DuplicateNameException e) {
            bindingResult.rejectValue("name", "name.duplicate", e.getMessage());
            model.addAttribute("ingredients", ingredientService.findAll());
            model.addAttribute("editingId", id);
            return "manage/ingredients";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola upravená.");
        return "redirect:/manage/ingredients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        try {
            ingredientService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ingrediencia bola odstránená.");
        } catch (BusinessRuleException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/manage/ingredients";
    }
}