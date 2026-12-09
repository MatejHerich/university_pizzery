package com.example.university_pizzery.repository;

import com.example.university_pizzery.entity.Size;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SizeRepository extends JpaRepository<Size, Integer> {
    List<Size> findAllByOrderByDiameterCmAsc();
    boolean existsByNameIgnoreCase(String name);
}