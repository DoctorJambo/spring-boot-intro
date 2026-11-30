package org.example.springbootintro.mapper;

import org.example.springbootintro.config.MapperConfig;
import org.example.springbootintro.dto.book.BookDto;
import org.example.springbootintro.dto.book.BookDtoWithoutCategoryIds;
import org.example.springbootintro.dto.book.CreateBookRequestDto;
import org.example.springbootintro.model.Book;
import org.example.springbootintro.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(config = MapperConfig.class)
public interface BookMapper {

    @Mapping(source = "categories", target = "categoryIds", qualifiedByName = "categoriesToIds")
    BookDto toDto(Book book);

    @Mapping(source = "categoryIds", target = "categories", qualifiedByName = "categoriesByIds")
    Book toBook(CreateBookRequestDto bookRequestDto);

    @Mapping(source = "categoryIds", target = "categories", qualifiedByName = "categoriesByIds")
    @Mapping(target = "id", ignore = true)
    void updateBook(CreateBookRequestDto dto, @MappingTarget Book book);

    BookDtoWithoutCategoryIds toDtoWithoutCategories(Book book);

    @Named("categoriesByIds")
    default Set<Category> categoriesByIds(List <Long> ids) {
        if (ids == null) {
            return null;
        }
        return ids.stream()
                .map(id -> new Category(id))
                .collect(Collectors.toSet());
    }

    @Named("categoriesToIds")
    default List<Long> categoriesToIds(Set<Category> categories) {
        if (categories == null) {
            return null;
        }
        return categories.stream()
                .map(c -> c.getId())
                .toList();
    }
}
