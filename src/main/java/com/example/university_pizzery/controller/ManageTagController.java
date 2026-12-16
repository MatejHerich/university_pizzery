package com.example.university_pizzery.controller;

import com.example.university_pizzery.dto.manage.TagForm;
import com.example.university_pizzery.exception.DuplicateNameException;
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
@RequestMapping("/manage/tags")
public class ManageTagController {

    private final TagService tagService;

    public ManageTagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("tagForm", new TagForm());
        return "manage/tags";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        model.addAttribute("tags", tagService.findAll());
        model.addAttribute("tagForm", tagService.getEditForm(id));
        model.addAttribute("editingId", id);
        return "manage/tags";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("tagForm") TagForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tags", tagService.findAll());
            return "manage/tags";
        }

        try {
            tagService.create(form);
        } catch (DuplicateNameException e) {
            bindingResult.rejectValue("name", "name.duplicate", e.getMessage());
            model.addAttribute("tags", tagService.findAll());
            return "manage/tags";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Tag bol pridaný.");
        return "redirect:/manage/tags";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Integer id,
                         @Valid @ModelAttribute("tagForm") TagForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tags", tagService.findAll());
            model.addAttribute("editingId", id);
            return "manage/tags";
        }

        try {
            tagService.update(id, form);
        } catch (DuplicateNameException e) {
            bindingResult.rejectValue("name", "name.duplicate", e.getMessage());
            model.addAttribute("tags", tagService.findAll());
            model.addAttribute("editingId", id);
            return "manage/tags";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Tag bol upravený.");
        return "redirect:/manage/tags";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        tagService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Tag bol odstránený.");
        return "redirect:/manage/tags";
    }
}