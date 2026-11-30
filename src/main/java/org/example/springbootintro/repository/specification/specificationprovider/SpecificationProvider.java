package org.example.springbootintro.repository.specification.specificationprovider;

import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.domain.Specification;

public interface SpecificationProvider<T> {
    @Nullable Specification<T> getSpecification(String param);
}
