package org.example.springbootintro.repository;

import org.example.springbootintro.model.Book;
import org.example.springbootintro.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Book> findAllByCategoryId(Long categoryId);
}
