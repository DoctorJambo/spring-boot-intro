package org.example.springbootintro.service;

import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.category.CategoryDto;
import org.example.springbootintro.exception.EntityNotFoundException;
import org.example.springbootintro.mapper.CategoryMapper;
import org.example.springbootintro.model.Category;
import org.example.springbootintro.repository.CategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryDto save(CategoryDto categoryDto) {
        Category category = categoryMapper.toModel(categoryDto);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDto(savedCategory);
    }

    @Override
    public Page<CategoryDto> getAll(Pageable pageable) {
        return categoryRepository.findAll(pageable).map(e -> categoryMapper.toDto(e));
    }

    @Override
    public CategoryDto findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("can't find group by id: " + id));
        return categoryMapper.toDto(category);
    }

    @Override
    public CategoryDto updateById(Long id, CategoryDto categoryDto) {
        Category categoryById = categoryRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "can't find category by id: " + id));
        categoryMapper.updateCategory(categoryDto, categoryById);
        categoryRepository.save(categoryById);
        return categoryMapper.toDto(categoryById);
    }

    @Override
    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }
}
