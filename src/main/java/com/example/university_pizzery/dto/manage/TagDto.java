package com.example.university_pizzery.dto.manage;

import com.example.university_pizzery.entity.Tag;

public class TagDto {

    private final Integer id;
    private final String name;

    public TagDto(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public static TagDto from(Tag tag) {
        return new TagDto(tag.getId(), tag.getName());
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}