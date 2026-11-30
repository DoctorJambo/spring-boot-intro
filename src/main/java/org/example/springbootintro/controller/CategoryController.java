package org.example.springbootintro.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.book.BookDto;
import org.example.springbootintro.dto.category.CategoryDto;
import org.example.springbootintro.model.Book;
import org.example.springbootintro.service.CategoryService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "user management", description = "Endpoint for user's authentication")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryDto createCategory(CategoryDto categoryDto) {
        return
    }
    public List getAll() {

    }
    public CategoryDto getCategoryById(Long id) {

    }
    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {

    }
    public void deleteCategory(Long id) {

    }

    @RequestMapping("/{id}/books")
    public Page<BookDto> getBooksByCategoryId(@PathVariable Long id) {
        categoryService.findAllByCategoryId(id);
    }
}
