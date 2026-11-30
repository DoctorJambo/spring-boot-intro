package org.example.springbootintro.mapper;

import org.example.springbootintro.config.MapperConfig;
import org.example.springbootintro.dto.category.CategoryDto;
import org.example.springbootintro.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapperConfig.class)
public interface CategoryMapper {

    Category toModel(CategoryDto categoryDto);

    CategoryDto toDto(Category category);

    @Mapping(target = "id", ignore = true)
    void updateCategory(CategoryDto categoryDto, @MappingTarget Category category);
}
