package org.example.springbootintro.service;

import org.example.springbootintro.dto.category.CategoryDto;
import org.example.springbootintro.dto.category.CreateCategoryDto;
import org.example.springbootintro.exception.EntityNotFoundException;
import org.example.springbootintro.mapper.CategoryMapper;
import org.example.springbootintro.model.Category;
import org.example.springbootintro.repository.CategoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {
    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    @DisplayName("""
            update category by id with valid input parameters
            """)
    public void update_validRequestDtoAndValidId_ReturnCateGoryDto() {
        Long categoryId = 1L;

        CreateCategoryDto createCategoryDto = new CreateCategoryDto();
        createCategoryDto.setName("fantasy");

        Category category = new Category();
        category.setId(categoryId);
        category.setName("history");

        CategoryDto expected = new CategoryDto();
        expected.setId(categoryId);
        expected.setName("fantasy");

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(categoryMapper.toDto(category)).thenReturn(expected);

        CategoryDto actual = categoryService.update(categoryId, createCategoryDto);

        assertEquals(expected, actual);

        InOrder inOrder = inOrder(categoryRepository, categoryMapper);
        inOrder.verify(categoryRepository).findById(categoryId);
        inOrder.verify(categoryMapper).updateCategory(createCategoryDto, category);
        inOrder.verify(categoryRepository).save(category);
        inOrder.verify(categoryMapper).toDto(category);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("""
            get category by id with valid id
            """)
    public void getById_validId_ReturnCategoryDto() {
        Long categoryId = 1L;

        Category category = new Category();
        category.setId(categoryId);
        category.setName("fantasy");

        CategoryDto expected = new CategoryDto();
        expected.setId(categoryId);
        expected.setName("fantasy");

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));
        when(categoryMapper.toDto(category)).thenReturn(expected);

        CategoryDto actual = categoryService.getById(categoryId);

        assertEquals(expected, actual);

        verify(categoryRepository, times(1)).findById(categoryId);
        verify(categoryMapper, times(1)).toDto(category);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("""
            save category with valid request dto
            """)
    public void save_validRequestDto_ReturnCategoryDto() {
        CreateCategoryDto createCategoryDto = new CreateCategoryDto();
        createCategoryDto.setName("fantasy");

        Category category = new Category();
        category.setName("fantasy");

        Category savedCategory = new Category();
        savedCategory.setId(1L);
        savedCategory.setName("fantasy");

        CategoryDto expected = new CategoryDto();
        expected.setId(1L);
        expected.setName("fantasy");

        when(categoryMapper.toEntity(createCategoryDto)).thenReturn(category);
        when(categoryRepository.save(category)).thenReturn(savedCategory);
        when(categoryMapper.toDto(savedCategory)).thenReturn(expected);

        CategoryDto actual = categoryService.save(createCategoryDto);

        assertEquals(expected, actual);

        verify(categoryMapper, times(1)).toEntity(createCategoryDto);
        verify(categoryRepository, times(1)).save(category);
        verify(categoryMapper, times(1)).toDto(savedCategory);
        verifyNoMoreInteractions(categoryRepository, categoryMapper);
    }

    @Test
    @DisplayName("""
            get category by non-existing id should throw EntityNotFoundException
            """)
    public void getById_nonExistingId_ThrowsEntityNotFoundException() {
        Long categoryId = 100L;

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> categoryService.getById(categoryId));

        assertEquals("Can't find category by id: " + categoryId, exception.getMessage());

        verify(categoryRepository, times(1)).findById(categoryId);
        verifyNoMoreInteractions(categoryRepository);
        verifyNoInteractions(categoryMapper);
    }

    @Test
    @DisplayName("""
            update category by non-existing id should throw EntityNotFoundException
            """)
    public void update_nonExistingId_ThrowsEntityNotFoundException() {
        Long categoryId = 100L;

        CreateCategoryDto createCategoryDto = new CreateCategoryDto();
        createCategoryDto.setName("fantasy");

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(EntityNotFoundException.class,
                () -> categoryService.update(categoryId, createCategoryDto));

        assertEquals("Can't find category by id: " + categoryId, exception.getMessage());

        verify(categoryRepository, times(1)).findById(categoryId);
        verifyNoMoreInteractions(categoryRepository);
        verifyNoInteractions(categoryMapper);
    }
 }
