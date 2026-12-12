package org.example.springbootintro.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.example.springbootintro.model.Book;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Test
    @DisplayName("Find all books by existing category id")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_CategoryIsExist_ReturnListOfBooks() {
        Long categoryId = 1L;

        List<String> actual = bookRepository
                .findAllByCategoryId(categoryId, Pageable.unpaged(Sort.by("title")))
                .getContent().stream()
                .map(Book::getTitle)
                .toList();

        assertEquals(2, actual.size());
        assertEquals(List.of("History of Ukraine", "World History"), actual);
    }

    @Test
    @DisplayName("Find all books by category id without books returns empty page")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_CategoryWithoutBooks_ReturnEmptyPage() {
        Long categoryId = 3L;

        Page<Book> actual = bookRepository.findAllByCategoryId(categoryId, Pageable.unpaged());

        assertEquals(0, actual.getTotalElements());
    }

    @Test
    @DisplayName("Find all books by non-existing category id returns empty page")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_CategoryNotExist_ReturnEmptyPage() {
        Long categoryId = 100L;

        Page<Book> actual = bookRepository.findAllByCategoryId(categoryId, Pageable.unpaged());

        assertEquals(0, actual.getTotalElements());
    }

    @Test
    @DisplayName("Find all books by null category id returns empty page")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_NullCategoryId_ReturnEmptyPage() {
        Page<Book> actual = bookRepository.findAllByCategoryId(null, Pageable.unpaged());

        assertEquals(0, actual.getTotalElements());
    }

    @Test
    @DisplayName("Find all books by category id on empty database returns empty page")
    public void findAllByCategoryId_EmptyDatabase_ReturnEmptyPage() {
        Long categoryId = 1L;

        Page<Book> actual = bookRepository.findAllByCategoryId(categoryId, Pageable.unpaged());

        assertEquals(0, actual.getTotalElements());
    }

    @Test
    @DisplayName("Soft-deleted book is not returned by category id")
    @Sql(scripts = {
            "classpath:database/books/add-books-with-categories.sql",
            "classpath:database/books/add-soft-deleted-book.sql"},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_CategoryHasSoftDeletedBook_ExcludeDeletedBook() {
        Long categoryId = 1L;

        Page<Book> actual = bookRepository.findAllByCategoryId(categoryId, Pageable.unpaged());

        assertEquals(2, actual.getTotalElements());

        boolean historyBookIsDeleted = actual.getContent().stream()
                .noneMatch(book -> book.getTitle().equals("Deleted History Book"));

        assertTrue(historyBookIsDeleted);
    }

    @Test
    @DisplayName("Book in multiple categories is returned once for each of its categories")
    @Sql(scripts = {
            "classpath:database/books/add-books-with-categories.sql",
            "classpath:database/books/add-book-in-multiple-categories.sql"},
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_BookInMultipleCategories_ReturnBookInEachCategory() {
        List<String> historyBook = bookRepository
                .findAllByCategoryId(1L, Pageable.unpaged(Sort.by("title")))
                .getContent().stream()
                .map(Book::getTitle)
                .toList();

        List<String> fictionBook = bookRepository
                .findAllByCategoryId(2L, Pageable.unpaged(Sort.by("title")))
                .getContent().stream()
                .map(Book::getTitle)
                .toList();

        assertEquals(
                List.of("Historical Fiction", "History of Ukraine", "World History"),
                historyBook);

        assertEquals(List.of("Dune", "Historical Fiction"), fictionBook);
    }

    @Test
    @DisplayName("Find all books by category id returns empty content for page out of range")
    @Sql(scripts = "classpath:database/books/add-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
    @Sql(scripts = "classpath:database/books/remove-books-with-categories.sql",
            executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    public void findAllByCategoryId_PageOutOfRange_ReturnEmptyContent() {
        Long categoryId = 1L;

        Page<Book> actual = bookRepository
                .findAllByCategoryId(categoryId, PageRequest.of(5, 10));

        assertTrue(actual.getContent().isEmpty());

        assertEquals(2, actual.getTotalElements());
    }
}
