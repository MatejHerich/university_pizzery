package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.manage.TagDto;
import com.example.university_pizzery.dto.manage.TagForm;
import com.example.university_pizzery.entity.Pizza;
import com.example.university_pizzery.entity.Tag;
import com.example.university_pizzery.exception.DuplicateNameException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.TagRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Service
@PreAuthorize("hasAnyRole('COOK', 'MANAGER')")
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<TagDto> findAll() {
        return tagRepository.findAllByOrderByNameAsc().stream()
                .map(TagDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagForm getEditForm(Integer id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Tag", id));
        return TagForm.from(tag);
    }

    @Transactional
    public void create(TagForm form) {
        String name = form.getName().trim();
        if (tagRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("Tag s názvom \"" + name + "\" už existuje.");
        }

        tagRepository.save(new Tag(name));
    }

    @Transactional
    public void update(Integer id, TagForm form) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Tag", id));

        String name = form.getName().trim();
        if (tagRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateNameException("Tag s názvom \"" + name + "\" už existuje.");
        }

        tag.setName(name);
        tagRepository.save(tag);
    }

    @Transactional
    public void delete(Integer id) {
        Tag tag = tagRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Tag", id));

        for (Pizza pizza : new HashSet<>(tag.getPizzas())) {
            pizza.getTags().remove(tag);
        }

        tagRepository.delete(tag);
    }
}