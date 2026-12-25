package com.example.university_pizzery.service;

import com.example.university_pizzery.dto.manage.PizzaForm;
import com.example.university_pizzery.dto.pizza.IngredientDto;
import com.example.university_pizzery.dto.pizza.PizzaDetailDto;
import com.example.university_pizzery.dto.pizza.PizzaSizeDto;
import com.example.university_pizzery.entity.Ingredient;
import com.example.university_pizzery.entity.Pizza;
import com.example.university_pizzery.entity.PizzaIngredient;
import com.example.university_pizzery.entity.PizzaSize;
import com.example.university_pizzery.entity.Size;
import com.example.university_pizzery.entity.Tag;
import com.example.university_pizzery.exception.BusinessRuleException;
import com.example.university_pizzery.exception.DuplicateNameException;
import com.example.university_pizzery.exception.ObjectNotFoundException;
import com.example.university_pizzery.repository.IngredientRepository;
import com.example.university_pizzery.repository.PizzaIngredientRepository;
import com.example.university_pizzery.repository.PizzaRepository;
import com.example.university_pizzery.repository.PizzaSizeRepository;
import com.example.university_pizzery.repository.SizeRepository;
import com.example.university_pizzery.repository.TagRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@PreAuthorize("hasAnyRole('COOK', 'MANAGER')")
public class ManagePizzaService {

    private final PizzaRepository pizzaRepository;
    private final SizeRepository sizeRepository;
    private final PizzaSizeRepository pizzaSizeRepository;
    private final IngredientRepository ingredientRepository;
    private final PizzaIngredientRepository pizzaIngredientRepository;
    private final TagRepository tagRepository;

