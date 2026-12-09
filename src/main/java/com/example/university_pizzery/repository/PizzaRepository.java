package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface PizzaRepository extends JpaRepository<Pizza, Integer> {

    List<Pizza> findByDeletedAtIsNullOrderByNameAsc();

    List<Pizza> findAllByOrderByDeletedAtAscNameAsc();

    Optional<Pizza> findBySlugAndDeletedAtIsNull(String slug);

    Optional<Pizza> findBySlug(String slug);

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Integer id);

    @Query("""
        SELECT DISTINCT p FROM Pizza p
        LEFT JOIN p.tags t
        WHERE p.deletedAt IS NULL
          AND (:keyword IS NULL OR :keyword = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:tagId IS NULL OR t.id = :tagId)
        ORDER BY p.name ASC
    """)
    List<Pizza> searchActivePizzas(@Param("keyword") String keyword, @Param("tagId") Integer tagId);
}