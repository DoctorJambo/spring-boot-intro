package org.example.springbootintro.repository.specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.example.springbootintro.dto.book.BookSearchParametersDto;
import org.example.springbootintro.model.Book;
import org.example.springbootintro.repository.specification.specificationprovider.impl.AuthorPartSpecification;
import org.example.springbootintro.repository.specification.specificationprovider.impl.IsbnPartSpecification;
import org.example.springbootintro.repository.specification.specificationprovider.impl.TitlePartSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookSpecificationBuilder implements SpecificationBuilder<Book> {
    private final TitlePartSpecification titlePartSpecification;
    private final AuthorPartSpecification authorSpecification;
    private final IsbnPartSpecification isbnPartSpecification;

    @Override
    public Specification<Book> build(BookSearchParametersDto params) {
        List<Specification<Book>> specifications = new ArrayList<>();

        specifications.add(titlePartSpecification.getSpecification(params.titlePart()));
        specifications.add(authorSpecification.getSpecification(params.authorPart()));
        specifications.add(isbnPartSpecification.getSpecification(params.isbnPart()));

        return Specification.allOf(specifications.stream().filter(Objects::nonNull).toList());
    }
}
