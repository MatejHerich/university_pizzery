package com.example.university_pizzery.dto.manage;

import com.example.university_pizzery.entity.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TagForm {

    @NotBlank(message = "Názov tagu je povinný.")
    @Size(max = 25, message = "Názov tagu môže mať najviac 25 znakov.")
    private String name;

    public static TagForm from(Tag tag) {
        TagForm form = new TagForm();
        form.setName(tag.getName());
        return form;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}