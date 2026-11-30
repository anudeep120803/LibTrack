
package com.libtrack.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.libtrack.backend.entity.Category;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(
            String name,
            Long id
    );
}
