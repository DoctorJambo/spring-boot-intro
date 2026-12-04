package org.example.springbootintro.repository.specification.specificationprovider.impl;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.example.springbootintro.model.Book;
import org.example.springbootintro.repository.specification.specificationprovider.SpecificationProvider;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class AuthorPartSpecification implements SpecificationProvider<Book> {
    private static final String AUTHOR = "author";

    @Override
    public Specification<Book> getSpecification(String param) {

        if (param == null || param.isBlank()) {
            return null;
        }

        return new Specification<Book>() {
            @Override
            public Predicate toPredicate(
                    @NonNull Root<Book> root,
                    @NonNull CriteriaQuery<?> query,
                    @NonNull CriteriaBuilder cb) {
                return cb.like(root.get(AUTHOR), "%" + param + "%");
            }
        };
    }
}
