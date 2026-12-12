package org.example.springbootintro.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.example.springbootintro.dto.book.BookDto;
import org.example.springbootintro.dto.book.BookDtoWithoutCategoryIds;
import org.example.springbootintro.dto.book.BookSearchParametersDto;
import org.example.springbootintro.dto.book.CreateBookRequestDto;
import org.example.springbootintro.mapper.BookMapper;
import org.example.springbootintro.model.Book;
import org.example.springbootintro.model.Category;
import org.example.springbootintro.repository.BookRepository;
import org.example.springbootintro.repository.specification.BookSpecificationBuilder;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private BookSpecificationBuilder bookSpecificationBuilder;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    @DisplayName("""
            saving of user with valid requestDto should return bookDto
            """)
    public void save_WithValidCreateBookRequestDto_ReturnsBookDto() {
        CreateBookRequestDto createBookRequestDto = new CreateBookRequestDto();
        createBookRequestDto.setTitle("Title");
        createBookRequestDto.setAuthor("Bob");
        createBookRequestDto.setIsbn("123456");
        createBookRequestDto.setPrice(BigDecimal.valueOf(34.5));
        createBookRequestDto.setCategoryIds(List.of(2L));

        BookDto expected = new BookDto();
        expected.setId(1L);
        expected.setTitle("Title");
        expected.setAuthor("Bob");
        expected.setIsbn("123456");
        expected.setPrice(BigDecimal.valueOf(34.5));
        expected.setCategoryIds(List.of(2L));

        Category category = new Category();
        category.setId(2L);
        category.setName("Drama");
        category.setDescription("cool");

        Book book = new Book();
        book.setTitle("Title");
        book.setAuthor("Bob");
        book.setIsbn("123456");
        book.setPrice(BigDecimal.valueOf(34.5));
        book.setCategories(Set.of(category));

        Book savedBook = new Book();
        savedBook.setId(1L);
        savedBook.setTitle("Title");
        savedBook.setAuthor("Bob");
        savedBook.setIsbn("123456");
        savedBook.setPrice(BigDecimal.valueOf(34.5));
        savedBook.setCategories(Set.of(category));

        when(bookMapper.toEntity(createBookRequestDto)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(savedBook);
        when(bookMapper.toDto(savedBook)).thenReturn(expected);

        BookDto actual = bookService.save(createBookRequestDto);

        assertEquals(expected, actual);

        verify(bookMapper, times(1)).toEntity(createBookRequestDto);
        verify(bookRepository, times(1)).save(book);
        verify(bookMapper, times(1)).toDto(savedBook);
        verifyNoMoreInteractions(bookRepository, bookMapper);
    }

    @Test
    @DisplayName("""
            in search method return a page of matching BookDto
            with valid input parameters
            """)
    public void search_WithValidParameters_ReturnsPageOfBookDto() {
        Category category = new Category();
        category.setId(2L);
        category.setName("Drama");
        category.setDescription("cool");

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Title");
        book.setAuthor("Bob");
        book.setIsbn("123456");
        book.setPrice(BigDecimal.valueOf(34.5));
        book.setCategories(Set.of(category));

        BookDto bookDto = new BookDto();
        bookDto.setId(1L);
        bookDto.setTitle("Title");
        bookDto.setAuthor("Bob");
        bookDto.setIsbn("123456");
        bookDto.setPrice(BigDecimal.valueOf(34.5));
        bookDto.setCategoryIds(List.of(2L));

        BookSearchParametersDto bookSearchParametersDto = new BookSearchParametersDto(
                "tit", "bo", "234");

        Pageable pageable = PageRequest.of(0, 10);

        Specification<Book> specification = new Specification<Book>() {
            @Override
            public @Nullable Predicate toPredicate(
                    Root<Book> root,
                    CriteriaQuery<?> query,
                    CriteriaBuilder criteriaBuilder) {
                return null;
            }
        };

        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        when(bookSpecificationBuilder.build(bookSearchParametersDto)).thenReturn(specification);
        when(bookRepository.findAll(specification, pageable)).thenReturn(bookPage);
        when(bookMapper.toDto(book)).thenReturn(bookDto);

        Page<BookDto> actual = bookService.search(bookSearchParametersDto, pageable);

        assertEquals(1, actual.getTotalElements());
        assertEquals(List.of(bookDto), actual.getContent());

        verify(bookSpecificationBuilder, times(1)).build(bookSearchParametersDto);
        verify(bookRepository, times(1)).findAll(specification, pageable);
        verify(bookMapper, times(1)).toDto(book);
        verifyNoMoreInteractions(bookSpecificationBuilder, bookRepository, bookMapper);
    }

    @Test
    @DisplayName("""
            get all books by category id with valid input parameters
            """)
    public void getBooksByCategoryId_WithValidParameters_ReturnsBookDtoWithoutCategoryIds() {
        Long categoryId = 1L;
        Pageable pageable = PageRequest.of(0,10);

        Book book = new Book();
        book.setId(1L);
        book.setTitle("Title");
        book.setAuthor("Bob");
        book.setIsbn("123456");
        book.setPrice(BigDecimal.valueOf(34.5));

        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        BookDtoWithoutCategoryIds bookDtoWithoutCategoryIds = new BookDtoWithoutCategoryIds();
        bookDtoWithoutCategoryIds.setId(1L);
        bookDtoWithoutCategoryIds.setTitle("Title");
        bookDtoWithoutCategoryIds.setAuthor("Bob");
        bookDtoWithoutCategoryIds.setIsbn("123456");
        bookDtoWithoutCategoryIds.setPrice(BigDecimal.valueOf(34.5));

        when(bookRepository.findAllByCategoryId(categoryId, pageable)).thenReturn(bookPage);
        when(bookMapper.toDtoWithoutCategories(book)).thenReturn(bookDtoWithoutCategoryIds);

        Page<BookDtoWithoutCategoryIds> actual = bookService
                .getBooksByCategoryId(categoryId, pageable);

        assertEquals(1, actual.getTotalElements());
        assertEquals(List.of(bookDtoWithoutCategoryIds), actual.getContent());

        verify(bookRepository, times(1)).findAllByCategoryId(categoryId, pageable);
        verify(bookMapper, times(1)).toDtoWithoutCategories(book);
        verifyNoMoreInteractions(bookRepository, bookMapper);
    }

    @Test
    @DisplayName("""
            update book by id with valid request dto returns updated BookDto
            """)
    public void updateById_WithValidRequestDto_ReturnsUpdatedBookDto() {
        Long bookId = 1L;

        CreateBookRequestDto createBookRequestDto = new CreateBookRequestDto();
        createBookRequestDto.setTitle("NewTitle");
        createBookRequestDto.setAuthor("NewBob");
        createBookRequestDto.setIsbn("654321");
        createBookRequestDto.setPrice(BigDecimal.valueOf(38));
        createBookRequestDto.setCategoryIds(List.of(3L, 4L));

        Book book = new Book();
        book.setId(bookId);
        book.setTitle("Title");
        book.setAuthor("Bob");
        book.setIsbn("123456");
        book.setPrice(BigDecimal.valueOf(34.5));
        book.setCategories(Set.of(new Category(1L)));

        BookDto expected = new BookDto();
        expected.setId(bookId);
        expected.setTitle("NewTitle");
        expected.setAuthor("NewBob");
        expected.setIsbn("654321");
        expected.setPrice(BigDecimal.valueOf(38));
        expected.setCategoryIds(List.of(3L, 4L));

        when(bookRepository.findById(bookId)).thenReturn(Optional.of(book));
        when(bookMapper.toDto(book)).thenReturn(expected);

        BookDto actual = bookService.updateById(createBookRequestDto, bookId);

        assertEquals(expected, actual);

        InOrder inOrder = inOrder(bookRepository, bookMapper);
        inOrder.verify(bookRepository).findById(bookId);
        inOrder.verify(bookMapper).updateBook(createBookRequestDto, book);
        inOrder.verify(bookRepository).save(book);
        inOrder.verify(bookMapper).toDto(book);
        verifyNoMoreInteractions(bookRepository, bookMapper);
    }
}