    public ManagePizzaService(PizzaRepository pizzaRepository,
                              SizeRepository sizeRepository,
                              PizzaSizeRepository pizzaSizeRepository,
                              IngredientRepository ingredientRepository,
                              PizzaIngredientRepository pizzaIngredientRepository,
                              TagRepository tagRepository) {
        this.pizzaRepository = pizzaRepository;
        this.sizeRepository = sizeRepository;
        this.pizzaSizeRepository = pizzaSizeRepository;
        this.ingredientRepository = ingredientRepository;
        this.pizzaIngredientRepository = pizzaIngredientRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public List<PizzaDetailDto> findAllForAdmin() {
        return pizzaRepository.findAllByOrderByDeletedAtAscNameAsc().stream()
                .map(pizza -> {
                    List<PizzaSizeDto> sizes = pizzaSizeRepository
                            .findByPizzaIdOrderBySizeDiameterCmAsc(pizza.getId()).stream()
                            .map(PizzaSizeDto::from)
                            .toList();
                    List<IngredientDto> ingredients = pizzaIngredientRepository
                            .findByPizzaId(pizza.getId()).stream()
                            .map(pi -> IngredientDto.from(pi.getIngredient()))
                            .toList();
                    return PizzaDetailDto.from(pizza, sizes, ingredients);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Size> findAllSizes() {
        return sizeRepository.findAllByOrderByDiameterCmAsc();
    }

    @Transactional(readOnly = true)
    public PizzaForm createEmptyForm() {
        PizzaForm form = new PizzaForm();
        for (Size size : sizeRepository.findAllByOrderByDiameterCmAsc()) {
            form.getSizePrices().put(size.getId(), null);
        }
        return form;
    }

    @Transactional(readOnly = true)
    public PizzaForm getEditForm(Integer id) {
        Pizza pizza = pizzaRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", id));

        PizzaForm form = new PizzaForm();
        form.setName(pizza.getName());
        form.setDescription(pizza.getDescription());
        form.setSlug(pizza.getSlug());
        form.setImageUrl(pizza.getImageUrl());

        form.setIngredientIds(
                pizzaIngredientRepository.findByPizzaId(pizza.getId()).stream()
                        .map(pi -> pi.getIngredient().getId())
                        .toList()
        );

        form.setTagIds(
                pizza.getTags().stream()
                        .map(Tag::getId)
                        .toList()
        );

        Map<Integer, PizzaSize> existingSizes = pizzaSizeRepository
                .findByPizzaIdOrderBySizeDiameterCmAsc(pizza.getId()).stream()
                .collect(Collectors.toMap(ps -> ps.getSize().getId(), ps -> ps));

        for (Size size : sizeRepository.findAllByOrderByDiameterCmAsc()) {
            PizzaSize existing = existingSizes.get(size.getId());
            BigDecimal price = (existing != null && Boolean.TRUE.equals(existing.getActive()))
                    ? existing.getPrice()
                    : null;
            form.getSizePrices().put(size.getId(), price);
        }

        return form;
    }

    @Transactional
    public void create(PizzaForm form) {
        validateBusinessRules(form);
        String slug = resolveSlug(form);

        if (pizzaRepository.existsBySlug(slug)) {
            throw new DuplicateNameException("Pizza so slugom \"" + slug + "\" už existuje.");
        }

        Pizza pizza = new Pizza();
        applyBasicFields(pizza, form, slug);
        pizza = pizzaRepository.save(pizza);

        syncIngredients(pizza, form.getIngredientIds());
        syncSizes(pizza, form.getSizePrices());
    }

    @Transactional
    public void update(Integer id, PizzaForm form) {
        Pizza pizza = pizzaRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", id));

        validateBusinessRules(form);
        String slug = resolveSlug(form);

        if (pizzaRepository.existsBySlugAndIdNot(slug, id)) {
            throw new DuplicateNameException("Pizza so slugom \"" + slug + "\" už existuje.");
        }

        applyBasicFields(pizza, form, slug);
        pizzaRepository.save(pizza);

        syncIngredients(pizza, form.getIngredientIds());
        syncSizes(pizza, form.getSizePrices());
    }

    @Transactional
    public void softDelete(Integer id) {
        Pizza pizza = pizzaRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", id));

        if (!pizza.isDeleted()) {
            pizza.setDeletedAt(LocalDateTime.now());
            pizzaRepository.save(pizza);
        }
    }

    @Transactional
    public void restore(Integer id) {
        Pizza pizza = pizzaRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Pizza", id));

        if (pizza.isDeleted()) {
            pizza.setDeletedAt(null);
            pizzaRepository.save(pizza);
        }
    }

    private void validateBusinessRules(PizzaForm form) {
        String imageUrl = form.getImageUrl().trim();
        boolean validImage = imageUrl.startsWith("/images/")
                || imageUrl.startsWith("http://")
                || imageUrl.startsWith("https://");
        if (!validImage) {
            throw new BusinessRuleException("URL obrázka musí začínať na /images/, http:// alebo https://.");
        }

        List<BigDecimal> activePrices = form.getSizePrices().values().stream()
                .filter(price -> price != null)
                .toList();

        if (activePrices.isEmpty()) {
            throw new BusinessRuleException("Zadajte cenu aspoň pre jednu veľkosť pizze.");
        }

        for (BigDecimal price : activePrices) {
            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("Cena pizze musí byť väčšia ako 0 €.");
            }
            if (price.compareTo(new BigDecimal("999.99")) > 0) {
                throw new BusinessRuleException("Cena pizze nesmie presiahnuť 999,99 €.");
            }
        }
    }

    private void applyBasicFields(Pizza pizza, PizzaForm form, String slug) {
        pizza.setName(form.getName().trim());
        pizza.setDescription(
                form.getDescription() != null && !form.getDescription().isBlank()
                        ? form.getDescription().trim()
                        : null
        );
        pizza.setSlug(slug);
        pizza.setImageUrl(form.getImageUrl().trim());

        Set<Tag> tags = form.getTagIds().isEmpty()
                ? new HashSet<>()
                : new HashSet<>(tagRepository.findAllById(form.getTagIds()));
        pizza.setTags(tags);
    }

    private void syncIngredients(Pizza pizza, List<Integer> selectedIds) {
        Set<Integer> targetIds = new HashSet<>(selectedIds);
        List<PizzaIngredient> existing = pizzaIngredientRepository.findByPizzaId(pizza.getId());

        List<PizzaIngredient> toRemove = existing.stream()
                .filter(pi -> !targetIds.contains(pi.getIngredient().getId()))
                .toList();
        if (!toRemove.isEmpty()) {
            pizzaIngredientRepository.deleteAll(toRemove);
            pizzaIngredientRepository.flush();
        }

        Set<Integer> existingIds = existing.stream()
                .map(pi -> pi.getIngredient().getId())
                .collect(Collectors.toSet());

        List<Integer> toAddIds = targetIds.stream()
                .filter(id -> !existingIds.contains(id))
                .toList();

        if (!toAddIds.isEmpty()) {
            List<Ingredient> ingredients = ingredientRepository.findAllById(toAddIds);
            List<PizzaIngredient> newLinks = ingredients.stream()
                    .map(ing -> new PizzaIngredient(pizza, ing))
                    .toList();
            pizzaIngredientRepository.saveAll(newLinks);
        }
    }

    private void syncSizes(Pizza pizza, Map<Integer, BigDecimal> sizePrices) {
        for (Size size : sizeRepository.findAllByOrderByDiameterCmAsc()) {
            BigDecimal price = sizePrices.get(size.getId());
            Optional<PizzaSize> existingOpt = pizzaSizeRepository
                    .findByPizzaIdAndSizeId(pizza.getId(), size.getId());

            if (price != null) {
                if (existingOpt.isPresent()) {
                    PizzaSize ps = existingOpt.get();
                    ps.setActive(true);
                    ps.setPrice(price);
                    pizzaSizeRepository.save(ps);
                } else {
                    pizzaSizeRepository.save(new PizzaSize(pizza, size, price, true));
                }
            } else if (existingOpt.isPresent()) {
                PizzaSize ps = existingOpt.get();
                ps.setActive(false);
                pizzaSizeRepository.save(ps);
            }
        }
    }

    private String resolveSlug(PizzaForm form) {
        String source = (form.getSlug() != null && !form.getSlug().isBlank())
                ? form.getSlug()
                : form.getName();

        String normalized = Normalizer.normalize(source.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");

        if (normalized.isBlank()) {
            throw new BusinessRuleException("Zo zadaného názvu alebo slugu sa nepodarilo vytvoriť platný URL slug.");
        }
        return normalized;
    }
}