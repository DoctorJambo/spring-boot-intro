package org.example.springbootintro.service;

import jakarta.validation.Valid;
import org.example.springbootintro.dto.category.CategoryDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CategoryService {
    CategoryDto save(@Valid CategoryDto categoryDto);

    Page<CategoryDto> getAll(Pageable pageable);

    CategoryDto findById(Long id);

    CategoryDto updateById(Long id, @Valid CategoryDto categoryDto);

    void deleteById(Long id);
}
